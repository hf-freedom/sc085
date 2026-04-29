package com.estate.controller;

import com.estate.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/monthly")
    public ApiResponse<ReportService.MonthlyReport> getMonthlyReport(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        
        LocalDate now = LocalDate.now();
        int targetYear = year != null ? year : now.getYear();
        int targetMonth = month != null ? month : now.getMonthValue();

        try {
            ReportService.MonthlyReport report = reportService.generateMonthlyReport(targetYear, targetMonth);
            return ApiResponse.success(report);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/current")
    public ApiResponse<ReportService.MonthlyReport> getCurrentMonthReport() {
        LocalDate now = LocalDate.now();
        try {
            ReportService.MonthlyReport report = reportService.generateMonthlyReport(
                    now.getYear(), now.getMonthValue());
            return ApiResponse.success(report);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
