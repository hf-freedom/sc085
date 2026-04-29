import React, { useState, useEffect } from 'react';
import { Table, Button, Tag, Modal, Form, Input, InputNumber, Select, message, Space, Popconfirm } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { intentMoneyApi, houseSourceApi, customerApi, agentApi } from '../services/api';

const { Option } = Select;

const IntentStatusMap = {
  'PENDING_PAYMENT': { text: '待支付', color: 'blue' },
  'PAID': { text: '已支付', color: 'orange' },
  'LOCKED': { text: '已锁定', color: 'cyan' },
  'CONVERTED': { text: '已转为房款', color: 'green' },
  'REFUNDED': { text: '已退款', color: 'gray' },
  'BREACHED': { text: '违约', color: 'red' },
};

function IntentMoney() {
  const [intentMoneyList, setIntentMoneyList] = useState([]);
  const [houses, setHouses] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [agents, setAgents] = useState([]);
  const [loading, setLoading] = useState(false);
  const [payModalVisible, setPayModalVisible] = useState(false);
  const [selectedIntent, setSelectedIntent] = useState(null);
  const [form] = Form.useForm();

  const fetchIntentMoney = async () => {
    setLoading(true);
    try {
      const response = await intentMoneyApi.list();
      if (response.data.code === 200) {
        setIntentMoneyList(response.data.data);
      }
    } catch (error) {
      message.error('获取意向金列表失败');
    } finally {
      setLoading(false);
    }
  };

  const fetchOptions = async () => {
    try {
      const [houseRes, customerRes, agentRes] = await Promise.all([
        houseSourceApi.list(),
        customerApi.list(),
        agentApi.list(),
      ]);
      if (houseRes.data.code === 200) setHouses(houseRes.data.data);
      if (customerRes.data.code === 200) setCustomers(customerRes.data.data);
      if (agentRes.data.code === 200) setAgents(agentRes.data.data);
    } catch (error) {
      console.error('获取选项数据失败');
    }
  };

  useEffect(() => {
    fetchIntentMoney();
    fetchOptions();
  }, []);

  const handlePay = () => {
    form.resetFields();
    setPayModalVisible(true);
  };

  const handlePaySubmit = async (values) => {
    try {
      const data = {
        houseSourceId: values.houseSourceId,
        customerId: values.customerId,
        agentId: values.agentId,
        amount: values.amount * 10000,
        lockDays: values.lockDays || 3,
      };
      const response = await intentMoneyApi.pay(data);
      if (response.data.code === 200) {
        message.success('支付成功，房源已锁定');
        setPayModalVisible(false);
        fetchIntentMoney();
        fetchOptions();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error(error.response?.data?.message || '支付失败');
    }
  };

  const handleUnlock = async (record) => {
    try {
      const response = await intentMoneyApi.unlock(record.id);
      if (response.data.code === 200) {
        message.success('解锁成功');
        fetchIntentMoney();
        fetchOptions();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('解锁失败');
    }
  };

  const handleCustomerBreach = async (record) => {
    setSelectedIntent(record);
    try {
      const response = await intentMoneyApi.handleCustomerBreach(record.id, {
        reason: '客户违约'
      });
      if (response.data.code === 200) {
        message.success('客户违约处理完成，扣除20%意向金');
        fetchIntentMoney();
        fetchOptions();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('处理失败');
    }
  };

  const handleOwnerBreach = async (record) => {
    setSelectedIntent(record);
    try {
      const response = await intentMoneyApi.handleOwnerBreach(record.id, {
        reason: '业主违约',
        penaltyAmount: record.amount * 1.2,
      });
      if (response.data.code === 200) {
        message.success('业主违约处理完成，已退回意向金并赔付');
        fetchIntentMoney();
        fetchOptions();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('处理失败');
    }
  };

  const getActionButtons = (record) => {
    const buttons = [];
    if (record.status === 'LOCKED') {
      buttons.push(
        <Popconfirm title="确定解锁吗？" onConfirm={() => handleUnlock(record)}>
          <Button type="link">解锁</Button>
        </Popconfirm>
      );
      buttons.push(
        <Popconfirm title="客户违约将扣除20%意向金，确定吗？" onConfirm={() => handleCustomerBreach(record)}>
          <Button type="link" danger>客户违约</Button>
        </Popconfirm>
      );
      buttons.push(
        <Popconfirm title="业主违约将退回意向金并赔付，确定吗？" onConfirm={() => handleOwnerBreach(record)}>
          <Button type="link" danger>业主违约</Button>
        </Popconfirm>
      );
    }
    return buttons.length > 0 ? <Space>{buttons}</Space> : <span>-</span>;
  };

  const columns = [
    {
      title: '意向金编号',
      dataIndex: 'intentNo',
      key: 'intentNo',
    },
    {
      title: '房源',
      dataIndex: 'houseAddress',
      key: 'houseAddress',
      width: 150,
      ellipsis: true,
    },
    {
      title: '客户',
      dataIndex: 'customerName',
      key: 'customerName',
    },
    {
      title: '经纪人',
      dataIndex: 'agentName',
      key: 'agentName',
    },
    {
      title: '意向金金额',
      dataIndex: 'amount',
      key: 'amount',
      render: (text) => text ? `¥${(text / 10000).toFixed(2)}万` : '¥0',
    },
    {
      title: '锁定天数',
      dataIndex: 'lockDays',
      key: 'lockDays',
      render: (text) => text ? `${text}天` : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const info = IntentStatusMap[status] || { text: status, color: 'default' };
        return <Tag color={info.color}>{info.text}</Tag>;
      },
    },
    {
      title: '支付时间',
      dataIndex: 'paidTime',
      key: 'paidTime',
      render: (text) => text ? dayjs(text).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => getActionButtons(record),
    },
  ];

  return (
    <div>
      <div style={{ marginBottom: 16 }}>
        <Button type="primary" icon={<PlusOutlined />} onClick={handlePay}>
          支付意向金
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={intentMoneyList}
        rowKey="id"
        loading={loading}
      />

      <Modal
        title="支付意向金"
        open={payModalVisible}
        onCancel={() => setPayModalVisible(false)}
        footer={null}
        width={500}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handlePaySubmit}
        >
          <Form.Item
            name="houseSourceId"
            label="选择房源"
            rules={[{ required: true, message: '请选择房源' }]}
          >
            <Select placeholder="请选择房源">
              {houses.filter(h => h.status === 'AVAILABLE').map(house => (
                <Option key={house.id} value={house.id}>
                  {house.address} (挂牌价: ¥{house.listingPrice / 10000}万)
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="customerId"
            label="选择客户"
            rules={[{ required: true, message: '请选择客户' }]}
          >
            <Select placeholder="请选择客户">
              {customers.map(customer => (
                <Option key={customer.id} value={customer.id}>
                  {customer.name} - (预算: ¥{customer.budget / 10000}万)
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="agentId"
            label="选择经纪人"
            rules={[{ required: true, message: '请选择经纪人' }]}
          >
            <Select placeholder="请选择经纪人">
              {agents.filter(a => a.status === 'ACTIVE').map(agent => (
                <Option key={agent.id} value={agent.id}>{agent.name}</Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="amount"
            label="意向金金额(万元)"
            rules={[{ required: true, message: '请输入意向金金额' }]}
          >
            <InputNumber
              style={{ width: '100%' }}
              placeholder="请输入意向金金额"
              min={0.1}
              step={0.1}
              precision={2}
              addonBefore="¥"
              addonAfter="万元"
            />
          </Form.Item>

          <Form.Item
            name="lockDays"
            label="锁定天数"
            initialValue={3}
          >
            <InputNumber
              style={{ width: '100%' }}
              min={1}
              max={30}
              addonAfter="天"
            />
          </Form.Item>

          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">确认支付</Button>
              <Button onClick={() => setPayModalVisible(false)}>取消</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}

export default IntentMoney;
