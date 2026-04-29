package com.estate.controller;

import com.estate.entity.Commission;
import com.estate.entity.CommissionSplit;
import com.estate.service.CommissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/commissions")
public class CommissionController {

    @Autowired
    private CommissionService commissionService;

    @GetMapping
    public ApiResponse<List<Commission>> list() {
        return ApiResponse.success(commissionService.getAllCommissions());
    }

    @GetMapping("/{id}")
    public ApiResponse<Commission> getById(@PathVariable Long id) {
        return commissionService.getCommission(id)
                .map(ApiResponse::success)
                .orElseGet(() -> ApiResponse.error("佣金记录不存在"));
    }

    @PostMapping("/calculate/{contractId}")
    public ApiResponse<Commission> calculate(@PathVariable Long contractId) {
        try {
            Commission commission = commissionService.calculateCommission(contractId);
            return ApiResponse.success("佣金计算完成", commission);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/approve")
    public ApiResponse<Commission> approve(@PathVariable Long id) {
        try {
            Commission commission = commissionService.approveCommission(id);
            return ApiResponse.success("佣金已审批", commission);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/pay")
    public ApiResponse<Commission> pay(@PathVariable Long id) {
        try {
            Commission commission = commissionService.payCommission(id);
            return ApiResponse.success("佣金已支付", commission);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/contract/{contractId}")
    public ApiResponse<Commission> getByContract(@PathVariable Long contractId) {
        return commissionService.getCommissionByContract(contractId)
                .map(ApiResponse::success)
                .orElseGet(() -> ApiResponse.error("未找到对应合同的佣金记录"));
    }

    @GetMapping("/{commissionId}/splits")
    public ApiResponse<List<CommissionSplit>> getSplitsByCommission(@PathVariable Long commissionId) {
        return ApiResponse.success(commissionService.getSplitsByCommission(commissionId));
    }

    @GetMapping("/agent/{agentId}/splits")
    public ApiResponse<List<CommissionSplit>> getSplitsByAgent(@PathVariable Long agentId) {
        return ApiResponse.success(commissionService.getSplitsByAgent(agentId));
    }

    @PostMapping("/{commissionId}/custom-split")
    public ApiResponse<CommissionSplit> customSplit(@PathVariable Long commissionId, 
                                                      @RequestBody Map<String, Object> params) {
        try {
            Long agentId = Long.valueOf(params.get("agentId").toString());
            BigDecimal ratio = new BigDecimal(params.get("contributionRatio").toString());
            String reasonStr = (String) params.getOrDefault("reason", "SHOWING_AGENT");
            
            CommissionSplit.SplitReason reason;
            try {
                reason = CommissionSplit.SplitReason.valueOf(reasonStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                reason = CommissionSplit.SplitReason.SHOWING_AGENT;
            }

            CommissionSplit split = commissionService.customSplitCommission(
                    commissionId, agentId, ratio, reason);
            return ApiResponse.success("自定义分佣成功", split);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
