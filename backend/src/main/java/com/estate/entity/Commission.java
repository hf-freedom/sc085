package com.estate.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 佣金实体
 */
public class Commission {
    private Long id;
    private String commissionNo;
    private Long contractId;
    private String contractNo;
    private Long houseSourceId;
    private String houseAddress;
    private BigDecimal transactionPrice;
    private BigDecimal totalCommission;
    private CommissionStatus status;
    private LocalDateTime calculateTime;
    private LocalDateTime payoutTime;
    private String remarks;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public enum CommissionStatus {
        PENDING,
        CALCULATED,
        APPROVED,
        PAID,
        CANCELLED
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCommissionNo() {
        return commissionNo;
    }

    public void setCommissionNo(String commissionNo) {
        this.commissionNo = commissionNo;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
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

    public BigDecimal getTransactionPrice() {
        return transactionPrice;
    }

    public void setTransactionPrice(BigDecimal transactionPrice) {
        this.transactionPrice = transactionPrice;
    }

    public BigDecimal getTotalCommission() {
        return totalCommission;
    }

    public void setTotalCommission(BigDecimal totalCommission) {
        this.totalCommission = totalCommission;
    }

    public CommissionStatus getStatus() {
        return status;
    }

    public void setStatus(CommissionStatus status) {
        this.status = status;
    }

    public LocalDateTime getCalculateTime() {
        return calculateTime;
    }

    public void setCalculateTime(LocalDateTime calculateTime) {
        this.calculateTime = calculateTime;
    }

    public LocalDateTime getPayoutTime() {
        return payoutTime;
    }

    public void setPayoutTime(LocalDateTime payoutTime) {
        this.payoutTime = payoutTime;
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
