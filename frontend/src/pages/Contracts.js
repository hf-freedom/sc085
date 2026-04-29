import React, { useState, useEffect } from 'react';
import { Table, Button, Tag, Modal, Form, Input, InputNumber, Select, message, Space, Popconfirm, Descriptions, Card } from 'antd';
import { PlusOutlined, EyeOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { contractApi, houseSourceApi, customerApi, agentApi, intentMoneyApi } from '../services/api';

const { Option } = Select;
const { TextArea } = Input;

const ContractStatusMap = {
  'DRAFT': { text: '草稿', color: 'default' },
  'SIGNED': { text: '已签订', color: 'blue' },
  'EFFECTIVE': { text: '已生效', color: 'orange' },
  'COMPLETED': { text: '已完成', color: 'green' },
  'BREACHED': { text: '违约', color: 'red' },
  'TERMINATED': { text: '已终止', color: 'gray' },
};

function Contracts() {
  const [contracts, setContracts] = useState([]);
  const [houses, setHouses] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [agents, setAgents] = useState([]);
  const [intentMoneyList, setIntentMoneyList] = useState([]);
  const [loading, setLoading] = useState(false);
  const [createModalVisible, setCreateModalVisible] = useState(false);
  const [detailModalVisible, setDetailModalVisible] = useState(false);
  const [selectedContract, setSelectedContract] = useState(null);
  const [createForm] = Form.useForm();

  const fetchContracts = async () => {
    setLoading(true);
    try {
      const response = await contractApi.list();
      if (response.data.code === 200) {
        setContracts(response.data.data);
      }
    } catch (error) {
      message.error('获取合同列表失败');
    } finally {
      setLoading(false);
    }
  };

  const fetchOptions = async () => {
    try {
      const [houseRes, customerRes, agentRes, intentRes] = await Promise.all([
        houseSourceApi.list(),
        customerApi.list(),
        agentApi.list(),
        intentMoneyApi.list(),
      ]);
      if (houseRes.data.code === 200) setHouses(houseRes.data.data);
      if (customerRes.data.code === 200) setCustomers(customerRes.data.data);
      if (agentRes.data.code === 200) setAgents(agentRes.data.data);
      if (intentRes.data.code === 200) setIntentMoneyList(intentRes.data.data);
    } catch (error) {
      console.error('获取选项数据失败');
    }
  };

  useEffect(() => {
    fetchContracts();
    fetchOptions();
  }, []);

  const handleCreate = () => {
    createForm.resetFields();
    setCreateModalVisible(true);
  };

  const handleCreateSubmit = async (values) => {
    try {
      const agentIds = values.agentIds || [];
      const data = {
        houseSourceId: values.houseSourceId,
        buyerId: values.customerId,
        agentIds: agentIds,
        transactionPrice: values.transactionPrice * 10000,
        downPayment: values.downPayment * 10000,
        loanAmount: values.loanAmount * 10000,
        commissionRate: values.commissionRate || 0.02,
        signingDate: dayjs().format('YYYY-MM-DD'),
        closingDate: values.closingDate ? dayjs(values.closingDate).format('YYYY-MM-DD') : null,
        specialTerms: values.specialTerms,
      };
      const response = await contractApi.create(data);
      if (response.data.code === 200) {
        message.success('合同创建成功，佣金已自动计算');
        setCreateModalVisible(false);
        fetchContracts();
        fetchOptions();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error(error.response?.data?.message || '创建失败');
    }
  };

  const handleViewDetail = (record) => {
    setSelectedContract(record);
    setDetailModalVisible(true);
  };

  const handleSign = async (id) => {
    try {
      const response = await contractApi.sign(id);
      if (response.data.code === 200) {
        message.success('合同已签订');
        fetchContracts();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleActivate = async (id) => {
    try {
      const response = await contractApi.activate(id);
      if (response.data.code === 200) {
        message.success('合同已生效，意向金已转为房款');
        fetchContracts();
        fetchOptions();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleComplete = async (id) => {
    try {
      const response = await contractApi.complete(id);
      if (response.data.code === 200) {
        message.success('合同已完成');
        fetchContracts();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleCustomerBreach = async (record) => {
    try {
      const response = await contractApi.handleCustomerBreach(record.id, {
        breachReason: '客户违约'
      });
      if (response.data.code === 200) {
        message.success('客户违约处理完成');
        fetchContracts();
        fetchOptions();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('处理失败');
    }
  };

  const handleOwnerBreach = async (record) => {
    try {
      const response = await contractApi.handleOwnerBreach(record.id, {
        breachReason: '业主违约'
      });
      if (response.data.code === 200) {
        message.success('业主违约处理完成');
        fetchContracts();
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
    buttons.push(
      <Button type="link" icon={<EyeOutlined />} onClick={() => handleViewDetail(record)}>详情</Button>
    );
    switch (record.status) {
      case 'DRAFT':
        buttons.push(
          <Button type="link" onClick={() => handleSign(record.id)}>签订合同</Button>
        );
        break;
      case 'SIGNED':
        buttons.push(
          <Button type="link" onClick={() => handleActivate(record.id)}>生效合同</Button>
        );
        break;
      case 'EFFECTIVE':
        buttons.push(
          <Button type="link" onClick={() => handleComplete(record.id)}>完成合同</Button>
        );
        buttons.push(
          <Popconfirm title="确定客户违约吗？" onConfirm={() => handleCustomerBreach(record)}>
            <Button type="link" danger>客户违约</Button>
          </Popconfirm>
        );
        buttons.push(
          <Popconfirm title="确定业主违约吗？" onConfirm={() => handleOwnerBreach(record)}>
            <Button type="link" danger>业主违约</Button>
          </Popconfirm>
        );
        break;
      default:
        break;
    }
    return <Space>{buttons}</Space>;
  };

  const columns = [
    {
      title: '合同编号',
      dataIndex: 'contractNo',
      key: 'contractNo',
    },
    {
      title: '房源',
      dataIndex: 'houseAddress',
      key: 'houseAddress',
      width: 150,
      ellipsis: true,
    },
    {
      title: '买方',
      dataIndex: 'buyerName',
      key: 'buyerName',
    },
    {
      title: '成交价',
      dataIndex: 'transactionPrice',
      key: 'transactionPrice',
      render: (text) => text ? `¥${(text / 10000).toFixed(2)}万` : '¥0',
    },
    {
      title: '佣金总额',
      dataIndex: 'commissionAmount',
      key: 'commissionAmount',
      render: (text) => text ? `¥${(text / 10000).toFixed(2)}万` : '¥0',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const info = ContractStatusMap[status] || { text: status, color: 'default' };
        return <Tag color={info.color}>{info.text}</Tag>;
      },
    },
    {
      title: '签订日期',
      dataIndex: 'signingDate',
      key: 'signingDate',
      render: (text) => text ? dayjs(text).format('YYYY-MM-DD') : '-',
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
        <Button type="primary" icon={<PlusOutlined />} onClick={handleCreate}>
          创建合同
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={contracts}
        rowKey="id"
        loading={loading}
      />

      <Modal
        title="创建合同"
        open={createModalVisible}
        onCancel={() => setCreateModalVisible(false)}
        footer={null}
        width={600}
      >
        <Form
          form={createForm}
          layout="vertical"
          onFinish={handleCreateSubmit}
        >
          <Form.Item
            name="houseSourceId"
            label="选择房源"
            rules={[{ required: true, message: '请选择房源' }]}
          >
            <Select placeholder="请选择房源">
              {houses.filter(h => h.status === 'AVAILABLE' || h.status === 'LOCKED').map(house => (
                <Option key={house.id} value={house.id}>
                  {house.address} (挂牌价: ¥{house.listingPrice / 10000}万)
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="customerId"
            label="选择买方(客户)"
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
            name="agentIds"
            label="选择经纪人(可多选，第一个为主经纪人)"
            rules={[{ required: true, message: '请选择经纪人' }]}
          >
            <Select placeholder="请选择经纪人" mode="multiple">
              {agents.filter(a => a.status === 'ACTIVE').map(agent => (
                <Option key={agent.id} value={agent.id}>{agent.name}</Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="transactionPrice"
            label="成交价(万元)"
            rules={[{ required: true, message: '请输入成交价' }]}
          >
            <InputNumber
              style={{ width: '100%' }}
              placeholder="请输入成交价"
              min={1}
              step={1}
              precision={2}
              addonBefore="¥"
              addonAfter="万元"
            />
          </Form.Item>

          <Form.Item
            name="downPayment"
            label="首付金额(万元)"
          >
            <InputNumber
              style={{ width: '100%' }}
              placeholder="请输入首付金额"
              min={0}
              step={1}
              precision={2}
              addonBefore="¥"
              addonAfter="万元"
            />
          </Form.Item>

          <Form.Item
            name="loanAmount"
            label="贷款金额(万元)"
          >
            <InputNumber
              style={{ width: '100%' }}
              placeholder="请输入贷款金额"
              min={0}
              step={1}
              precision={2}
              addonBefore="¥"
              addonAfter="万元"
            />
          </Form.Item>

          <Form.Item
            name="commissionRate"
            label="佣金费率"
            initialValue={0.02}
          >
            <Select>
              <Option value={0.01}>1%</Option>
              <Option value={0.015}>1.5%</Option>
              <Option value={0.02}>2%</Option>
              <Option value={0.025}>2.5%</Option>
              <Option value={0.03}>3%</Option>
            </Select>
          </Form.Item>

          <Form.Item
            name="closingDate"
            label="约定交房日期"
          >
            <Input
              placeholder="请输入日期，如: 2024-12-31"
              type="date"
              style={{ width: '100%' }}
            />
          </Form.Item>

          <Form.Item
            name="specialTerms"
            label="特殊条款"
          >
            <TextArea rows={2} placeholder="请输入特殊条款" />
          </Form.Item>

          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">创建合同</Button>
              <Button onClick={() => setCreateModalVisible(false)}>取消</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="合同详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={null}
        width={700}
      >
        {selectedContract && (
          <Card>
            <Descriptions bordered column={1} size="small">
              <Descriptions.Item label="合同编号">{selectedContract.contractNo}</Descriptions.Item>
              <Descriptions.Item label="房源地址">{selectedContract.houseAddress}</Descriptions.Item>
              <Descriptions.Item label="买方">{selectedContract.buyerName}</Descriptions.Item>
              <Descriptions.Item label="卖方">{selectedContract.sellerName || selectedContract.houseAddress + '业主'}</Descriptions.Item>
              <Descriptions.Item label="成交价">{selectedContract.transactionPrice ? `¥${(selectedContract.transactionPrice / 10000).toFixed(2)}万` : '¥0'}</Descriptions.Item>
              <Descriptions.Item label="首付">{selectedContract.downPayment ? `¥${(selectedContract.downPayment / 10000).toFixed(2)}万` : '¥0'}</Descriptions.Item>
              <Descriptions.Item label="贷款">{selectedContract.loanAmount ? `¥${(selectedContract.loanAmount / 10000).toFixed(2)}万` : '¥0'}</Descriptions.Item>
              <Descriptions.Item label="佣金总额">{selectedContract.commissionAmount ? `¥${(selectedContract.commissionAmount / 10000).toFixed(4)}万` : '¥0'}</Descriptions.Item>
              <Descriptions.Item label="佣金费率">{(selectedContract.commissionRate * 100).toFixed(1)}%</Descriptions.Item>
              <Descriptions.Item label="状态">
                <Tag color={ContractStatusMap[selectedContract.status]?.color || 'default'}>
                  {ContractStatusMap[selectedContract.status]?.text || selectedContract.status}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="签订日期">{selectedContract.signingDate ? dayjs(selectedContract.signingDate).format('YYYY-MM-DD') : '-'}</Descriptions.Item>
              <Descriptions.Item label="交房日期">{selectedContract.closingDate ? dayjs(selectedContract.closingDate).format('YYYY-MM-DD') : '-'}</Descriptions.Item>
              {selectedContract.specialTerms && (
                <Descriptions.Item label="特殊条款">{selectedContract.specialTerms}</Descriptions.Item>
              )}
            </Descriptions>
          </Card>
        )}
      </Modal>
    </div>
  );
}

export default Contracts;
