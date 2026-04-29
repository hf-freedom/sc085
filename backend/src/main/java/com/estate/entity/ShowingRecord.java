package com.estate.entity;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 带看记录实体
 */
public class ShowingRecord {
    private Long id;
    private String showingNo;
    private Long houseSourceId;
    private String houseAddress;
    private Long customerId;
    private String customerName;
    private Long agentId;
    private String agentName;
    private LocalDateTime appointmentTime;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private ShowingStatus status;
    private String customerFeedback;
    private Integer rating;
    private Boolean converted;
    private String remarks;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public enum ShowingStatus {
        APPOINTED,
        CONFIRMED,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED,
        NO_SHOW
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getShowingNo() {
        return showingNo;
    }

    public void setShowingNo(String showingNo) {
        this.showingNo = showingNo;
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

    public LocalDateTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(LocalDateTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public LocalDateTime getActualStartTime() {
        return actualStartTime;
    }

    public void setActualStartTime(LocalDateTime actualStartTime) {
        this.actualStartTime = actualStartTime;
    }

    public LocalDateTime getActualEndTime() {
        return actualEndTime;
    }

    public void setActualEndTime(LocalDateTime actualEndTime) {
        this.actualEndTime = actualEndTime;
    }

    public ShowingStatus getStatus() {
        return status;
    }

    public void setStatus(ShowingStatus status) {
        this.status = status;
    }

    public String getCustomerFeedback() {
        return customerFeedback;
    }

    public void setCustomerFeedback(String customerFeedback) {
        this.customerFeedback = customerFeedback;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public Boolean getConverted() {
        return converted;
    }

    public void setConverted(Boolean converted) {
        this.converted = converted;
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
