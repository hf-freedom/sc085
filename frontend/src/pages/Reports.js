import React, { useState, useEffect } from 'react';
import { Card, Statistic, Row, Col, Button, DatePicker, message, Table, Tag, Select, Space } from 'antd';
import { ReloadOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { reportApi } from '../services/api';

const { Option } = Select;

function Reports() {
  const [selectedMonth, setSelectedMonth] = useState(dayjs().format('YYYY-MM'));
  const [monthlyReport, setMonthlyReport] = useState(null);
  const [loading, setLoading] = useState(false);

  const fetchReport = async (month) => {
    setLoading(true);
    try {
      const [yearStr, monthStr] = month.split('-');
      const response = await reportApi.getMonthlyReport(parseInt(yearStr), parseInt(monthStr));
      if (response.data.code === 200) {
        setMonthlyReport(response.data.data);
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('获取报表失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchReport(selectedMonth);
  }, []);

  const handleMonthChange = (date, dateString) => {
    if (dateString) {
      setSelectedMonth(dateString);
      fetchReport(dateString);
    }
  };

  const handleRefresh = () => {
    fetchReport(selectedMonth);
  };

  const monthlyDealColumns = [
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
      title: '佣金',
      dataIndex: 'commissionAmount',
      key: 'commissionAmount',
      render: (text) => text ? `¥${(text / 10000).toFixed(4)}万` : '¥0',
    },
    {
      title: '成交时间',
      dataIndex: 'signedDate',
      key: 'signedDate',
      render: (text) => text ? dayjs(text).format('YYYY-MM-DD') : '-',
    },
  ];

  const commissionColumns = [
    {
      title: '经纪人',
      dataIndex: 'agentName',
      key: 'agentName',
    },
    {
      title: '工号',
      dataIndex: 'employeeNo',
      key: 'employeeNo',
    },
    {
      title: '部门',
      dataIndex: 'department',
      key: 'department',
    },
    {
      title: '本月佣金',
      dataIndex: 'monthlyCommission',
      key: 'monthlyCommission',
      render: (text) => text ? `¥${(text / 10000).toFixed(4)}万` : '¥0',
    },
    {
      title: '累计佣金',
      dataIndex: 'totalCommission',
      key: 'totalCommission',
      render: (text) => text ? `¥${(text / 10000).toFixed(2)}万` : '¥0',
    },
  ];

  const showingColumns = [
    {
      title: '日期',
      dataIndex: 'date',
      key: 'date',
      render: (text) => text ? dayjs(text).format('YYYY-MM-DD') : '-',
    },
    {
      title: '总带看数',
      dataIndex: 'totalShowings',
      key: 'totalShowings',
    },
    {
      title: '完成带看数',
      dataIndex: 'completedShowings',
      key: 'completedShowings',
    },
    {
      title: '转化数',
      dataIndex: 'convertedCount',
      key: 'convertedCount',
    },
    {
      title: '带看转化率',
      dataIndex: 'conversionRate',
      key: 'conversionRate',
      render: (text) => text ? `${(text * 100).toFixed(1)}%` : '0%',
    },
  ];

  return (
    <div>
      <div style={{ marginBottom: 16, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <span style={{ marginRight: 8 }}>选择月份：</span>
          <DatePicker.MonthPicker
            value={dayjs(selectedMonth)}
            onChange={handleMonthChange}
            placeholder="选择月份"
            style={{ width: 150 }}
          />
        </div>
        <Button
          icon={<ReloadOutlined />}
          onClick={handleRefresh}
          loading={loading}
        >
          刷新报表
        </Button>
      </div>

      {monthlyReport && (
        <div>
          <Row gutter={16} style={{ marginBottom: 16 }}>
            <Col span={6}>
              <Card>
                <Statistic
                  title="本月成交套数"
                  value={monthlyReport.totalDeals || 0}
                  suffix="套"
                  valueStyle={{ color: '#3f8600' }}
                />
              </Card>
            </Col>
            <Col span={6}>
              <Card>
                <Statistic
                  title="本月成交总额"
                  value={(monthlyReport.totalTransactionAmount || 0) / 10000}
                  precision={2}
                  prefix="¥"
                  suffix="万"
                  valueStyle={{ color: '#1890ff' }}
                />
              </Card>
            </Col>
            <Col span={6}>
              <Card>
                <Statistic
                  title="本月佣金总额"
                  value={(monthlyReport.totalCommission || 0) / 10000}
                  precision={4}
                  prefix="¥"
                  suffix="万"
                  valueStyle={{ color: '#722ed1' }}
                />
              </Card>
            </Col>
            <Col span={6}>
              <Card>
                <Statistic
                  title="本月带看转化率"
                  value={(monthlyReport.showingConversionRate || 0) * 100}
                  precision={1}
                  suffix="%"
                  valueStyle={{ color: '#fa8c16' }}
                />
              </Card>
            </Col>
          </Row>

          <Row gutter={16} style={{ marginBottom: 16 }}>
            <Col span={8}>
              <Card>
                <Statistic
                  title="本月带看数"
                  value={monthlyReport.totalShowings || 0}
                  suffix="次"
                />
              </Card>
            </Col>
            <Col span={8}>
              <Card>
                <Statistic
                  title="完成带看数"
                  value={monthlyReport.completedShowings || 0}
                  suffix="次"
                />
              </Card>
            </Col>
            <Col span={8}>
              <Card>
                <Statistic
                  title="意向金单数"
                  value={monthlyReport.intentMoneyCount || 0}
                  suffix="单"
                />
              </Card>
            </Col>
          </Row>

          <Card title="本月成交明细" style={{ marginBottom: 16 }}>
            <Table
              columns={monthlyDealColumns}
              dataSource={monthlyReport.monthlyDeals || []}
              rowKey="id"
              pagination={false}
              size="small"
            />
          </Card>

          <Card title="本月经纪人佣金统计" style={{ marginBottom: 16 }}>
            <Table
              columns={commissionColumns}
              dataSource={monthlyReport.agentCommissionStats || []}
              rowKey="id"
              pagination={false}
              size="small"
            />
          </Card>

          <Card title="本月带看明细">
            <Table
              columns={showingColumns}
              dataSource={monthlyReport.dailyShowingStats || []}
              rowKey="date"
              pagination={false}
              size="small"
            />
          </Card>
        </div>
      )}
    </div>
  );
}

export default Reports;
