package com.estate.controller;

import com.estate.entity.HouseSource;
import com.estate.repository.InMemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/houses")
public class HouseSourceController {

    @Autowired
    private InMemoryDataStore dataStore;

    @GetMapping
    public ApiResponse<List<HouseSource>> list() {
        return ApiResponse.success(dataStore.getAllHouseSources());
    }

    @GetMapping("/{id}")
    public ApiResponse<HouseSource> getById(@PathVariable Long id) {
        HouseSource house = dataStore.getHouseSources().get(id);
        if (house == null) {
            return ApiResponse.error("房源不存在");
        }
        return ApiResponse.success(house);
    }

    @PostMapping
    public ApiResponse<HouseSource> create(@RequestBody HouseSource house) {
        house.setId(dataStore.getNextHouseSourceId());
        house.setHouseNo("HS" + String.format("%03d", house.getId()));
        if (house.getStatus() == null) {
            house.setStatus(HouseSource.HouseStatus.AVAILABLE);
        }
        if (house.getExclusiveAgreement() == null) {
            house.setExclusiveAgreement(false);
        }
        house.setListingTime(LocalDateTime.now());
        house.setCreateTime(LocalDateTime.now());
        house.setUpdateTime(LocalDateTime.now());
        dataStore.getHouseSources().put(house.getId(), house);
        return ApiResponse.success(house);
    }

    @PutMapping("/{id}")
    public ApiResponse<HouseSource> update(@PathVariable Long id, @RequestBody HouseSource house) {
        HouseSource existing = dataStore.getHouseSources().get(id);
        if (existing == null) {
            return ApiResponse.error("房源不存在");
        }
        
        if (house.getAddress() != null) existing.setAddress(house.getAddress());
        if (house.getArea() != null) existing.setArea(house.getArea());
        if (house.getBedrooms() != null) existing.setBedrooms(house.getBedrooms());
        if (house.getLivingRooms() != null) existing.setLivingRooms(house.getLivingRooms());
        if (house.getOwnerName() != null) existing.setOwnerName(house.getOwnerName());
        if (house.getOwnerPhone() != null) existing.setOwnerPhone(house.getOwnerPhone());
        if (house.getListingPrice() != null) existing.setListingPrice(house.getListingPrice());
        if (house.getStatus() != null) existing.setStatus(house.getStatus());
        if (house.getExclusiveAgreement() != null) existing.setExclusiveAgreement(house.getExclusiveAgreement());
        if (house.getAvailableViewingTimes() != null) existing.setAvailableViewingTimes(house.getAvailableViewingTimes());
        
        existing.setUpdateTime(LocalDateTime.now());
        dataStore.getHouseSources().put(id, existing);
        return ApiResponse.success(existing);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        HouseSource house = dataStore.getHouseSources().remove(id);
        if (house == null) {
            return ApiResponse.error("房源不存在");
        }
        return ApiResponse.success(true);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<HouseSource> updateStatus(@PathVariable Long id, @RequestParam String status) {
        HouseSource house = dataStore.getHouseSources().get(id);
        if (house == null) {
            return ApiResponse.error("房源不存在");
        }
        try {
            HouseSource.HouseStatus houseStatus = HouseSource.HouseStatus.valueOf(status.toUpperCase());
            house.setStatus(houseStatus);
            house.setUpdateTime(LocalDateTime.now());
            dataStore.getHouseSources().put(id, house);
            return ApiResponse.success(house);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error("无效的状态值");
        }
    }
}
