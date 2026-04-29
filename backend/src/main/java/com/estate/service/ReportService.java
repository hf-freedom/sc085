package com.estate.service;

import com.estate.entity.*;
import com.estate.repository.InMemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报表生成服务
 */
@Service
public class ReportService {

    @Autowired
    private InMemoryDataStore dataStore;

    /**
     * 生成月度门店报表
     * 包含成交、佣金、带看转化率
     */
    public MonthlyReport generateMonthlyReport(int year, int month) {
        YearMonth targetMonth = YearMonth.of(year, month);
        LocalDate startDate = targetMonth.atDay(1);
        LocalDate endDate = targetMonth.atEndOfMonth();

        List<Contract> contracts = filterContractsByMonth(startDate, endDate);
        List<ShowingRecord> showings = filterShowingsByMonth(startDate, endDate);
        List<Commission> commissions = filterCommissionsByMonth(startDate, endDate);
        List<IntentMoney> intentMonies = filterIntentMoniesByMonth(startDate, endDate);

        MonthlyReport report = new MonthlyReport();
        report.setYear(year);
        report.setMonth(month);

        int totalDeals = (int) contracts.stream()
                .filter(c -> c.getStatus() == Contract.ContractStatus.COMPLETED
                        || c.getStatus() == Contract.ContractStatus.EFFECTIVE)
                .count();
        report.setTotalDeals(totalDeals);

        BigDecimal totalTransactionAmount = contracts.stream()
                .filter(c -> c.getStatus() == Contract.ContractStatus.COMPLETED
                        || c.getStatus() == Contract.ContractStatus.EFFECTIVE)
                .map(Contract::getTransactionPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.setTotalTransactionAmount(totalTransactionAmount);

        int totalShowings = showings.size();
        report.setTotalShowings(totalShowings);

        int completedShowings = (int) showings.stream()
                .filter(s -> s.getStatus() == ShowingRecord.ShowingStatus.COMPLETED)
                .count();
        report.setCompletedShowings(completedShowings);

        long convertedShowings = showings.stream()
                .filter(s -> s.getConverted() != null && s.getConverted())
                .count();
        report.setConvertedShowings((int) convertedShowings);

        if (totalShowings > 0) {
            BigDecimal conversionRate = BigDecimal.valueOf(convertedShowings)
                    .divide(BigDecimal.valueOf(totalShowings), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            report.setShowingConversionRate(conversionRate);
        } else {
            report.setShowingConversionRate(BigDecimal.ZERO);
        }

        BigDecimal totalCommission = commissions.stream()
                .filter(c -> c.getStatus() == Commission.CommissionStatus.PAID
                        || c.getStatus() == Commission.CommissionStatus.APPROVED)
                .map(Commission::getTotalCommission)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.setTotalCommission(totalCommission);

        BigDecimal paidCommission = commissions.stream()
                .filter(c -> c.getStatus() == Commission.CommissionStatus.PAID)
                .map(Commission::getTotalCommission)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.setPaidCommission(paidCommission);

        int intentPayments = (int) intentMonies.stream()
                .filter(i -> i.getStatus() == IntentMoney.IntentStatus.LOCKED
                        || i.getStatus() == IntentMoney.IntentStatus.CONVERTED
                        || i.getStatus() == IntentMoney.IntentStatus.BREACHED)
                .count();
        report.setIntentPayments(intentPayments);

        int convertedIntents = (int) intentMonies.stream()
                .filter(i -> i.getStatus() == IntentMoney.IntentStatus.CONVERTED)
                .count();
        report.setConvertedIntents(convertedIntents);

        if (intentPayments > 0) {
            BigDecimal intentConversionRate = BigDecimal.valueOf(convertedIntents)
                    .divide(BigDecimal.valueOf(intentPayments), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            report.setIntentConversionRate(intentConversionRate);
        } else {
            report.setIntentConversionRate(BigDecimal.ZERO);
        }

        List<AgentPerformance> agentPerformances = calculateAgentPerformances(startDate, endDate);
        report.setAgentPerformances(agentPerformances);

        report.setGenerateTime(LocalDateTime.now());

        return report;
    }

    /**
     * 计算经纪人业绩
     */
    private List<AgentPerformance> calculateAgentPerformances(LocalDate startDate, LocalDate endDate) {
        Map<Long, AgentPerformance> performanceMap = new HashMap<>();

        for (Agent agent : dataStore.getAllAgents()) {
            if (agent.getStatus() == Agent.AgentStatus.ACTIVE) {
                AgentPerformance perf = new AgentPerformance();
                perf.setAgentId(agent.getId());
                perf.setAgentName(agent.getName());
                perf.setDepartment(agent.getDepartment());
                perf.setTotalDeals(0);
                perf.setTotalTransactionAmount(BigDecimal.ZERO);
                perf.setTotalShowings(0);
                perf.setConvertedShowings(0);
                perf.setTotalCommission(BigDecimal.ZERO);
                performanceMap.put(agent.getId(), perf);
            }
        }

        List<ShowingRecord> showings = filterShowingsByMonth(startDate, endDate);
        for (ShowingRecord showing : showings) {
            AgentPerformance perf = performanceMap.get(showing.getAgentId());
            if (perf != null) {
                perf.setTotalShowings(perf.getTotalShowings() + 1);
                if (showing.getConverted() != null && showing.getConverted()) {
                    perf.setConvertedShowings(perf.getConvertedShowings() + 1);
                }
            }
        }

        List<Contract> contracts = filterContractsByMonth(startDate, endDate);
        for (Contract contract : contracts) {
            if (contract.getStatus() == Contract.ContractStatus.COMPLETED
                    || contract.getStatus() == Contract.ContractStatus.EFFECTIVE) {
                if (contract.getAgentIds() != null && !contract.getAgentIds().isEmpty()) {
                    Long primaryAgentId = contract.getAgentIds().get(0);
                    AgentPerformance perf = performanceMap.get(primaryAgentId);
                    if (perf != null) {
                        perf.setTotalDeals(perf.getTotalDeals() + 1);
                        perf.setTotalTransactionAmount(
                                perf.getTotalTransactionAmount().add(contract.getTransactionPrice()));
                    }
                }
            }
        }

        List<CommissionSplit> splits = dataStore.getAllCommissionSplits();
        for (CommissionSplit split : splits) {
            if (split.getCalculateTime() != null) {
                LocalDate splitDate = split.getCalculateTime().toLocalDate();
                if (!splitDate.isBefore(startDate) && !splitDate.isAfter(endDate)) {
                    AgentPerformance perf = performanceMap.get(split.getAgentId());
                    if (perf != null) {
                        perf.setTotalCommission(perf.getTotalCommission().add(split.getSplitAmount()));
                    }
                }
            }
        }

        return new ArrayList<>(performanceMap.values());
    }

    private List<Contract> filterContractsByMonth(LocalDate startDate, LocalDate endDate) {
        return dataStore.getAllContracts().stream()
                .filter(c -> {
                    if (c.getSignTime() == null) return false;
                    LocalDate signDate = c.getSignTime().toLocalDate();
                    return !signDate.isBefore(startDate) && !signDate.isAfter(endDate);
                })
                .collect(Collectors.toList());
    }

    private List<ShowingRecord> filterShowingsByMonth(LocalDate startDate, LocalDate endDate) {
        return dataStore.getAllShowingRecords().stream()
                .filter(s -> {
                    if (s.getAppointmentTime() == null) return false;
                    LocalDate appointDate = s.getAppointmentTime().toLocalDate();
                    return !appointDate.isBefore(startDate) && !appointDate.isAfter(endDate);
                })
                .collect(Collectors.toList());
    }

    private List<Commission> filterCommissionsByMonth(LocalDate startDate, LocalDate endDate) {
        return dataStore.getAllCommissions().stream()
                .filter(c -> {
                    if (c.getCalculateTime() == null) return false;
                    LocalDate calcDate = c.getCalculateTime().toLocalDate();
                    return !calcDate.isBefore(startDate) && !calcDate.isAfter(endDate);
                })
                .collect(Collectors.toList());
    }

    private List<IntentMoney> filterIntentMoniesByMonth(LocalDate startDate, LocalDate endDate) {
        return dataStore.getAllIntentMonies().stream()
                .filter(i -> {
                    if (i.getPayTime() == null) return false;
                    LocalDate payDate = i.getPayTime().toLocalDate();
                    return !payDate.isBefore(startDate) && !payDate.isAfter(endDate);
                })
                .collect(Collectors.toList());
    }

    /**
     * 月度报表
     */
    public static class MonthlyReport {
        private int year;
        private int month;
        private int totalDeals;
        private BigDecimal totalTransactionAmount;
        private int totalShowings;
        private int completedShowings;
        private int convertedShowings;
        private BigDecimal showingConversionRate;
        private BigDecimal totalCommission;
        private BigDecimal paidCommission;
        private int intentPayments;
        private int convertedIntents;
        private BigDecimal intentConversionRate;
        private List<AgentPerformance> agentPerformances;
        private LocalDateTime generateTime;

        public int getYear() {
            return year;
        }

        public void setYear(int year) {
            this.year = year;
        }

        public int getMonth() {
            return month;
        }

        public void setMonth(int month) {
            this.month = month;
        }

        public int getTotalDeals() {
            return totalDeals;
        }

        public void setTotalDeals(int totalDeals) {
            this.totalDeals = totalDeals;
        }

        public BigDecimal getTotalTransactionAmount() {
            return totalTransactionAmount;
        }

        public void setTotalTransactionAmount(BigDecimal totalTransactionAmount) {
            this.totalTransactionAmount = totalTransactionAmount;
        }

        public int getTotalShowings() {
            return totalShowings;
        }

        public void setTotalShowings(int totalShowings) {
            this.totalShowings = totalShowings;
        }

        public int getCompletedShowings() {
            return completedShowings;
        }

        public void setCompletedShowings(int completedShowings) {
            this.completedShowings = completedShowings;
        }

        public int getConvertedShowings() {
            return convertedShowings;
        }

        public void setConvertedShowings(int convertedShowings) {
            this.convertedShowings = convertedShowings;
        }

        public BigDecimal getShowingConversionRate() {
            return showingConversionRate;
        }

        public void setShowingConversionRate(BigDecimal showingConversionRate) {
            this.showingConversionRate = showingConversionRate;
        }

        public BigDecimal getTotalCommission() {
            return totalCommission;
        }

        public void setTotalCommission(BigDecimal totalCommission) {
            this.totalCommission = totalCommission;
        }

        public BigDecimal getPaidCommission() {
            return paidCommission;
        }

        public void setPaidCommission(BigDecimal paidCommission) {
            this.paidCommission = paidCommission;
        }

        public int getIntentPayments() {
            return intentPayments;
        }

        public void setIntentPayments(int intentPayments) {
            this.intentPayments = intentPayments;
        }

        public int getConvertedIntents() {
            return convertedIntents;
        }

        public void setConvertedIntents(int convertedIntents) {
            this.convertedIntents = convertedIntents;
        }

        public BigDecimal getIntentConversionRate() {
            return intentConversionRate;
        }

        public void setIntentConversionRate(BigDecimal intentConversionRate) {
            this.intentConversionRate = intentConversionRate;
        }

        public List<AgentPerformance> getAgentPerformances() {
            return agentPerformances;
        }

        public void setAgentPerformances(List<AgentPerformance> agentPerformances) {
            this.agentPerformances = agentPerformances;
        }

        public LocalDateTime getGenerateTime() {
            return generateTime;
        }

        public void setGenerateTime(LocalDateTime generateTime) {
            this.generateTime = generateTime;
        }
    }

    /**
     * 经纪人业绩
     */
    public static class AgentPerformance {
        private Long agentId;
        private String agentName;
        private String department;
        private int totalDeals;
        private BigDecimal totalTransactionAmount;
        private int totalShowings;
        private int convertedShowings;
        private BigDecimal totalCommission;

        public Long getAgentId() {
            return agentId;
        }

        public void setAgentId(Long agentId) {
            this.agentId = agentId;
        }

        public String getAgentName() {
            return agentName;
        }

        public void setAgentName(String agentName) {
            this.agentName = agentName;
        }

        public String getDepartment() {
            return department;
        }

        public void setDepartment(String department) {
            this.department = department;
        }

        public int getTotalDeals() {
            return totalDeals;
        }

        public void setTotalDeals(int totalDeals) {
            this.totalDeals = totalDeals;
        }

        public BigDecimal getTotalTransactionAmount() {
            return totalTransactionAmount;
        }

        public void setTotalTransactionAmount(BigDecimal totalTransactionAmount) {
            this.totalTransactionAmount = totalTransactionAmount;
        }

        public int getTotalShowings() {
            return totalShowings;
        }

        public void setTotalShowings(int totalShowings) {
            this.totalShowings = totalShowings;
        }

        public int getConvertedShowings() {
            return convertedShowings;
        }

        public void setConvertedShowings(int convertedShowings) {
            this.convertedShowings = convertedShowings;
        }

        public BigDecimal getTotalCommission() {
            return totalCommission;
        }

        public void setTotalCommission(BigDecimal totalCommission) {
            this.totalCommission = totalCommission;
        }
    }
}
