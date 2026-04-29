package com.estate.controller;

import com.estate.entity.Customer;
import com.estate.repository.InMemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private InMemoryDataStore dataStore;

    @GetMapping
    public ApiResponse<List<Customer>> list() {
        return ApiResponse.success(dataStore.getAllCustomers());
    }

    @GetMapping("/{id}")
    public ApiResponse<Customer> getById(@PathVariable Long id) {
        Customer customer = dataStore.getCustomers().get(id);
        if (customer == null) {
            return ApiResponse.error("客户不存在");
        }
        return ApiResponse.success(customer);
    }

    @PostMapping
    public ApiResponse<Customer> create(@RequestBody Customer customer) {
        customer.setId(dataStore.getNextCustomerId());
        if (customer.getStatus() == null) {
            customer.setStatus(Customer.CustomerStatus.NEW);
        }
        customer.setCreateTime(LocalDateTime.now());
        customer.setUpdateTime(LocalDateTime.now());
        dataStore.getCustomers().put(customer.getId(), customer);
        return ApiResponse.success(customer);
    }

    @PutMapping("/{id}")
    public ApiResponse<Customer> update(@PathVariable Long id, @RequestBody Customer customer) {
        Customer existing = dataStore.getCustomers().get(id);
        if (existing == null) {
            return ApiResponse.error("客户不存在");
        }
        
        if (customer.getName() != null) existing.setName(customer.getName());
        if (customer.getPhone() != null) existing.setPhone(customer.getPhone());
        if (customer.getRequirement() != null) existing.setRequirement(customer.getRequirement());
        if (customer.getBudget() != null) existing.setBudget(customer.getBudget());
        if (customer.getPreferredArea() != null) existing.setPreferredArea(customer.getPreferredArea());
        if (customer.getMinBedrooms() != null) existing.setMinBedrooms(customer.getMinBedrooms());
        if (customer.getMaxBedrooms() != null) existing.setMaxBedrooms(customer.getMaxBedrooms());
        if (customer.getAssignedAgentId() != null) existing.setAssignedAgentId(customer.getAssignedAgentId());
        if (customer.getAssignedAgentName() != null) existing.setAssignedAgentName(customer.getAssignedAgentName());
        if (customer.getStatus() != null) existing.setStatus(customer.getStatus());
        
        existing.setUpdateTime(LocalDateTime.now());
        dataStore.getCustomers().put(id, existing);
        return ApiResponse.success(existing);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        Customer customer = dataStore.getCustomers().remove(id);
        if (customer == null) {
            return ApiResponse.error("客户不存在");
        }
        return ApiResponse.success(true);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Customer> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Customer customer = dataStore.getCustomers().get(id);
        if (customer == null) {
            return ApiResponse.error("客户不存在");
        }
        try {
            Customer.CustomerStatus customerStatus = Customer.CustomerStatus.valueOf(status.toUpperCase());
            customer.setStatus(customerStatus);
            customer.setUpdateTime(LocalDateTime.now());
            dataStore.getCustomers().put(id, customer);
            return ApiResponse.success(customer);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error("无效的状态值");
        }
    }

    @GetMapping("/agent/{agentId}")
    public ApiResponse<List<Customer>> getByAgent(@PathVariable Long agentId) {
        List<Customer> customers = dataStore.getAllCustomers().stream()
                .filter(c -> agentId.equals(c.getAssignedAgentId()))
                .collect(Collectors.toList());
        return ApiResponse.success(customers);
    }
}
