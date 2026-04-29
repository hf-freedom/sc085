package com.estate.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 佣金分佣记录实体
 */
public class CommissionSplit {
    private Long id;
    private Long commissionId;
    private String commissionNo;
    private Long agentId;
    private String agentName;
    private BigDecimal contributionRatio;
    private BigDecimal splitAmount;
    private SplitReason reason;
    private SplitStatus status;
    private LocalDateTime calculateTime;
    private LocalDateTime payoutTime;
    private String remarks;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public enum SplitReason {
        LEAD_SOURCE,
        SHOWING_AGENT,
        NEGOTIATION,
        CLOSING,
        REFERRAL
    }

    public enum SplitStatus {
        PENDING,
        APPROVED,
        PAID
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCommissionId() {
        return commissionId;
    }

    public void setCommissionId(Long commissionId) {
        this.commissionId = commissionId;
    }

    public String getCommissionNo() {
        return commissionNo;
    }

    public void setCommissionNo(String commissionNo) {
        this.commissionNo = commissionNo;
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

    public BigDecimal getContributionRatio() {
        return contributionRatio;
    }

    public void setContributionRatio(BigDecimal contributionRatio) {
        this.contributionRatio = contributionRatio;
    }

    public BigDecimal getSplitAmount() {
        return splitAmount;
    }

    public void setSplitAmount(BigDecimal splitAmount) {
        this.splitAmount = splitAmount;
    }

    public SplitReason getReason() {
        return reason;
    }

    public void setReason(SplitReason reason) {
        this.reason = reason;
    }

    public SplitStatus getStatus() {
        return status;
    }

    public void setStatus(SplitStatus status) {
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
