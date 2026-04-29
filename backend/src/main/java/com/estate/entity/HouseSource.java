package com.estate.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 房源实体
 */
public class HouseSource {
    private Long id;
    private String houseNo;
    private String address;
    private String area;
    private Integer bedrooms;
    private Integer livingRooms;
    private String ownerName;
    private String ownerPhone;
    private BigDecimal listingPrice;
    private HouseStatus status;
    private Boolean exclusiveAgreement;
    private LocalDateTime listingTime;
    private List<LocalDateTime> availableViewingTimes;
    private LocalDateTime lockTime;
    private Long lockedByCustomerId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public enum HouseStatus {
        AVAILABLE,
        LOCKED,
        SOLD,
        OFF_MARKET
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getHouseNo() {
        return houseNo;
    }

    public void setHouseNo(String houseNo) {
        this.houseNo = houseNo;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public Integer getBedrooms() {
        return bedrooms;
    }

    public void setBedrooms(Integer bedrooms) {
        this.bedrooms = bedrooms;
    }

    public Integer getLivingRooms() {
        return livingRooms;
    }

    public void setLivingRooms(Integer livingRooms) {
        this.livingRooms = livingRooms;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getOwnerPhone() {
        return ownerPhone;
    }

    public void setOwnerPhone(String ownerPhone) {
        this.ownerPhone = ownerPhone;
    }

    public BigDecimal getListingPrice() {
        return listingPrice;
    }

    public void setListingPrice(BigDecimal listingPrice) {
        this.listingPrice = listingPrice;
    }

    public HouseStatus getStatus() {
        return status;
    }

    public void setStatus(HouseStatus status) {
        this.status = status;
    }

    public Boolean getExclusiveAgreement() {
        return exclusiveAgreement;
    }

    public void setExclusiveAgreement(Boolean exclusiveAgreement) {
        this.exclusiveAgreement = exclusiveAgreement;
    }

    public LocalDateTime getListingTime() {
        return listingTime;
    }

    public void setListingTime(LocalDateTime listingTime) {
        this.listingTime = listingTime;
    }

    public List<LocalDateTime> getAvailableViewingTimes() {
        return availableViewingTimes;
    }

    public void setAvailableViewingTimes(List<LocalDateTime> availableViewingTimes) {
        this.availableViewingTimes = availableViewingTimes;
    }

    public LocalDateTime getLockTime() {
        return lockTime;
    }

    public void setLockTime(LocalDateTime lockTime) {
        this.lockTime = lockTime;
    }

    public Long getLockedByCustomerId() {
        return lockedByCustomerId;
    }

    public void setLockedByCustomerId(Long lockedByCustomerId) {
        this.lockedByCustomerId = lockedByCustomerId;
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
