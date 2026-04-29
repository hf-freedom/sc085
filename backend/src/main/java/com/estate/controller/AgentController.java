package com.estate.controller;

import com.estate.entity.Agent;
import com.estate.repository.InMemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    @Autowired
    private InMemoryDataStore dataStore;

    @GetMapping
    public ApiResponse<List<Agent>> list() {
        return ApiResponse.success(dataStore.getAllAgents());
    }

    @GetMapping("/{id}")
    public ApiResponse<Agent> getById(@PathVariable Long id) {
        Agent agent = dataStore.getAgents().get(id);
        if (agent == null) {
            return ApiResponse.error("经纪人不存在");
        }
        return ApiResponse.success(agent);
    }

    @PostMapping
    public ApiResponse<Agent> create(@RequestBody Agent agent) {
        agent.setId(dataStore.getNextAgentId());
        if (agent.getStatus() == null) {
            agent.setStatus(Agent.AgentStatus.ACTIVE);
        }
        if (agent.getTotalCommission() == null) {
            agent.setTotalCommission(java.math.BigDecimal.ZERO);
        }
        if (agent.getJoinTime() == null) {
            agent.setJoinTime(LocalDateTime.now());
        }
        agent.setCreateTime(LocalDateTime.now());
        agent.setUpdateTime(LocalDateTime.now());
        dataStore.getAgents().put(agent.getId(), agent);
        return ApiResponse.success(agent);
    }

    @PutMapping("/{id}")
    public ApiResponse<Agent> update(@PathVariable Long id, @RequestBody Agent agent) {
        Agent existing = dataStore.getAgents().get(id);
        if (existing == null) {
            return ApiResponse.error("经纪人不存在");
        }
        
        if (agent.getName() != null) existing.setName(agent.getName());
        if (agent.getPhone() != null) existing.setPhone(agent.getPhone());
        if (agent.getEmployeeNo() != null) existing.setEmployeeNo(agent.getEmployeeNo());
        if (agent.getDepartment() != null) existing.setDepartment(agent.getDepartment());
        if (agent.getPosition() != null) existing.setPosition(agent.getPosition());
        if (agent.getStatus() != null) existing.setStatus(agent.getStatus());
        
        existing.setUpdateTime(LocalDateTime.now());
        dataStore.getAgents().put(id, existing);
        return ApiResponse.success(existing);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        Agent agent = dataStore.getAgents().remove(id);
        if (agent == null) {
            return ApiResponse.error("经纪人不存在");
        }
        return ApiResponse.success(true);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Agent> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Agent agent = dataStore.getAgents().get(id);
        if (agent == null) {
            return ApiResponse.error("经纪人不存在");
        }
        try {
            Agent.AgentStatus agentStatus = Agent.AgentStatus.valueOf(status.toUpperCase());
            agent.setStatus(agentStatus);
            agent.setUpdateTime(LocalDateTime.now());
            dataStore.getAgents().put(id, agent);
            return ApiResponse.success(agent);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error("无效的状态值");
        }
    }
}
