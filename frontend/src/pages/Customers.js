import React, { useState, useEffect } from 'react';
import { Table, Button, Tag, Modal, Form, Input, InputNumber, Select, message, Space, Popconfirm } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import { customerApi, agentApi } from '../services/api';

const { Option } = Select;
const { TextArea } = Input;

const CustomerStatusMap = {
  'NEW': { text: '新客户', color: 'blue' },
  'FOLLOWING': { text: '跟进中', color: 'orange' },
  'INTENT': { text: '有意向', color: 'yellow' },
  'SIGNED': { text: '已签约', color: 'green' },
  'INACTIVE': { text: '已流失', color: 'gray' },
};

function Customers() {
  const [customers, setCustomers] = useState([]);
  const [agents, setAgents] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [editingCustomer, setEditingCustomer] = useState(null);
  const [form] = Form.useForm();

  const fetchCustomers = async () => {
    setLoading(true);
    try {
      const response = await customerApi.list();
      if (response.data.code === 200) {
        setCustomers(response.data.data);
      }
    } catch (error) {
      message.error('获取客户列表失败');
    } finally {
      setLoading(false);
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
    fetchCustomers();
    fetchAgents();
  }, []);

  const handleAdd = () => {
    setEditingCustomer(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingCustomer(record);
    form.setFieldsValue({
      ...record,
    });
    setModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      const response = await customerApi.delete(id);
      if (response.data.code === 200) {
        message.success('删除成功');
        fetchCustomers();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleSubmit = async (values) => {
    try {
      if (editingCustomer) {
        const response = await customerApi.update(editingCustomer.id, values);
        if (response.data.code === 200) {
          message.success('更新成功');
          setModalVisible(false);
          fetchCustomers();
        } else {
          message.error(response.data.message);
        }
      } else {
        const response = await customerApi.create(values);
        if (response.data.code === 200) {
          message.success('创建成功');
          setModalVisible(false);
          fetchCustomers();
        } else {
          message.error(response.data.message);
        }
      }
    } catch (error) {
      message.error(editingCustomer ? '更新失败' : '创建失败');
    }
  };

  const columns = [
    {
      title: '姓名',
      dataIndex: 'name',
      key: 'name',
    },
    {
      title: '电话',
      dataIndex: 'phone',
      key: 'phone',
    },
    {
      title: '购房需求',
      dataIndex: 'requirement',
      key: 'requirement',
      width: 200,
      ellipsis: true,
    },
    {
      title: '预算',
      dataIndex: 'budget',
      key: 'budget',
      render: (text) => text ? `¥${(text / 10000).toFixed(0)}万` : '-',
    },
    {
      title: '意向区域',
      dataIndex: 'preferredArea',
      key: 'preferredArea',
    },
    {
      title: '户型需求',
      key: 'bedroomRequirement',
      render: (_, record) => {
        if (record.minBedrooms && record.maxBedrooms) {
          return `${record.minBedrooms}-${record.maxBedrooms}室`;
        }
        return '-';
      },
    },
    {
      title: '跟进经纪人',
      dataIndex: 'assignedAgentName',
      key: 'assignedAgentName',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const info = CustomerStatusMap[status] || { text: status, color: 'default' };
        return <Tag color={info.color}>{info.text}</Tag>;
      },
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button
            type="link"
            icon={<EditOutlined />}
            onClick={() => handleEdit(record)}
          >
            编辑
          </Button>
          <Popconfirm
            title="确定删除该客户吗？"
            onConfirm={() => handleDelete(record.id)}
          >
            <Button type="link" danger icon={<DeleteOutlined />}>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <div style={{ marginBottom: 16 }}>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          新增客户
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={customers}
        rowKey="id"
        loading={loading}
      />

      <Modal
        title={editingCustomer ? '编辑客户' : '新增客户'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        footer={null}
        width={600}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item
            name="name"
            label="姓名"
            rules={[{ required: true, message: '请输入姓名' }]}
          >
            <Input placeholder="请输入姓名" />
          </Form.Item>

          <Form.Item
            name="phone"
            label="电话"
            rules={[{ required: true, message: '请输入电话' }]}
          >
            <Input placeholder="请输入电话" />
          </Form.Item>

          <Form.Item
            name="requirement"
            label="购房需求"
          >
            <TextArea rows={2} placeholder="请输入购房需求描述" />
          </Form.Item>

          <Form.Item
            name="budget"
            label="预算(元)"
          >
            <InputNumber style={{ width: '100%' }} min={0} placeholder="请输入预算" />
          </Form.Item>

          <Form.Item
            name="preferredArea"
            label="意向区域"
          >
            <Input placeholder="请输入意向区域" />
          </Form.Item>

          <Form.Item
            name="minBedrooms"
            label="最少卧室数"
          >
            <InputNumber style={{ width: '100%' }} min={0} placeholder="请输入最少卧室数" />
          </Form.Item>

          <Form.Item
            name="maxBedrooms"
            label="最多卧室数"
          >
            <InputNumber style={{ width: '100%' }} min={0} placeholder="请输入最多卧室数" />
          </Form.Item>

          <Form.Item
            name="assignedAgentId"
            label="跟进经纪人"
          >
            <Select placeholder="请选择经纪人">
              {agents.map(agent => (
                <Option key={agent.id} value={agent.id}>{agent.name}</Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="status"
            label="状态"
            initialValue="NEW"
          >
            <Select>
              <Option value="NEW">新客户</Option>
              <Option value="FOLLOWING">跟进中</Option>
              <Option value="INTENT">有意向</Option>
              <Option value="INACTIVE">已流失</Option>
            </Select>
          </Form.Item>

          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                提交
              </Button>
              <Button onClick={() => setModalVisible(false)}>取消</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
}

export default Customers;
