package com.estate.repository;

import com.estate.entity.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存数据存储
 */
@Component
public class InMemoryDataStore {
    private final Map<Long, HouseSource> houseSources = new ConcurrentHashMap<>();
    private final Map<Long, Customer> customers = new ConcurrentHashMap<>();
    private final Map<Long, Agent> agents = new ConcurrentHashMap<>();
    private final Map<Long, ShowingRecord> showingRecords = new ConcurrentHashMap<>();
    private final Map<Long, IntentMoney> intentMonies = new ConcurrentHashMap<>();
    private final Map<Long, Contract> contracts = new ConcurrentHashMap<>();
    private final Map<Long, Commission> commissions = new ConcurrentHashMap<>();
    private final Map<Long, CommissionSplit> commissionSplits = new ConcurrentHashMap<>();

    private final AtomicLong houseSourceIdCounter = new AtomicLong(1);
    private final AtomicLong customerIdCounter = new AtomicLong(1);
    private final AtomicLong agentIdCounter = new AtomicLong(1);
    private final AtomicLong showingRecordIdCounter = new AtomicLong(1);
    private final AtomicLong intentMoneyIdCounter = new AtomicLong(1);
    private final AtomicLong contractIdCounter = new AtomicLong(1);
    private final AtomicLong commissionIdCounter = new AtomicLong(1);
    private final AtomicLong commissionSplitIdCounter = new AtomicLong(1);

    public Long getNextHouseSourceId() {
        return houseSourceIdCounter.getAndIncrement();
    }

    public Long getNextCustomerId() {
        return customerIdCounter.getAndIncrement();
    }

    public Long getNextAgentId() {
        return agentIdCounter.getAndIncrement();
    }

    public Long getNextShowingRecordId() {
        return showingRecordIdCounter.getAndIncrement();
    }

    public Long getNextIntentMoneyId() {
        return intentMoneyIdCounter.getAndIncrement();
    }

    public Long getNextContractId() {
        return contractIdCounter.getAndIncrement();
    }

    public Long getNextCommissionId() {
        return commissionIdCounter.getAndIncrement();
    }

    public Long getNextCommissionSplitId() {
        return commissionSplitIdCounter.getAndIncrement();
    }

    public Map<Long, HouseSource> getHouseSources() {
        return houseSources;
    }

    public Map<Long, Customer> getCustomers() {
        return customers;
    }

    public Map<Long, Agent> getAgents() {
        return agents;
    }

    public Map<Long, ShowingRecord> getShowingRecords() {
        return showingRecords;
    }

    public Map<Long, IntentMoney> getIntentMonies() {
        return intentMonies;
    }

    public Map<Long, Contract> getContracts() {
        return contracts;
    }

    public Map<Long, Commission> getCommissions() {
        return commissions;
    }

    public Map<Long, CommissionSplit> getCommissionSplits() {
        return commissionSplits;
    }

    public List<HouseSource> getAllHouseSources() {
        return new ArrayList<>(houseSources.values());
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers.values());
    }

    public List<Agent> getAllAgents() {
        return new ArrayList<>(agents.values());
    }

    public List<ShowingRecord> getAllShowingRecords() {
        return new ArrayList<>(showingRecords.values());
    }

    public List<IntentMoney> getAllIntentMonies() {
        return new ArrayList<>(intentMonies.values());
    }

    public List<Contract> getAllContracts() {
        return new ArrayList<>(contracts.values());
    }

    public List<Commission> getAllCommissions() {
        return new ArrayList<>(commissions.values());
    }

    public List<CommissionSplit> getAllCommissionSplits() {
        return new ArrayList<>(commissionSplits.values());
    }
}
