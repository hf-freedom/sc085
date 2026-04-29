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
 * 意向金管理服务
 */
@Service
public class IntentMoneyService {

    private static final BigDecimal DEDUCTION_RATE = new BigDecimal("0.20");
    private static final int LOCK_DAYS = 7;

    @Autowired
    private InMemoryDataStore dataStore;

    /**
     * 支付意向金
     * 支付后房源进入锁定状态，锁定期间其他客户不能支付意向金
     */
    public IntentMoney payIntentMoney(Long houseSourceId, Long customerId, Long agentId,
                                       BigDecimal amount, BigDecimal expectedPrice, String remarks) {
        HouseSource houseSource = dataStore.getHouseSources().get(houseSourceId);
        if (houseSource == null) {
            throw new RuntimeException("房源不存在");
        }

        if (houseSource.getStatus() == HouseSource.HouseStatus.LOCKED) {
            throw new RuntimeException("该房源已被锁定，请联系经纪人确认是否有其他意向客户");
        }

        if (houseSource.getStatus() == HouseSource.HouseStatus.SOLD) {
            throw new RuntimeException("该房源已售出");
        }

        if (houseSource.getStatus() == HouseSource.HouseStatus.OFF_MARKET) {
            throw new RuntimeException("该房源已下架");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("意向金金额必须大于0");
        }

        if (expectedPrice != null && expectedPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("预期价格必须大于0");
        }

        boolean hasUnlockedIntent = dataStore.getAllIntentMonies().stream()
                .anyMatch(i -> i.getHouseSourceId().equals(houseSourceId)
                        && (i.getStatus() == IntentMoney.IntentStatus.LOCKED
                        || i.getStatus() == IntentMoney.IntentStatus.PAID));

        if (hasUnlockedIntent) {
            throw new RuntimeException("该房源已有未解锁的意向金，请稍后再试");
        }

        Customer customer = dataStore.getCustomers().get(customerId);
        if (customer == null) {
            throw new RuntimeException("客户不存在");
        }

        Agent agent = dataStore.getAgents().get(agentId);
        if (agent == null) {
            throw new RuntimeException("经纪人不存在");
        }

        if (agent.getStatus() != Agent.AgentStatus.ACTIVE) {
            throw new RuntimeException("经纪人当前状态为" + agent.getStatus() + "，无法处理意向金");
        }

        IntentMoney intentMoney = new IntentMoney();
        intentMoney.setId(dataStore.getNextIntentMoneyId());
        intentMoney.setIntentNo(generateIntentNo());
        intentMoney.setHouseSourceId(houseSourceId);
        intentMoney.setHouseAddress(houseSource.getAddress());
        intentMoney.setCustomerId(customerId);
        intentMoney.setCustomerName(customer.getName());
        intentMoney.setAgentId(agentId);
        intentMoney.setAgentName(agent.getName());
        intentMoney.setAmount(amount);
        intentMoney.setExpectedPrice(expectedPrice);
        intentMoney.setPayTime(LocalDateTime.now());
        intentMoney.setStatus(IntentMoney.IntentStatus.PAID);
        intentMoney.setLockStartTime(LocalDateTime.now());
        intentMoney.setLockEndTime(LocalDateTime.now().plusDays(LOCK_DAYS));
        intentMoney.setRemarks(remarks);
        intentMoney.setCreateTime(LocalDateTime.now());
        intentMoney.setUpdateTime(LocalDateTime.now());

        dataStore.getIntentMonies().put(intentMoney.getId(), intentMoney);

        houseSource.setStatus(HouseSource.HouseStatus.LOCKED);
        houseSource.setLockTime(LocalDateTime.now());
        houseSource.setLockedByCustomerId(customerId);
        houseSource.setUpdateTime(LocalDateTime.now());

        customer.setStatus(Customer.CustomerStatus.INTENT);
        customer.setUpdateTime(LocalDateTime.now());

        intentMoney.setStatus(IntentMoney.IntentStatus.LOCKED);
        return intentMoney;
    }

    /**
     * 转换意向金为房款（签约成功后）
     */
    public IntentMoney convertToHousePayment(Long intentMoneyId, Long contractId) {
        IntentMoney intentMoney = dataStore.getIntentMonies().get(intentMoneyId);
        if (intentMoney == null) {
            throw new RuntimeException("意向金记录不存在");
        }

        if (intentMoney.getStatus() != IntentMoney.IntentStatus.LOCKED) {
            throw new RuntimeException("当前意向金状态为" + intentMoney.getStatus() + "，无法转换");
        }

        Contract contract = dataStore.getContracts().get(contractId);
        if (contract == null) {
            throw new RuntimeException("合同记录不存在");
        }

        intentMoney.setStatus(IntentMoney.IntentStatus.CONVERTED);
        intentMoney.setContractId(contractId);
        intentMoney.setUpdateTime(LocalDateTime.now());

        HouseSource houseSource = dataStore.getHouseSources().get(intentMoney.getHouseSourceId());
        if (houseSource != null) {
            houseSource.setStatus(HouseSource.HouseStatus.SOLD);
            houseSource.setUpdateTime(LocalDateTime.now());
        }

        return intentMoney;
    }

    /**
     * 客户违约处理
     * 客户违约时，意向金按规则扣除（扣除20%）
     */
    public IntentMoney handleCustomerBreach(Long intentMoneyId, String breachReason) {
        IntentMoney intentMoney = dataStore.getIntentMonies().get(intentMoneyId);
        if (intentMoney == null) {
            throw new RuntimeException("意向金记录不存在");
        }

        if (intentMoney.getStatus() != IntentMoney.IntentStatus.LOCKED) {
            throw new RuntimeException("当前意向金状态为" + intentMoney.getStatus() + "，无法处理违约");
        }

        BigDecimal deductionAmount = intentMoney.getAmount()
                .multiply(DEDUCTION_RATE)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal refundAmount = intentMoney.getAmount()
                .subtract(deductionAmount)
                .setScale(2, RoundingMode.HALF_UP);

        intentMoney.setStatus(IntentMoney.IntentStatus.BREACHED);
        intentMoney.setBreachReason(breachReason != null ? breachReason : "客户违约");
        intentMoney.setDeductionAmount(deductionAmount);
        intentMoney.setRefundAmount(refundAmount);
        intentMoney.setUpdateTime(LocalDateTime.now());

        HouseSource houseSource = dataStore.getHouseSources().get(intentMoney.getHouseSourceId());
        if (houseSource != null) {
            houseSource.setStatus(HouseSource.HouseStatus.AVAILABLE);
            houseSource.setLockTime(null);
            houseSource.setLockedByCustomerId(null);
            houseSource.setUpdateTime(LocalDateTime.now());
        }

        Customer customer = dataStore.getCustomers().get(intentMoney.getCustomerId());
        if (customer != null) {
            customer.setStatus(Customer.CustomerStatus.FOLLOWING);
            customer.setUpdateTime(LocalDateTime.now());
        }

        return intentMoney;
    }

    /**
     * 业主违约处理
     * 业主违约时，意向金退回并生成赔付
     */
    public IntentMoney handleOwnerBreach(Long intentMoneyId, String breachReason, BigDecimal penaltyAmount) {
        IntentMoney intentMoney = dataStore.getIntentMonies().get(intentMoneyId);
        if (intentMoney == null) {
            throw new RuntimeException("意向金记录不存在");
        }

        if (intentMoney.getStatus() != IntentMoney.IntentStatus.LOCKED) {
            throw new RuntimeException("当前意向金状态为" + intentMoney.getStatus() + "，无法处理违约");
        }

        if (penaltyAmount == null) {
            penaltyAmount = intentMoney.getAmount();
        }

        intentMoney.setStatus(IntentMoney.IntentStatus.REFUNDED);
        intentMoney.setBreachReason(breachReason != null ? breachReason : "业主违约");
        intentMoney.setDeductionAmount(BigDecimal.ZERO);
        intentMoney.setRefundAmount(intentMoney.getAmount().add(penaltyAmount));
        intentMoney.setUpdateTime(LocalDateTime.now());

        HouseSource houseSource = dataStore.getHouseSources().get(intentMoney.getHouseSourceId());
        if (houseSource != null) {
            houseSource.setStatus(HouseSource.HouseStatus.AVAILABLE);
            houseSource.setLockTime(null);
            houseSource.setLockedByCustomerId(null);
            houseSource.setUpdateTime(LocalDateTime.now());
        }

        Customer customer = dataStore.getCustomers().get(intentMoney.getCustomerId());
        if (customer != null) {
            customer.setStatus(Customer.CustomerStatus.FOLLOWING);
            customer.setUpdateTime(LocalDateTime.now());
        }

        return intentMoney;
    }

    /**
     * 解锁意向金
     */
    public IntentMoney unlockIntentMoney(Long intentMoneyId) {
        IntentMoney intentMoney = dataStore.getIntentMonies().get(intentMoneyId);
        if (intentMoney == null) {
            throw new RuntimeException("意向金记录不存在");
        }

        if (intentMoney.getStatus() != IntentMoney.IntentStatus.LOCKED) {
            throw new RuntimeException("当前意向金状态为" + intentMoney.getStatus() + "，无法解锁");
        }

        intentMoney.setStatus(IntentMoney.IntentStatus.REFUNDED);
        intentMoney.setRefundAmount(intentMoney.getAmount());
        intentMoney.setDeductionAmount(BigDecimal.ZERO);
        intentMoney.setUpdateTime(LocalDateTime.now());

        HouseSource houseSource = dataStore.getHouseSources().get(intentMoney.getHouseSourceId());
        if (houseSource != null) {
            houseSource.setStatus(HouseSource.HouseStatus.AVAILABLE);
            houseSource.setLockTime(null);
            houseSource.setLockedByCustomerId(null);
            houseSource.setUpdateTime(LocalDateTime.now());
        }

        Customer customer = dataStore.getCustomers().get(intentMoney.getCustomerId());
        if (customer != null) {
            customer.setStatus(Customer.CustomerStatus.FOLLOWING);
            customer.setUpdateTime(LocalDateTime.now());
        }

        return intentMoney;
    }

    /**
     * 获取意向金记录
     */
    public Optional<IntentMoney> getIntentMoney(Long id) {
        return Optional.ofNullable(dataStore.getIntentMonies().get(id));
    }

    /**
     * 获取所有意向金记录
     */
    public List<IntentMoney> getAllIntentMonies() {
        return dataStore.getAllIntentMonies();
    }

    /**
     * 根据房源获取意向金记录
     */
    public List<IntentMoney> getIntentMoniesByHouse(Long houseSourceId) {
        return dataStore.getAllIntentMonies().stream()
                .filter(i -> i.getHouseSourceId().equals(houseSourceId))
                .collect(Collectors.toList());
    }

    /**
     * 根据客户获取意向金记录
     */
    public List<IntentMoney> getIntentMoniesByCustomer(Long customerId) {
        return dataStore.getAllIntentMonies().stream()
                .filter(i -> i.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    private String generateIntentNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return "YX" + LocalDateTime.now().format(formatter) +
                String.format("%03d", (int) (Math.random() * 1000));
    }
}
