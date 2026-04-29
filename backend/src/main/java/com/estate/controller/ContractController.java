package com.estate.controller;

import com.estate.entity.Contract;
import com.estate.service.ContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contracts")
public class ContractController {

    @Autowired
    private ContractService contractService;

    @GetMapping
    public ApiResponse<List<Contract>> list() {
        return ApiResponse.success(contractService.getAllContracts());
    }

    @GetMapping("/{id}")
    public ApiResponse<Contract> getById(@PathVariable Long id) {
        return contractService.getContract(id)
                .map(ApiResponse::success)
                .orElseGet(() -> ApiResponse.error("合同记录不存在"));
    }

    @PostMapping("/create")
    public ApiResponse<Contract> create(@RequestBody Map<String, Object> params) {
        try {
            Long houseSourceId = Long.valueOf(params.get("houseSourceId").toString());
            Long customerId = Long.valueOf(params.get("customerId").toString());
            Long intentMoneyId = Long.valueOf(params.get("intentMoneyId").toString());
            @SuppressWarnings("unchecked")
            List<Long> agentIds = (List<Long>) params.get("agentIds");
            BigDecimal transactionPrice = new BigDecimal(params.get("transactionPrice").toString());
            String remarks = (String) params.getOrDefault("remarks", "");

            Contract contract = contractService.createContract(
                    houseSourceId, customerId, intentMoneyId, agentIds, transactionPrice, remarks);
            return ApiResponse.success("签约成功", contract);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/activate")
    public ApiResponse<Contract> activate(@PathVariable Long id) {
        try {
            Contract contract = contractService.activateContract(id);
            return ApiResponse.success("合同已生效", contract);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/complete")
    public ApiResponse<Contract> complete(@PathVariable Long id) {
        try {
            Contract contract = contractService.completeContract(id);
            return ApiResponse.success("交易已完成", contract);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/customer-breach")
    public ApiResponse<Contract> customerBreach(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            String reason = params != null && params.get("reason") != null 
                    ? params.get("reason").toString() : "客户违约";
            BigDecimal penalty = params != null && params.get("penaltyAmount") != null
                    ? new BigDecimal(params.get("penaltyAmount").toString()) : null;
            
            Contract contract = contractService.handleCustomerBreach(id, reason, penalty);
            return ApiResponse.success("已处理客户违约", contract);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/owner-breach")
    public ApiResponse<Contract> ownerBreach(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            String reason = params != null && params.get("reason") != null 
                    ? params.get("reason").toString() : "业主违约";
            BigDecimal penalty = params != null && params.get("penaltyAmount") != null
                    ? new BigDecimal(params.get("penaltyAmount").toString()) : null;
            
            Contract contract = contractService.handleOwnerBreach(id, reason, penalty);
            return ApiResponse.success("已处理业主违约", contract);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/terminate")
    public ApiResponse<Contract> terminate(@PathVariable Long id, @RequestBody(required = false) Map<String, String> params) {
        try {
            String reason = params != null && params.get("reason") != null ? params.get("reason") : "合同终止";
            Contract contract = contractService.terminateContract(id, reason);
            return ApiResponse.success("合同已终止", contract);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/customer/{customerId}")
    public ApiResponse<List<Contract>> getByCustomer(@PathVariable Long customerId) {
        return ApiResponse.success(contractService.getContractsByCustomer(customerId));
    }

    @GetMapping("/house/{houseSourceId}")
    public ApiResponse<List<Contract>> getByHouse(@PathVariable Long houseSourceId) {
        return ApiResponse.success(contractService.getContractsByHouse(houseSourceId));
    }
}
