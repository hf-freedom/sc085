package com.estate.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 意向金实体
 */
public class IntentMoney {
    private Long id;
    private String intentNo;
    private Long houseSourceId;
    private String houseAddress;
    private Long customerId;
    private String customerName;
    private Long agentId;
    private String agentName;
    private BigDecimal amount;
    private BigDecimal expectedPrice;
    private LocalDateTime payTime;
    private IntentStatus status;
    private LocalDateTime lockStartTime;
    private LocalDateTime lockEndTime;
    private Long contractId;
    private String breachReason;
    private BigDecimal deductionAmount;
    private BigDecimal refundAmount;
    private String remarks;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public enum IntentStatus {
        PENDING_PAYMENT,
        PAID,
        LOCKED,
        CONVERTED,
        REFUNDED,
        BREACHED
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIntentNo() {
        return intentNo;
    }

    public void setIntentNo(String intentNo) {
        this.intentNo = intentNo;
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

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getExpectedPrice() {
        return expectedPrice;
    }

    public void setExpectedPrice(BigDecimal expectedPrice) {
        this.expectedPrice = expectedPrice;
    }

    public LocalDateTime getPayTime() {
        return payTime;
    }

    public void setPayTime(LocalDateTime payTime) {
        this.payTime = payTime;
    }

    public IntentStatus getStatus() {
        return status;
    }

    public void setStatus(IntentStatus status) {
        this.status = status;
    }

    public LocalDateTime getLockStartTime() {
        return lockStartTime;
    }

    public void setLockStartTime(LocalDateTime lockStartTime) {
        this.lockStartTime = lockStartTime;
    }

    public LocalDateTime getLockEndTime() {
        return lockEndTime;
    }

    public void setLockEndTime(LocalDateTime lockEndTime) {
        this.lockEndTime = lockEndTime;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public String getBreachReason() {
        return breachReason;
    }

    public void setBreachReason(String breachReason) {
        this.breachReason = breachReason;
    }

    public BigDecimal getDeductionAmount() {
        return deductionAmount;
    }

    public void setDeductionAmount(BigDecimal deductionAmount) {
        this.deductionAmount = deductionAmount;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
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
