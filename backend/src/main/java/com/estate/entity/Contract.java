package com.estate.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 签约合同实体
 */
public class Contract {
    private Long id;
    private String contractNo;
    private Long houseSourceId;
    private String houseAddress;
    private Long customerId;
    private String customerName;
    private String ownerName;
    private Long intentMoneyId;
    private BigDecimal transactionPrice;
    private BigDecimal intentMoneyConverted;
    private BigDecimal remainingAmount;
    private LocalDateTime signTime;
    private ContractStatus status;
    private List<Long> agentIds;
    private String breachParty;
    private String breachReason;
    private BigDecimal penaltyAmount;
    private String remarks;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public enum ContractStatus {
        DRAFT,
        SIGNED,
        EFFECTIVE,
        COMPLETED,
        BREACHED,
        TERMINATED
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public Long getHouseSourceId() {
        return houseSourceId;
    }

    public void setHouseSourceId(Long houseSourceId) {
        this.houseSourceId = houseSourceId;
    }

    public String getHouseAddress() {
        return houseAddress;
    }

    public void setHouseAddress(String houseAddress) {
        this.houseAddress = houseAddress;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public Long getIntentMoneyId() {
        return intentMoneyId;
    }

    public void setIntentMoneyId(Long intentMoneyId) {
        this.intentMoneyId = intentMoneyId;
    }

    public BigDecimal getTransactionPrice() {
        return transactionPrice;
    }

    public void setTransactionPrice(BigDecimal transactionPrice) {
        this.transactionPrice = transactionPrice;
    }

    public BigDecimal getIntentMoneyConverted() {
        return intentMoneyConverted;
    }

    public void setIntentMoneyConverted(BigDecimal intentMoneyConverted) {
        this.intentMoneyConverted = intentMoneyConverted;
    }

    public BigDecimal getRemainingAmount() {
        return remainingAmount;
    }

    public void setRemainingAmount(BigDecimal remainingAmount) {
        this.remainingAmount = remainingAmount;
    }

    public LocalDateTime getSignTime() {
        return signTime;
    }

    public void setSignTime(LocalDateTime signTime) {
        this.signTime = signTime;
    }

    public ContractStatus getStatus() {
        return status;
    }

    public void setStatus(ContractStatus status) {
        this.status = status;
    }

    public List<Long> getAgentIds() {
        return agentIds;
    }

    public void setAgentIds(List<Long> agentIds) {
        this.agentIds = agentIds;
    }

    public String getBreachParty() {
        return breachParty;
    }

    public void setBreachParty(String breachParty) {
        this.breachParty = breachParty;
    }

    public String getBreachReason() {
        return breachReason;
    }

    public void setBreachReason(String breachReason) {
        this.breachReason = breachReason;
    }

    public BigDecimal getPenaltyAmount() {
        return penaltyAmount;
    }

    public void setPenaltyAmount(BigDecimal penaltyAmount) {
        this.penaltyAmount = penaltyAmount;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
