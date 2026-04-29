package com.estate.controller;

import com.estate.entity.IntentMoney;
import com.estate.service.IntentMoneyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/intent-money")
public class IntentMoneyController {

    @Autowired
    private IntentMoneyService intentMoneyService;

    @GetMapping
    public ApiResponse<List<IntentMoney>> list() {
        return ApiResponse.success(intentMoneyService.getAllIntentMonies());
    }

    @GetMapping("/{id}")
    public ApiResponse<IntentMoney> getById(@PathVariable Long id) {
        return intentMoneyService.getIntentMoney(id)
                .map(ApiResponse::success)
                .orElseGet(() -> ApiResponse.error("意向金记录不存在"));
    }

    @PostMapping("/pay")
    public ApiResponse<IntentMoney> pay(@RequestBody Map<String, Object> params) {
        try {
            Long houseSourceId = Long.valueOf(params.get("houseSourceId").toString());
            Long customerId = Long.valueOf(params.get("customerId").toString());
            Long agentId = Long.valueOf(params.get("agentId").toString());
            BigDecimal amount = new BigDecimal(params.get("amount").toString());
            BigDecimal expectedPrice = params.get("expectedPrice") != null 
                    ? new BigDecimal(params.get("expectedPrice").toString()) : null;
            String remarks = (String) params.getOrDefault("remarks", "");

            IntentMoney intentMoney = intentMoneyService.payIntentMoney(
                    houseSourceId, customerId, agentId, amount, expectedPrice, remarks);
            return ApiResponse.success("意向金支付成功，房源已锁定", intentMoney);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/convert")
    public ApiResponse<IntentMoney> convert(@PathVariable Long id, @RequestBody Map<String, Long> params) {
        try {
            Long contractId = params.get("contractId");
            if (contractId == null) {
                return ApiResponse.error("合同ID不能为空");
            }
            IntentMoney intentMoney = intentMoneyService.convertToHousePayment(id, contractId);
            return ApiResponse.success("意向金已转换为房款", intentMoney);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/customer-breach")
    public ApiResponse<IntentMoney> customerBreach(@PathVariable Long id, @RequestBody Map<String, String> params) {
        try {
            String reason = params != null && params.get("reason") != null ? params.get("reason") : "客户违约";
            IntentMoney intentMoney = intentMoneyService.handleCustomerBreach(id, reason);
            return ApiResponse.success("已处理客户违约，扣除20%意向金", intentMoney);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/owner-breach")
    public ApiResponse<IntentMoney> ownerBreach(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            String reason = params != null && params.get("reason") != null 
                    ? params.get("reason").toString() : "业主违约";
            BigDecimal penalty = params != null && params.get("penaltyAmount") != null
                    ? new BigDecimal(params.get("penaltyAmount").toString()) : null;
            
            IntentMoney intentMoney = intentMoneyService.handleOwnerBreach(id, reason, penalty);
            return ApiResponse.success("已处理业主违约，意向金已退回并生成赔付", intentMoney);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/unlock")
    public ApiResponse<IntentMoney> unlock(@PathVariable Long id) {
        try {
            IntentMoney intentMoney = intentMoneyService.unlockIntentMoney(id);
            return ApiResponse.success("房源已解锁，意向金已退回", intentMoney);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/house/{houseSourceId}")
    public ApiResponse<List<IntentMoney>> getByHouse(@PathVariable Long houseSourceId) {
        return ApiResponse.success(intentMoneyService.getIntentMoniesByHouse(houseSourceId));
    }

    @GetMapping("/customer/{customerId}")
    public ApiResponse<List<IntentMoney>> getByCustomer(@PathVariable Long customerId) {
        return ApiResponse.success(intentMoneyService.getIntentMoniesByCustomer(customerId));
    }
}
