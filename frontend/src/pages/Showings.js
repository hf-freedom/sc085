import React, { useState, useEffect } from 'react';
import { Table, Button, Tag, Modal, Form, Input, InputNumber, Select, message, Space, Popconfirm, DatePicker, Rate } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { showingApi, houseSourceApi, customerApi, agentApi } from '../services/api';

const { Option } = Select;
const { TextArea } = Input;

const ShowingStatusMap = {
  'APPOINTED': { text: '已预约', color: 'blue' },
  'CONFIRMED': { text: '已确认', color: 'orange' },
  'IN_PROGRESS': { text: '进行中', color: 'cyan' },
  'COMPLETED': { text: '已完成', color: 'green' },
  'CANCELLED': { text: '已取消', color: 'gray' },
  'NO_SHOW': { text: '未到访', color: 'red' },
};

function Showings() {
  const [showings, setShowings] = useState([]);
  const [houses, setHouses] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [agents, setAgents] = useState([]);
  const [loading, setLoading] = useState(false);
  const [scheduleModalVisible, setScheduleModalVisible] = useState(false);
  const [completeModalVisible, setCompleteModalVisible] = useState(false);
  const [selectedShowing, setSelectedShowing] = useState(null);
  const [scheduleForm] = Form.useForm();
  const [completeForm] = Form.useForm();

  const fetchShowings = async () => {
    setLoading(true);
    try {
      const response = await showingApi.list();
      if (response.data.code === 200) {
        setShowings(response.data.data);
      }
    } catch (error) {
      message.error('获取带看列表失败');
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
    fetchShowings();
    fetchOptions();
  }, []);

  const handleSchedule = () => {
    scheduleForm.resetFields();
    setScheduleModalVisible(true);
  };

  const handleScheduleSubmit = async (values) => {
    try {
      const data = {
        houseSourceId: values.houseSourceId,
        customerId: values.customerId,
        agentId: values.agentId,
        appointmentTime: values.appointmentTime.toISOString(),
        remarks: values.remarks,
      };
      const response = await showingApi.schedule(data);
      if (response.data.code === 200) {
        message.success('预约成功');
        setScheduleModalVisible(false);
        fetchShowings();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error(error.response?.data?.message || '预约失败');
    }
  };

  const handleConfirm = async (id) => {
    try {
      const response = await showingApi.confirm(id);
      if (response.data.code === 200) {
        message.success('确认成功');
        fetchShowings();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('确认失败');
    }
  };

  const handleStart = async (id) => {
    try {
      const response = await showingApi.start(id);
      if (response.data.code === 200) {
        message.success('开始带看');
        fetchShowings();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleCompleteClick = (record) => {
    setSelectedShowing(record);
    completeForm.resetFields();
    setCompleteModalVisible(true);
  };

  const handleCompleteSubmit = async (values) => {
    try {
      const data = {
        feedback: values.feedback,
        rating: values.rating,
        converted: values.converted,
      };
      const response = await showingApi.complete(selectedShowing.id, data);
      if (response.data.code === 200) {
        message.success('带看完成');
        setCompleteModalVisible(false);
        fetchShowings();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleCancel = async (id) => {
    try {
      const response = await showingApi.cancel(id, { reason: '用户取消' });
      if (response.data.code === 200) {
        message.success('取消成功');
        fetchShowings();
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
      case 'APPOINTED':
        buttons.push(
          <Button type="link" onClick={() => handleConfirm(record.id)}>确认</Button>
        );
        buttons.push(
          <Popconfirm title="确定取消吗？" onConfirm={() => handleCancel(record.id)}>
            <Button type="link" danger>取消</Button>
          </Popconfirm>
        );
        break;
      case 'CONFIRMED':
        buttons.push(
          <Button type="link" onClick={() => handleStart(record.id)}>开始带看</Button>
        );
        buttons.push(
          <Popconfirm title="确定取消吗？" onConfirm={() => handleCancel(record.id)}>
            <Button type="link" danger>取消</Button>
          </Popconfirm>
        );
        break;
      case 'IN_PROGRESS':
        buttons.push(
          <Button type="link" onClick={() => handleCompleteClick(record)}>完成带看</Button>
        );
        break;
      default:
        buttons.push(<span>-</span>);
    }
    return buttons;
  };

  const columns = [
    {
      title: '带看编号',
      dataIndex: 'showingNo',
      key: 'showingNo',
    },
    {
      title: '房源',
      dataIndex: 'houseAddress',
      key: 'houseAddress',
      width: 200,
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
      title: '预约时间',
      dataIndex: 'appointmentTime',
      key: 'appointmentTime',
      render: (text) => text ? dayjs(text).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const info = ShowingStatusMap[status] || { text: status, color: 'default' };
        return <Tag color={info.color}>{info.text}</Tag>;
      },
    },
    {
      title: '是否转化',
      dataIndex: 'converted',
      key: 'converted',
      render: (value) => (
        <Tag color={value ? 'green' : 'default'}>{value ? '是' : '否'}</Tag>
      ),
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => <Space>{getActionButtons(record)}</Space>,
    },
  ];

  return (
    <div>
      <div style={{ marginBottom: 16 }}>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleSchedule}>
          预约带看
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={showings}
        rowKey="id"
        loading={loading}
      />

      <Modal
        title="预约带看"
        open={scheduleModalVisible}
        onCancel={() => setScheduleModalVisible(false)}
        footer={null}
        width={500}
      >
        <Form
          form={scheduleForm}
          layout="vertical"
          onFinish={handleScheduleSubmit}
        >
          <Form.Item
            name="houseSourceId"
            label="选择房源"
            rules={[{ required: true, message: '请选择房源' }]}
          >
            <Select placeholder="请选择房源">
              {houses.filter(h => h.status === 'AVAILABLE').map(house => (
                <Option key={house.id} value={house.id}>{house.address}</Option>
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
                <Option key={customer.id} value={customer.id}>{customer.name} - {customer.phone}</Option>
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
                <Option key={agent.id} value={agent.id}>{agent.name} - {agent.department}</Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="appointmentTime"
            label="预约时间"
            rules={[{ required: true, message: '请选择预约时间' }]}
          >
            <DatePicker
              showTime
              style={{ width: '100%' }}
              format="YYYY-MM-DD HH:mm"
              disabledDate={(current) => current && current < dayjs().startOf('day')}
            />
          </Form.Item>

          <Form.Item
            name="remarks"
            label="备注"
          >
            <TextArea rows={2} placeholder="请输入备注" />
          </Form.Item>

          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">预约</Button>
              <Button onClick={() => setScheduleModalVisible(false)}>取消</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="完成带看"
        open={completeModalVisible}
        onCancel={() => setCompleteModalVisible(false)}
        footer={null}
        width={400}
      >
        <Form
          form={completeForm}
          layout="vertical"
          onFinish={handleCompleteSubmit}
        >
          <Form.Item
            name="feedback"
            label="客户反馈"
          >
            <TextArea rows={3} placeholder="请输入客户反馈" />
          </Form.Item>

          <Form.Item
            name="rating"
            label="满意度评分"
          >
            <Rate />
          </Form.Item>

          <Form.Item
            name="converted"
            label="是否有意向"
            valuePropName="checked"
            initialValue={false}
          >
            <Select>
              <Option value={true}>是</Option>
              <Option value={false}>否</Option>
            </Select>
          </Form.Item>

          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">确认完成</Button>
              <Button onClick={() => setCompleteModalVisible(false)}>取消</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}

export default Showings;
