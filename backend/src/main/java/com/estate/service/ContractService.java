package com.estate.service;

import com.estate.entity.*;
import com.estate.repository.InMemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 签约和违约处理服务
 */
@Service
public class ContractService {

    private static final BigDecimal DEFAULT_PENALTY_RATE = new BigDecimal("0.10");

    @Autowired
    private InMemoryDataStore dataStore;

    @Autowired
    private IntentMoneyService intentMoneyService;

    @Autowired
    private CommissionService commissionService;

    /**
     * 创建签约合同
     */
    public Contract createContract(Long houseSourceId, Long customerId, Long intentMoneyId,
                                   List<Long> agentIds, BigDecimal transactionPrice, String remarks) {
        HouseSource houseSource = dataStore.getHouseSources().get(houseSourceId);
        if (houseSource == null) {
            throw new RuntimeException("房源不存在");
        }

        if (houseSource.getStatus() != HouseSource.HouseStatus.LOCKED) {
            throw new RuntimeException("房源当前状态为" + houseSource.getStatus() + "，无法签约");
        }

        if (!houseSource.getLockedByCustomerId().equals(customerId)) {
            throw new RuntimeException("该房源未被该客户锁定，无法签约");
        }

        Customer customer = dataStore.getCustomers().get(customerId);
        if (customer == null) {
            throw new RuntimeException("客户不存在");
        }

        IntentMoney intentMoney = dataStore.getIntentMonies().get(intentMoneyId);
        if (intentMoney == null) {
            throw new RuntimeException("意向金记录不存在");
        }

        if (intentMoney.getStatus() != IntentMoney.IntentStatus.LOCKED) {
            throw new RuntimeException("意向金状态为" + intentMoney.getStatus() + "，无法签约");
        }

        if (!intentMoney.getHouseSourceId().equals(houseSourceId)) {
            throw new RuntimeException("意向金记录与房源不匹配");
        }

        if (transactionPrice == null || transactionPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("成交价必须大于0");
        }

        if (agentIds == null || agentIds.isEmpty()) {
            throw new RuntimeException("签约必须指定参与的经纪人");
        }

        for (Long agentId : agentIds) {
            Agent agent = dataStore.getAgents().get(agentId);
            if (agent == null) {
                throw new RuntimeException("经纪人ID " + agentId + " 不存在");
            }
            if (agent.getStatus() != Agent.AgentStatus.ACTIVE) {
                throw new RuntimeException("经纪人 " + agent.getName() + " 当前状态为" + agent.getStatus() + "，无法参与签约");
            }
        }

        Contract contract = new Contract();
        contract.setId(dataStore.getNextContractId());
        contract.setContractNo(generateContractNo());
        contract.setHouseSourceId(houseSourceId);
        contract.setHouseAddress(houseSource.getAddress());
        contract.setCustomerId(customerId);
        contract.setCustomerName(customer.getName());
        contract.setOwnerName(houseSource.getOwnerName());
        contract.setIntentMoneyId(intentMoneyId);
        contract.setTransactionPrice(transactionPrice);
        contract.setIntentMoneyConverted(intentMoney.getAmount());
        contract.setRemainingAmount(transactionPrice.subtract(intentMoney.getAmount()));
        contract.setSignTime(LocalDateTime.now());
        contract.setStatus(Contract.ContractStatus.SIGNED);
        contract.setAgentIds(agentIds);
        contract.setRemarks(remarks);
        contract.setCreateTime(LocalDateTime.now());
        contract.setUpdateTime(LocalDateTime.now());

        dataStore.getContracts().put(contract.getId(), contract);

        intentMoneyService.convertToHousePayment(intentMoneyId, contract.getId());

        customer.setStatus(Customer.CustomerStatus.SIGNED);
        customer.setUpdateTime(LocalDateTime.now());

        commissionService.calculateCommission(contract.getId());

        return contract;
    }

    /**
     * 合同生效
     */
    public Contract activateContract(Long contractId) {
        Contract contract = dataStore.getContracts().get(contractId);
        if (contract == null) {
            throw new RuntimeException("合同记录不存在");
        }

        if (contract.getStatus() != Contract.ContractStatus.SIGNED) {
            throw new RuntimeException("合同当前状态为" + contract.getStatus() + "，无法生效");
        }

        contract.setStatus(Contract.ContractStatus.EFFECTIVE);
        contract.setUpdateTime(LocalDateTime.now());
        return contract;
    }

    /**
     * 合同完成
     */
    public Contract completeContract(Long contractId) {
        Contract contract = dataStore.getContracts().get(contractId);
        if (contract == null) {
            throw new RuntimeException("合同记录不存在");
        }

        if (contract.getStatus() != Contract.ContractStatus.EFFECTIVE) {
            throw new RuntimeException("合同当前状态为" + contract.getStatus() + "，无法完成");
        }

        contract.setStatus(Contract.ContractStatus.COMPLETED);
        contract.setUpdateTime(LocalDateTime.now());

        commissionService.payCommissionByContract(contractId);

        return contract;
    }

    /**
     * 处理客户违约
     */
    public Contract handleCustomerBreach(Long contractId, String breachReason, BigDecimal penaltyAmount) {
        Contract contract = dataStore.getContracts().get(contractId);
        if (contract == null) {
            throw new RuntimeException("合同记录不存在");
        }

        if (contract.getStatus() == Contract.ContractStatus.COMPLETED
                || contract.getStatus() == Contract.ContractStatus.BREACHED
                || contract.getStatus() == Contract.ContractStatus.TERMINATED) {
            throw new RuntimeException("合同当前状态为" + contract.getStatus() + "，无法处理违约");
        }

        if (penaltyAmount == null) {
            penaltyAmount = contract.getTransactionPrice().multiply(DEFAULT_PENALTY_RATE);
        }

        contract.setStatus(Contract.ContractStatus.BREACHED);
        contract.setBreachParty("CUSTOMER");
        contract.setBreachReason(breachReason != null ? breachReason : "客户违约");
        contract.setPenaltyAmount(penaltyAmount);
        contract.setUpdateTime(LocalDateTime.now());

        HouseSource houseSource = dataStore.getHouseSources().get(contract.getHouseSourceId());
        if (houseSource != null) {
            houseSource.setStatus(HouseSource.HouseStatus.AVAILABLE);
            houseSource.setLockTime(null);
            houseSource.setLockedByCustomerId(null);
            houseSource.setUpdateTime(LocalDateTime.now());
        }

        Customer customer = dataStore.getCustomers().get(contract.getCustomerId());
        if (customer != null) {
            customer.setStatus(Customer.CustomerStatus.FOLLOWING);
            customer.setUpdateTime(LocalDateTime.now());
        }

        return contract;
    }

    /**
     * 处理业主违约
     */
    public Contract handleOwnerBreach(Long contractId, String breachReason, BigDecimal penaltyAmount) {
        Contract contract = dataStore.getContracts().get(contractId);
        if (contract == null) {
            throw new RuntimeException("合同记录不存在");
        }

        if (contract.getStatus() == Contract.ContractStatus.COMPLETED
                || contract.getStatus() == Contract.ContractStatus.BREACHED
                || contract.getStatus() == Contract.ContractStatus.TERMINATED) {
            throw new RuntimeException("合同当前状态为" + contract.getStatus() + "，无法处理违约");
        }

        if (penaltyAmount == null) {
            penaltyAmount = contract.getTransactionPrice().multiply(DEFAULT_PENALTY_RATE);
        }

        contract.setStatus(Contract.ContractStatus.BREACHED);
        contract.setBreachParty("OWNER");
        contract.setBreachReason(breachReason != null ? breachReason : "业主违约");
        contract.setPenaltyAmount(penaltyAmount);
        contract.setUpdateTime(LocalDateTime.now());

        HouseSource houseSource = dataStore.getHouseSources().get(contract.getHouseSourceId());
        if (houseSource != null) {
            houseSource.setStatus(HouseSource.HouseStatus.AVAILABLE);
            houseSource.setLockTime(null);
            houseSource.setLockedByCustomerId(null);
            houseSource.setUpdateTime(LocalDateTime.now());
        }

        return contract;
    }

    /**
     * 终止合同
     */
    public Contract terminateContract(Long contractId, String reason) {
        Contract contract = dataStore.getContracts().get(contractId);
        if (contract == null) {
            throw new RuntimeException("合同记录不存在");
        }

        if (contract.getStatus() == Contract.ContractStatus.COMPLETED
                || contract.getStatus() == Contract.ContractStatus.BREACHED
                || contract.getStatus() == Contract.ContractStatus.TERMINATED) {
            throw new RuntimeException("合同当前状态为" + contract.getStatus() + "，无法终止");
        }

        contract.setStatus(Contract.ContractStatus.TERMINATED);
        contract.setRemarks(reason != null ? reason : "合同已终止");
        contract.setUpdateTime(LocalDateTime.now());

        HouseSource houseSource = dataStore.getHouseSources().get(contract.getHouseSourceId());
        if (houseSource != null) {
            houseSource.setStatus(HouseSource.HouseStatus.AVAILABLE);
            houseSource.setLockTime(null);
            houseSource.setLockedByCustomerId(null);
            houseSource.setUpdateTime(LocalDateTime.now());
        }

        return contract;
    }

    /**
     * 获取合同记录
     */
    public Optional<Contract> getContract(Long id) {
        return Optional.ofNullable(dataStore.getContracts().get(id));
    }

    /**
     * 获取所有合同记录
     */
    public List<Contract> getAllContracts() {
        return dataStore.getAllContracts();
    }

    /**
     * 根据客户获取合同记录
     */
    public List<Contract> getContractsByCustomer(Long customerId) {
        return dataStore.getAllContracts().stream()
                .filter(c -> c.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    /**
     * 根据房源获取合同记录
     */
    public List<Contract> getContractsByHouse(Long houseSourceId) {
        return dataStore.getAllContracts().stream()
                .filter(c -> c.getHouseSourceId().equals(houseSourceId))
                .collect(Collectors.toList());
    }

    private String generateContractNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return "HT" + LocalDateTime.now().format(formatter) +
                String.format("%03d", (int) (Math.random() * 1000));
    }
}
