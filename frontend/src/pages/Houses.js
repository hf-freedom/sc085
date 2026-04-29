import React, { useState, useEffect } from 'react';
import { Table, Button, Tag, Modal, Form, Input, InputNumber, Select, message, Space, Popconfirm, DatePicker } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { houseSourceApi } from '../services/api';

const { Option } = Select;
const { TextArea } = Input;

const HouseStatusMap = {
  'AVAILABLE': { text: '可售', color: 'green' },
  'LOCKED': { text: '锁定', color: 'orange' },
  'SOLD': { text: '已售', color: 'blue' },
  'OFF_MARKET': { text: '下架', color: 'gray' },
};

function Houses() {
  const [houses, setHouses] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [editingHouse, setEditingHouse] = useState(null);
  const [form] = Form.useForm();

  const fetchHouses = async () => {
    setLoading(true);
    try {
      const response = await houseSourceApi.list();
      if (response.data.code === 200) {
        setHouses(response.data.data);
      }
    } catch (error) {
      message.error('获取房源列表失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchHouses();
  }, []);

  const handleAdd = () => {
    setEditingHouse(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingHouse(record);
    form.setFieldsValue({
      ...record,
    });
    setModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      const response = await houseSourceApi.delete(id);
      if (response.data.code === 200) {
        message.success('删除成功');
        fetchHouses();
      } else {
        message.error(response.data.message);
      }
    } catch (error) {
      message.error('删除失败');
    }
  };

  const handleSubmit = async (values) => {
    try {
      if (editingHouse) {
        const response = await houseSourceApi.update(editingHouse.id, values);
        if (response.data.code === 200) {
          message.success('更新成功');
          setModalVisible(false);
          fetchHouses();
        } else {
          message.error(response.data.message);
        }
      } else {
        const response = await houseSourceApi.create(values);
        if (response.data.code === 200) {
          message.success('创建成功');
          setModalVisible(false);
          fetchHouses();
        } else {
          message.error(response.data.message);
        }
      }
    } catch (error) {
      message.error(editingHouse ? '更新失败' : '创建失败');
    }
  };

  const columns = [
    {
      title: '房源编号',
      dataIndex: 'houseNo',
      key: 'houseNo',
    },
    {
      title: '地址',
      dataIndex: 'address',
      key: 'address',
      width: 300,
    },
    {
      title: '面积',
      dataIndex: 'area',
      key: 'area',
      render: (text) => `${text}㎡`,
    },
    {
      title: '户型',
      key: 'layout',
      render: (_, record) => `${record.bedrooms}室${record.livingRooms}厅`,
    },
    {
      title: '业主',
      dataIndex: 'ownerName',
      key: 'ownerName',
    },
    {
      title: '挂牌价',
      dataIndex: 'listingPrice',
      key: 'listingPrice',
      render: (text) => `¥${(text / 10000).toFixed(0)}万`,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const info = HouseStatusMap[status] || { text: status, color: 'default' };
        return <Tag color={info.color}>{info.text}</Tag>;
      },
    },
    {
      title: '独家协议',
      dataIndex: 'exclusiveAgreement',
      key: 'exclusiveAgreement',
      render: (value) => (
        <Tag color={value ? 'red' : 'default'}>{value ? '是' : '否'}</Tag>
      ),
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
            title="确定删除该房源吗？"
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
          新增房源
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={houses}
        rowKey="id"
        loading={loading}
      />

      <Modal
        title={editingHouse ? '编辑房源' : '新增房源'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        footer={null}
        width={700}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item
            name="address"
            label="地址"
            rules={[{ required: true, message: '请输入地址' }]}
          >
            <TextArea rows={2} placeholder="请输入详细地址" />
          </Form.Item>

          <Form.Item
            name="area"
            label="面积(㎡)"
            rules={[{ required: true, message: '请输入面积' }]}
          >
            <InputNumber style={{ width: '100%' }} min={0} placeholder="请输入面积" />
          </Form.Item>

          <Form.Item
            name="bedrooms"
            label="卧室数"
            rules={[{ required: true, message: '请输入卧室数' }]}
          >
            <InputNumber style={{ width: '100%' }} min={0} placeholder="请输入卧室数" />
          </Form.Item>

          <Form.Item
            name="livingRooms"
            label="客厅数"
            rules={[{ required: true, message: '请输入客厅数' }]}
          >
            <InputNumber style={{ width: '100%' }} min={0} placeholder="请输入客厅数" />
          </Form.Item>

          <Form.Item
            name="ownerName"
            label="业主姓名"
            rules={[{ required: true, message: '请输入业主姓名' }]}
          >
            <Input placeholder="请输入业主姓名" />
          </Form.Item>

          <Form.Item
            name="ownerPhone"
            label="业主电话"
            rules={[{ required: true, message: '请输入业主电话' }]}
          >
            <Input placeholder="请输入业主电话" />
          </Form.Item>

          <Form.Item
            name="listingPrice"
            label="挂牌价(元)"
            rules={[{ required: true, message: '请输入挂牌价' }]}
          >
            <InputNumber style={{ width: '100%' }} min={0} placeholder="请输入挂牌价" />
          </Form.Item>

          <Form.Item
            name="status"
            label="状态"
            initialValue="AVAILABLE"
          >
            <Select>
              <Option value="AVAILABLE">可售</Option>
              <Option value="OFF_MARKET">下架</Option>
            </Select>
          </Form.Item>

          <Form.Item
            name="exclusiveAgreement"
            label="是否独家协议"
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

export default Houses;
