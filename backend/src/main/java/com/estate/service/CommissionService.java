package com.estate.service;

import com.estate.entity.*;
import com.estate.repository.InMemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 佣金计算和分佣服务
 */
@Service
public class CommissionService {

    private static final BigDecimal COMMISSION_RATE = new BigDecimal("0.02");

    @Autowired
    private InMemoryDataStore dataStore;

    /**
     * 计算佣金
     * 根据房屋成交价计算经纪人佣金
     */
    public Commission calculateCommission(Long contractId) {
        Contract contract = dataStore.getContracts().get(contractId);
        if (contract == null) {
            throw new RuntimeException("合同记录不存在");
        }

        HouseSource houseSource = dataStore.getHouseSources().get(contract.getHouseSourceId());
        if (houseSource == null) {
            throw new RuntimeException("房源记录不存在");
        }

        BigDecimal totalCommission = contract.getTransactionPrice()
                .multiply(COMMISSION_RATE)
                .setScale(2, RoundingMode.HALF_UP);

        Commission commission = new Commission();
        commission.setId(dataStore.getNextCommissionId());
        commission.setCommissionNo(generateCommissionNo());
        commission.setContractId(contractId);
        commission.setContractNo(contract.getContractNo());
        commission.setHouseSourceId(contract.getHouseSourceId());
        commission.setHouseAddress(contract.getHouseAddress());
        commission.setTransactionPrice(contract.getTransactionPrice());
        commission.setTotalCommission(totalCommission);
        commission.setStatus(Commission.CommissionStatus.CALCULATED);
        commission.setCalculateTime(LocalDateTime.now());
        commission.setCreateTime(LocalDateTime.now());
        commission.setUpdateTime(LocalDateTime.now());

        dataStore.getCommissions().put(commission.getId(), commission);

        splitCommission(commission.getId(), contract.getAgentIds());

        return commission;
    }

    /**
     * 分佣
     * 如果多个经纪人参与，需要按贡献比例分佣
     */
    public List<CommissionSplit> splitCommission(Long commissionId, List<Long> agentIds) {
        Commission commission = dataStore.getCommissions().get(commissionId);
        if (commission == null) {
            throw new RuntimeException("佣金记录不存在");
        }

        if (agentIds == null || agentIds.isEmpty()) {
            throw new RuntimeException("未指定参与分佣的经纪人");
        }

        int agentCount = agentIds.size();
        BigDecimal ratioPerAgent = BigDecimal.ONE.divide(
                new BigDecimal(agentCount), 4, RoundingMode.HALF_UP);

        for (int i = 0; i < agentIds.size(); i++) {
            Long agentId = agentIds.get(i);
            Agent agent = dataStore.getAgents().get(agentId);
            if (agent == null) {
                continue;
            }

            BigDecimal contributionRatio;
            if (i == 0 && agentCount > 1) {
                contributionRatio = new BigDecimal("0.40");
            } else if (agentCount == 1) {
                contributionRatio = BigDecimal.ONE;
            } else {
                BigDecimal remainingRatio = new BigDecimal("0.60");
                contributionRatio = remainingRatio.divide(
                        new BigDecimal(agentCount - 1), 4, RoundingMode.HALF_UP);
            }

            BigDecimal splitAmount = commission.getTotalCommission()
                    .multiply(contributionRatio)
                    .setScale(2, RoundingMode.HALF_UP);

            CommissionSplit split = new CommissionSplit();
            split.setId(dataStore.getNextCommissionSplitId());
            split.setCommissionId(commissionId);
            split.setCommissionNo(commission.getCommissionNo());
            split.setAgentId(agentId);
            split.setAgentName(agent.getName());
            split.setContributionRatio(contributionRatio);
            split.setSplitAmount(splitAmount);
            split.setReason(i == 0 ? CommissionSplit.SplitReason.CLOSING : CommissionSplit.SplitReason.SHOWING_AGENT);
            split.setStatus(CommissionSplit.SplitStatus.PENDING);
            split.setCalculateTime(LocalDateTime.now());
            split.setCreateTime(LocalDateTime.now());
            split.setUpdateTime(LocalDateTime.now());

            dataStore.getCommissionSplits().put(split.getId(), split);
        }

        return dataStore.getAllCommissionSplits().stream()
                .filter(s -> s.getCommissionId().equals(commissionId))
                .collect(Collectors.toList());
    }

    /**
     * 自定义分佣
     */
    public CommissionSplit customSplitCommission(Long commissionId, Long agentId,
                                                   BigDecimal contributionRatio, CommissionSplit.SplitReason reason) {
        Commission commission = dataStore.getCommissions().get(commissionId);
        if (commission == null) {
            throw new RuntimeException("佣金记录不存在");
        }

        Agent agent = dataStore.getAgents().get(agentId);
        if (agent == null) {
            throw new RuntimeException("经纪人不存在");
        }

        if (contributionRatio == null || contributionRatio.compareTo(BigDecimal.ZERO) <= 0
                || contributionRatio.compareTo(BigDecimal.ONE) > 0) {
            throw new RuntimeException("贡献比例必须在0到1之间");
        }

        BigDecimal splitAmount = commission.getTotalCommission()
                .multiply(contributionRatio)
                .setScale(2, RoundingMode.HALF_UP);

        CommissionSplit split = new CommissionSplit();
        split.setId(dataStore.getNextCommissionSplitId());
        split.setCommissionId(commissionId);
        split.setCommissionNo(commission.getCommissionNo());
        split.setAgentId(agentId);
        split.setAgentName(agent.getName());
        split.setContributionRatio(contributionRatio);
        split.setSplitAmount(splitAmount);
        split.setReason(reason != null ? reason : CommissionSplit.SplitReason.SHOWING_AGENT);
        split.setStatus(CommissionSplit.SplitStatus.PENDING);
        split.setCalculateTime(LocalDateTime.now());
        split.setCreateTime(LocalDateTime.now());
        split.setUpdateTime(LocalDateTime.now());

        dataStore.getCommissionSplits().put(split.getId(), split);

        return split;
    }

    /**
     * 支付佣金
     */
    public Commission payCommission(Long commissionId) {
        Commission commission = dataStore.getCommissions().get(commissionId);
        if (commission == null) {
            throw new RuntimeException("佣金记录不存在");
        }

        if (commission.getStatus() != Commission.CommissionStatus.CALCULATED
                && commission.getStatus() != Commission.CommissionStatus.APPROVED) {
            throw new RuntimeException("当前佣金状态为" + commission.getStatus() + "，无法支付");
        }

        commission.setStatus(Commission.CommissionStatus.PAID);
        commission.setPayoutTime(LocalDateTime.now());
        commission.setUpdateTime(LocalDateTime.now());

        List<CommissionSplit> splits = dataStore.getAllCommissionSplits().stream()
                .filter(s -> s.getCommissionId().equals(commissionId))
                .collect(Collectors.toList());

        for (CommissionSplit split : splits) {
            split.setStatus(CommissionSplit.SplitStatus.PAID);
            split.setPayoutTime(LocalDateTime.now());
            split.setUpdateTime(LocalDateTime.now());

            Agent agent = dataStore.getAgents().get(split.getAgentId());
            if (agent != null) {
                if (agent.getTotalCommission() == null) {
                    agent.setTotalCommission(BigDecimal.ZERO);
                }
                agent.setTotalCommission(agent.getTotalCommission().add(split.getSplitAmount()));
                agent.setUpdateTime(LocalDateTime.now());
            }
        }

        return commission;
    }

    /**
     * 根据合同支付佣金
     */
    public Commission payCommissionByContract(Long contractId) {
        Optional<Commission> commissionOpt = dataStore.getAllCommissions().stream()
                .filter(c -> c.getContractId().equals(contractId))
                .findFirst();

        if (!commissionOpt.isPresent()) {
            throw new RuntimeException("未找到对应合同的佣金记录");
        }

        return payCommission(commissionOpt.get().getId());
    }

    /**
     * 审批佣金
     */
    public Commission approveCommission(Long commissionId) {
        Commission commission = dataStore.getCommissions().get(commissionId);
        if (commission == null) {
            throw new RuntimeException("佣金记录不存在");
        }

        if (commission.getStatus() != Commission.CommissionStatus.CALCULATED) {
            throw new RuntimeException("当前佣金状态为" + commission.getStatus() + "，无法审批");
        }

        commission.setStatus(Commission.CommissionStatus.APPROVED);
        commission.setUpdateTime(LocalDateTime.now());

        List<CommissionSplit> splits = dataStore.getAllCommissionSplits().stream()
                .filter(s -> s.getCommissionId().equals(commissionId))
                .collect(Collectors.toList());

        for (CommissionSplit split : splits) {
            split.setStatus(CommissionSplit.SplitStatus.APPROVED);
            split.setUpdateTime(LocalDateTime.now());
        }

        return commission;
    }

    /**
     * 获取佣金记录
     */
    public Optional<Commission> getCommission(Long id) {
        return Optional.ofNullable(dataStore.getCommissions().get(id));
    }

    /**
     * 获取所有佣金记录
     */
    public List<Commission> getAllCommissions() {
        return dataStore.getAllCommissions();
    }

    /**
     * 根据合同获取佣金记录
     */
    public Optional<Commission> getCommissionByContract(Long contractId) {
        return dataStore.getAllCommissions().stream()
                .filter(c -> c.getContractId().equals(contractId))
                .findFirst();
    }

    /**
     * 获取分佣记录
     */
    public List<CommissionSplit> getSplitsByCommission(Long commissionId) {
        return dataStore.getAllCommissionSplits().stream()
                .filter(s -> s.getCommissionId().equals(commissionId))
                .collect(Collectors.toList());
    }

    /**
     * 根据经纪人获取分佣记录
     */
    public List<CommissionSplit> getSplitsByAgent(Long agentId) {
        return dataStore.getAllCommissionSplits().stream()
                .filter(s -> s.getAgentId().equals(agentId))
                .collect(Collectors.toList());
    }

    private String generateCommissionNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return "YJ" + LocalDateTime.now().format(formatter) +
                String.format("%03d", (int) (Math.random() * 1000));
    }
}
