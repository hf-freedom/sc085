package com.estate.config;

import com.estate.entity.*;
import com.estate.repository.InMemoryDataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 数据初始化组件
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private InMemoryDataStore dataStore;

    @Override
    public void run(String... args) throws Exception {
        initAgents();
        initCustomers();
        initHouseSources();
    }

    private void initAgents() {
        Agent agent1 = new Agent();
        agent1.setId(dataStore.getNextAgentId());
        agent1.setName("张三");
        agent1.setPhone("13800138001");
        agent1.setEmployeeNo("A001");
        agent1.setDepartment("销售一部");
        agent1.setPosition("资深经纪人");
        agent1.setTotalCommission(BigDecimal.ZERO);
        agent1.setJoinTime(LocalDateTime.now().minusYears(3));
        agent1.setStatus(Agent.AgentStatus.ACTIVE);
        agent1.setCreateTime(LocalDateTime.now());
        agent1.setUpdateTime(LocalDateTime.now());
        dataStore.getAgents().put(agent1.getId(), agent1);

        Agent agent2 = new Agent();
        agent2.setId(dataStore.getNextAgentId());
        agent2.setName("李四");
        agent2.setPhone("13800138002");
        agent2.setEmployeeNo("A002");
        agent2.setDepartment("销售一部");
        agent2.setPosition("高级经纪人");
        agent2.setTotalCommission(BigDecimal.ZERO);
        agent2.setJoinTime(LocalDateTime.now().minusYears(2));
        agent2.setStatus(Agent.AgentStatus.ACTIVE);
        agent2.setCreateTime(LocalDateTime.now());
        agent2.setUpdateTime(LocalDateTime.now());
        dataStore.getAgents().put(agent2.getId(), agent2);

        Agent agent3 = new Agent();
        agent3.setId(dataStore.getNextAgentId());
        agent3.setName("王五");
        agent3.setPhone("13800138003");
        agent3.setEmployeeNo("A003");
        agent3.setDepartment("销售二部");
        agent3.setPosition("经纪人");
        agent3.setTotalCommission(BigDecimal.ZERO);
        agent3.setJoinTime(LocalDateTime.now().minusYears(1));
        agent3.setStatus(Agent.AgentStatus.ACTIVE);
        agent3.setCreateTime(LocalDateTime.now());
        agent3.setUpdateTime(LocalDateTime.now());
        dataStore.getAgents().put(agent3.getId(), agent3);
    }

    private void initCustomers() {
        Customer customer1 = new Customer();
        customer1.setId(dataStore.getNextCustomerId());
        customer1.setName("赵先生");
        customer1.setPhone("13900139001");
        customer1.setRequirement("刚需购房，希望有学区，交通便利");
        customer1.setBudget(new BigDecimal("5000000"));
        customer1.setPreferredArea("朝阳区");
        customer1.setMinBedrooms(3);
        customer1.setMaxBedrooms(4);
        customer1.setAssignedAgentId(1L);
        customer1.setAssignedAgentName("张三");
        customer1.setStatus(Customer.CustomerStatus.FOLLOWING);
        customer1.setCreateTime(LocalDateTime.now().minusDays(10));
        customer1.setUpdateTime(LocalDateTime.now().minusDays(3));
        dataStore.getCustomers().put(customer1.getId(), customer1);

        Customer customer2 = new Customer();
        customer2.setId(dataStore.getNextCustomerId());
        customer2.setName("钱女士");
        customer2.setPhone("13900139002");
        customer2.setRequirement("改善型住房，需要大户型，环境好");
        customer2.setBudget(new BigDecimal("8000000"));
        customer2.setPreferredArea("海淀区");
        customer2.setMinBedrooms(4);
        customer2.setMaxBedrooms(5);
        customer2.setAssignedAgentId(2L);
        customer2.setAssignedAgentName("李四");
        customer2.setStatus(Customer.CustomerStatus.NEW);
        customer2.setCreateTime(LocalDateTime.now().minusDays(5));
        customer2.setUpdateTime(LocalDateTime.now().minusDays(2));
        dataStore.getCustomers().put(customer2.getId(), customer2);

        Customer customer3 = new Customer();
        customer3.setId(dataStore.getNextCustomerId());
        customer3.setName("孙先生");
        customer3.setPhone("13900139003");
        customer3.setRequirement("投资购房，需要性价比高的房源");
        customer3.setBudget(new BigDecimal("3000000"));
        customer3.setPreferredArea("丰台区");
        customer3.setMinBedrooms(2);
        customer3.setMaxBedrooms(3);
        customer3.setAssignedAgentId(3L);
        customer3.setAssignedAgentName("王五");
        customer3.setStatus(Customer.CustomerStatus.FOLLOWING);
        customer3.setCreateTime(LocalDateTime.now().minusDays(15));
        customer3.setUpdateTime(LocalDateTime.now().minusDays(1));
        dataStore.getCustomers().put(customer3.getId(), customer3);
    }

    private void initHouseSources() {
        HouseSource house1 = new HouseSource();
        house1.setId(dataStore.getNextHouseSourceId());
        house1.setHouseNo("HS001");
        house1.setAddress("朝阳区建国路88号现代城A座15层");
        house1.setArea("120");
        house1.setBedrooms(3);
        house1.setLivingRooms(2);
        house1.setOwnerName("周先生");
        house1.setOwnerPhone("13700137001");
        house1.setListingPrice(new BigDecimal("5500000"));
        house1.setStatus(HouseSource.HouseStatus.AVAILABLE);
        house1.setExclusiveAgreement(true);
        house1.setListingTime(LocalDateTime.now().minusDays(20));
        house1.setAvailableViewingTimes(Arrays.asList(
                LocalDateTime.now().plusDays(1).withHour(10).withMinute(0),
                LocalDateTime.now().plusDays(1).withHour(14).withMinute(0),
                LocalDateTime.now().plusDays(2).withHour(11).withMinute(0)
        ));
        house1.setCreateTime(LocalDateTime.now().minusDays(20));
        house1.setUpdateTime(LocalDateTime.now().minusDays(5));
        dataStore.getHouseSources().put(house1.getId(), house1);

        HouseSource house2 = new HouseSource();
        house2.setId(dataStore.getNextHouseSourceId());
        house2.setHouseNo("HS002");
        house2.setAddress("海淀区中关村大街1号中关村广场B座22层");
        house2.setArea("150");
        house2.setBedrooms(4);
        house2.setLivingRooms(2);
        house2.setOwnerName("吴女士");
        house2.setOwnerPhone("13700137002");
        house2.setListingPrice(new BigDecimal("8500000"));
        house2.setStatus(HouseSource.HouseStatus.AVAILABLE);
        house2.setExclusiveAgreement(false);
        house2.setListingTime(LocalDateTime.now().minusDays(15));
        house2.setAvailableViewingTimes(Arrays.asList(
                LocalDateTime.now().plusDays(1).withHour(9).withMinute(0),
                LocalDateTime.now().plusDays(1).withHour(15).withMinute(0),
                LocalDateTime.now().plusDays(3).withHour(10).withMinute(0)
        ));
        house2.setCreateTime(LocalDateTime.now().minusDays(15));
        house2.setUpdateTime(LocalDateTime.now().minusDays(3));
        dataStore.getHouseSources().put(house2.getId(), house2);

        HouseSource house3 = new HouseSource();
        house3.setId(dataStore.getNextHouseSourceId());
        house3.setHouseNo("HS003");
        house3.setAddress("丰台区南三环西路16号首地大峡谷C座8层");
        house3.setArea("90");
        house3.setBedrooms(2);
        house3.setLivingRooms(1);
        house3.setOwnerName("郑先生");
        house3.setOwnerPhone("13700137003");
        house3.setListingPrice(new BigDecimal("3200000"));
        house3.setStatus(HouseSource.HouseStatus.AVAILABLE);
        house3.setExclusiveAgreement(true);
        house3.setListingTime(LocalDateTime.now().minusDays(10));
        house3.setAvailableViewingTimes(Arrays.asList(
                LocalDateTime.now().plusDays(1).withHour(11).withMinute(0),
                LocalDateTime.now().plusDays(2).withHour(14).withMinute(0),
                LocalDateTime.now().plusDays(4).withHour(10).withMinute(0)
        ));
        house3.setCreateTime(LocalDateTime.now().minusDays(10));
        house3.setUpdateTime(LocalDateTime.now().minusDays(2));
        dataStore.getHouseSources().put(house3.getId(), house3);
    }
}
