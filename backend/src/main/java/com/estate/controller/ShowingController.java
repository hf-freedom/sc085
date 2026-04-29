package com.estate.controller;

import com.estate.entity.ShowingRecord;
import com.estate.service.ShowingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/showings")
public class ShowingController {

    @Autowired
    private ShowingService showingService;

    @GetMapping
    public ApiResponse<List<ShowingRecord>> list() {
        return ApiResponse.success(showingService.getAllShowingRecords());
    }

    @GetMapping("/{id}")
    public ApiResponse<ShowingRecord> getById(@PathVariable Long id) {
        return showingService.getShowingRecord(id)
                .map(ApiResponse::success)
                .orElseGet(() -> ApiResponse.error("带看记录不存在"));
    }

    @PostMapping("/schedule")
    public ApiResponse<ShowingRecord> schedule(@RequestBody Map<String, Object> params) {
        try {
            Long houseSourceId = Long.valueOf(params.get("houseSourceId").toString());
            Long customerId = Long.valueOf(params.get("customerId").toString());
            Long agentId = Long.valueOf(params.get("agentId").toString());
            String appointmentTimeStr = (String) params.get("appointmentTime");
            String remarks = (String) params.getOrDefault("remarks", "");

            LocalDateTime appointmentTime = parseDateTime(appointmentTimeStr);

            ShowingRecord record = showingService.scheduleShowing(
                    houseSourceId, customerId, agentId, appointmentTime, remarks);
            return ApiResponse.success("预约成功", record);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null) {
            return null;
        }
        ZoneId asiaShanghai = ZoneId.of("Asia/Shanghai");
        try {
            if (dateTimeStr.endsWith("Z")) {
                Instant instant = Instant.parse(dateTimeStr);
                return LocalDateTime.ofInstant(instant, asiaShanghai);
            }
            if (dateTimeStr.contains("+") || dateTimeStr.lastIndexOf("-") > 10) {
                return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_DATE_TIME)
                        .atZone(ZoneId.systemDefault())
                        .withZoneSameInstant(asiaShanghai)
                        .toLocalDateTime();
            }
            return LocalDateTime.parse(dateTimeStr);
        } catch (DateTimeParseException e) {
            try {
                return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_DATE_TIME);
            } catch (DateTimeParseException e2) {
                throw new RuntimeException("日期格式解析失败: " + dateTimeStr);
            }
        }
    }

    @PutMapping("/{id}/confirm")
    public ApiResponse<ShowingRecord> confirm(@PathVariable Long id) {
        try {
            ShowingRecord record = showingService.confirmShowing(id);
            return ApiResponse.success("确认成功", record);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/start")
    public ApiResponse<ShowingRecord> start(@PathVariable Long id) {
        try {
            ShowingRecord record = showingService.startShowing(id);
            return ApiResponse.success("开始带看", record);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/complete")
    public ApiResponse<ShowingRecord> complete(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            String feedback = (String) params.getOrDefault("feedback", "");
            Integer rating = params.get("rating") != null ? Integer.parseInt(params.get("rating").toString()) : null;
            Boolean converted = (Boolean) params.getOrDefault("converted", false);

            ShowingRecord record = showingService.completeShowing(id, feedback, rating, converted);
            return ApiResponse.success("带看完成", record);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<ShowingRecord> cancel(@PathVariable Long id, @RequestBody(required = false) Map<String, String> params) {
        try {
            String reason = params != null && params.get("reason") != null ? params.get("reason") : "用户取消";
            ShowingRecord record = showingService.cancelShowing(id, reason);
            return ApiResponse.success("取消成功", record);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/agent/{agentId}")
    public ApiResponse<List<ShowingRecord>> getByAgent(@PathVariable Long agentId) {
        return ApiResponse.success(showingService.getShowingRecordsByAgent(agentId));
    }

    @GetMapping("/customer/{customerId}")
    public ApiResponse<List<ShowingRecord>> getByCustomer(@PathVariable Long customerId) {
        return ApiResponse.success(showingService.getShowingRecordsByCustomer(customerId));
    }

    @GetMapping("/house/{houseSourceId}")
    public ApiResponse<List<ShowingRecord>> getByHouse(@PathVariable Long houseSourceId) {
        return ApiResponse.success(showingService.getShowingRecordsByHouse(houseSourceId));
    }
}
