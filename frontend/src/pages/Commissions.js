import React, { useState, useEffect } from 'react';
import { Table, Button, Tag, message, Space, Tabs, Card, Statistic, Row, Col } from 'antd';
import { CheckOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { commissionApi, agentApi } from '../services/api';

const CommissionStatusMap = {
  'PENDING': { text: '待计算', color: 'default' },
  'CALCULATED': { text: '已计算', color: 'blue' },
  'APPROVED': { text: '已审批', color: 'orange' },
  'PAID': { text: '已发放', color: 'green' },
  'CANCELLED': { text: '已取消', color: 'gray' },
};

function Commissions() {
  const [commissions, setCommissions] = useState([]);
  const [commissionSplits, setCommissionSplits] = useState([]);
  const [agents, setAgents] = useState([]);
  const [loading, setLoading] = useState(false);
  const [activeTab, setActiveTab] = useState('commissions');

  const fetchCommissions = async () => {
    setLoading(true);
    try {
      const response = await commissionApi.list();
      if (response.data.code === 200) {
        setCommissions(response.data.data);
      }
    } catch (error) {
      message.error('获取佣金列表失败');
    } finally {
      setLoading(false);
    }
  };

  const fetchSplits = async () => {
    try {
      const response = await commissionApi.listSplits();
      if (response.data.code === 200) {
        setCommissionSplits(response.data.data);
      }
    } catch (error) {
      message.error('获取分佣列表失败');
    }
  };

  const fetchAgents = async () => {
    try {
      const response = await agentApi.list();
      if (response.data.code === 200) {
        setAgents(response.data.data);
      }
    } catch (error) {
      console.error('获取经纪人列表失败');
    }
  };

  useEffect(() => {
    fetchCommissions();
    fetchSplits();
    fetchAgents();
  }, []);

  const handleApprove = async (id) => {
    try {
      const response = await commissionApi.approve(id);
      if (response.data.code === 200) {
        message.success('审批通过');
        fetchCommissions();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handlePay = async (id) => {
    try {
      const response = await commissionApi.pay(id);
      if (response.data.code === 200) {
        message.success('佣金已发放');
        fetchCommissions();
        fetchSplits();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('操作失败');
    }
  };

  const getActionButtons = (record) => {
    const buttons = [];
    switch (record.status) {
      case 'CALCULATED':
        buttons.push(
          <Button type="link" icon={<CheckOutlined />} onClick={() => handleApprove(record.id)}>审批</Button>
        );
        break;
      case 'APPROVED':
        buttons.push(
          <Button type="link" icon={<CheckOutlined />} onClick={() => handlePay(record.id)}>发放</Button>
        );
        break;
      default:
        break;
    }
    return buttons.length > 0 ? <Space>{buttons}</Space> : <span>-</span>;
  };

  const totalCommission = commissions
    .filter(c => c.status === 'PAID')
    .reduce((sum, c) => sum + (c.amount || 0), 0);

  const pendingCommission = commissions
    .filter(c => c.status === 'PENDING' || c.status === 'CALCULATED' || c.status === 'APPROVED')
    .reduce((sum, c) => sum + (c.amount || 0), 0);

  const commissionColumns = [
    {
      title: '佣金编号',
      dataIndex: 'commissionNo',
      key: 'commissionNo',
    },
    {
      title: '合同编号',
      dataIndex: 'contractNo',
      key: 'contractNo',
    },
    {
      title: '成交价格',
      dataIndex: 'transactionPrice',
      key: 'transactionPrice',
      render: (text) => text ? `¥${(text / 10000).toFixed(2)}万` : '¥0',
    },
    {
      title: '佣金金额',
      dataIndex: 'amount',
      key: 'amount',
      render: (text) => text ? `¥${(text / 10000).toFixed(4)}万` : '¥0',
    },
    {
      title: '佣金费率',
      dataIndex: 'commissionRate',
      key: 'commissionRate',
      render: (text) => text ? `${(text * 100).toFixed(1)}%` : '2%',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const info = CommissionStatusMap[status] || { text: status, color: 'default' };
        return <Tag color={info.color}>{info.text}</Tag>;
      },
    },
    {
      title: '计算时间',
      dataIndex: 'calculatedAt',
      key: 'calculatedAt',
      render: (text) => text ? dayjs(text).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => getActionButtons(record),
    },
  ];

  const splitColumns = [
    {
      title: '分佣编号',
      dataIndex: 'splitNo',
      key: 'splitNo',
    },
    {
      title: '佣金编号',
      dataIndex: 'commissionNo',
      key: 'commissionNo',
    },
    {
      title: '经纪人',
      dataIndex: 'agentName',
      key: 'agentName',
    },
    {
      title: '分佣比例',
      dataIndex: 'splitRatio',
      key: 'splitRatio',
      render: (text) => text ? `${(text * 100).toFixed(1)}%` : '-',
    },
    {
      title: '分佣金额',
      dataIndex: 'splitAmount',
      key: 'splitAmount',
      render: (text) => text ? `¥${(text / 10000).toFixed(4)}万` : '¥0',
    },
    {
      title: '角色',
      dataIndex: 'roleType',
      key: 'roleType',
      render: (text) => {
        if (text === 'PRIMARY') return <Tag color="blue">主经纪人</Tag>;
        if (text === 'SECONDARY') return <Tag color="default">辅助经纪人</Tag>;
        return <Tag>{text}</Tag>;
      },
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const info = CommissionStatusMap[status] || { text: status, color: 'default' };
        return <Tag color={info.color}>{info.text}</Tag>;
      },
    },
  ];

  const tabItems = [
    {
      key: 'commissions',
      label: '佣金列表',
      children: (
        <div>
          <Row gutter={16} style={{ marginBottom: 16 }}>
            <Col span={6}>
              <Card>
                <Statistic
                  title="已发放佣金"
                  value={totalCommission / 10000}
                  precision={2}
                  prefix="¥"
                  suffix="万"
                  valueStyle={{ color: '#3f8600' }}
                />
              </Card>
            </Col>
            <Col span={6}>
              <Card>
                <Statistic
                  title="待发放佣金"
                  value={pendingCommission / 10000}
                  precision={2}
                  prefix="¥"
                  suffix="万"
                  valueStyle={{ color: '#cf1322' }}
                />
              </Card>
            </Col>
          </Row>
          <Table
            columns={commissionColumns}
            dataSource={commissions}
            rowKey="id"
            loading={loading}
          />
        </div>
      ),
    },
    {
      key: 'splits',
      label: '分佣明细',
      children: (
        <Table
          columns={splitColumns}
          dataSource={commissionSplits}
          rowKey="id"
          loading={loading}
        />
      ),
    },
  ];

  return (
    <div>
      <Tabs
        activeKey={activeTab}
        onChange={setActiveTab}
        items={tabItems}
      />
    </div>
  );
}

export default Commissions;
