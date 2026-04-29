package com.estate.service;

import com.estate.entity.*;
import com.estate.repository.InMemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 带看管理服务
 */
@Service
public class ShowingService {

    @Autowired
    private InMemoryDataStore dataStore;

    /**
     * 预约带看
     * 校验房源状态和业主可看时间
     */
    public ShowingRecord scheduleShowing(Long houseSourceId, Long customerId, Long agentId,
                                         LocalDateTime appointmentTime, String remarks) {
        HouseSource houseSource = dataStore.getHouseSources().get(houseSourceId);
        if (houseSource == null) {
            throw new RuntimeException("房源不存在");
        }

        if (houseSource.getStatus() != HouseSource.HouseStatus.AVAILABLE) {
            throw new RuntimeException("房源当前状态为" + houseSource.getStatus() + "，无法预约带看");
        }

        if (appointmentTime.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("预约时间不能早于当前时间");
        }

        int hour = appointmentTime.getHour();
        if (hour < 9 || hour >= 18) {
            throw new RuntimeException("带看时间只能在 9:00-18:00 之间");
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
            throw new RuntimeException("经纪人当前状态为" + agent.getStatus() + "，无法安排带看");
        }

        boolean hasConflict = dataStore.getAllShowingRecords().stream()
                .anyMatch(r -> r.getAgentId().equals(agentId)
                        && r.getStatus() == ShowingRecord.ShowingStatus.APPOINTED
                        && isSameTimeSlot(r.getAppointmentTime(), appointmentTime));
        
        if (hasConflict) {
            throw new RuntimeException("该经纪人在该时间段已有其他带看安排");
        }

        ShowingRecord record = new ShowingRecord();
        record.setId(dataStore.getNextShowingRecordId());
        record.setShowingNo(generateShowingNo());
        record.setHouseSourceId(houseSourceId);
        record.setHouseAddress(houseSource.getAddress());
        record.setCustomerId(customerId);
        record.setCustomerName(customer.getName());
        record.setAgentId(agentId);
        record.setAgentName(agent.getName());
        record.setAppointmentTime(appointmentTime);
        record.setStatus(ShowingRecord.ShowingStatus.APPOINTED);
        record.setConverted(false);
        record.setRemarks(remarks);
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());

        dataStore.getShowingRecords().put(record.getId(), record);
        return record;
    }

    /**
     * 确认带看
     */
    public ShowingRecord confirmShowing(Long showingId) {
        ShowingRecord record = dataStore.getShowingRecords().get(showingId);
        if (record == null) {
            throw new RuntimeException("带看记录不存在");
        }

        if (record.getStatus() != ShowingRecord.ShowingStatus.APPOINTED) {
            throw new RuntimeException("当前带看状态为" + record.getStatus() + "，无法确认");
        }

        record.setStatus(ShowingRecord.ShowingStatus.CONFIRMED);
        record.setUpdateTime(LocalDateTime.now());
        return record;
    }

    /**
     * 开始带看
     */
    public ShowingRecord startShowing(Long showingId) {
        ShowingRecord record = dataStore.getShowingRecords().get(showingId);
        if (record == null) {
            throw new RuntimeException("带看记录不存在");
        }

        if (record.getStatus() != ShowingRecord.ShowingStatus.CONFIRMED) {
            throw new RuntimeException("当前带看状态为" + record.getStatus() + "，无法开始");
        }

        record.setStatus(ShowingRecord.ShowingStatus.IN_PROGRESS);
        record.setActualStartTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        return record;
    }

    /**
     * 完成带看
     */
    public ShowingRecord completeShowing(Long showingId, String feedback, Integer rating, Boolean converted) {
        ShowingRecord record = dataStore.getShowingRecords().get(showingId);
        if (record == null) {
            throw new RuntimeException("带看记录不存在");
        }

        if (record.getStatus() != ShowingRecord.ShowingStatus.IN_PROGRESS) {
            throw new RuntimeException("当前带看状态为" + record.getStatus() + "，无法完成");
        }

        record.setStatus(ShowingRecord.ShowingStatus.COMPLETED);
        record.setActualEndTime(LocalDateTime.now());
        record.setCustomerFeedback(feedback);
        record.setRating(rating);
        record.setConverted(converted != null && converted);
        record.setUpdateTime(LocalDateTime.now());

        if (converted != null && converted) {
            Customer customer = dataStore.getCustomers().get(record.getCustomerId());
            if (customer != null) {
                customer.setStatus(Customer.CustomerStatus.INTENT);
                customer.setUpdateTime(LocalDateTime.now());
            }
        }

        return record;
    }

    /**
     * 取消带看
     */
    public ShowingRecord cancelShowing(Long showingId, String reason) {
        ShowingRecord record = dataStore.getShowingRecords().get(showingId);
        if (record == null) {
            throw new RuntimeException("带看记录不存在");
        }

        if (record.getStatus() == ShowingRecord.ShowingStatus.COMPLETED
                || record.getStatus() == ShowingRecord.ShowingStatus.CANCELLED) {
            throw new RuntimeException("当前带看状态为" + record.getStatus() + "，无法取消");
        }

        record.setStatus(ShowingRecord.ShowingStatus.CANCELLED);
        record.setRemarks(reason != null ? reason : "带看已取消");
        record.setUpdateTime(LocalDateTime.now());
        return record;
    }

    /**
     * 获取带看记录
     */
    public Optional<ShowingRecord> getShowingRecord(Long id) {
        return Optional.ofNullable(dataStore.getShowingRecords().get(id));
    }

    /**
     * 获取所有带看记录
     */
    public List<ShowingRecord> getAllShowingRecords() {
        return dataStore.getAllShowingRecords();
    }

    /**
     * 根据经纪人获取带看记录
     */
    public List<ShowingRecord> getShowingRecordsByAgent(Long agentId) {
        return dataStore.getAllShowingRecords().stream()
                .filter(r -> r.getAgentId().equals(agentId))
                .collect(Collectors.toList());
    }

    /**
     * 根据客户获取带看记录
     */
    public List<ShowingRecord> getShowingRecordsByCustomer(Long customerId) {
        return dataStore.getAllShowingRecords().stream()
                .filter(r -> r.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    /**
     * 根据房源获取带看记录
     */
    public List<ShowingRecord> getShowingRecordsByHouse(Long houseSourceId) {
        return dataStore.getAllShowingRecords().stream()
                .filter(r -> r.getHouseSourceId().equals(houseSourceId))
                .collect(Collectors.toList());
    }

    private boolean isSameTimeSlot(LocalDateTime time1, LocalDateTime time2) {
        if (time1 == null || time2 == null) {
            return false;
        }
        return time1.getYear() == time2.getYear()
                && time1.getMonth() == time2.getMonth()
                && time1.getDayOfMonth() == time2.getDayOfMonth()
                && time1.getHour() == time2.getHour();
    }

    private String generateShowingNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return "DK" + LocalDateTime.now().format(formatter) + 
                String.format("%03d", (int) (Math.random() * 1000));
    }
}
