import { Card, Table, Button, Modal, Form, Input, Select, message } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons';
import { useState, useEffect } from 'react';
import api from '../services/api';

const { Option } = Select;

const Customer = () => {
  const [customerList, setCustomerList] = useState([]);
  const [visible, setVisible] = useState(false);
  const [form] = Form.useForm();

  useEffect(() => {
    fetchCustomerList();
  }, []);

  const fetchCustomerList = async () => {
    try {
      // 实际项目中调用API获取数据
      const response = await api.get('/api/customer/list');
      setCustomerList(response?.data || []);
    } catch (error) {
      message.error('获取客户列表失败');
      console.error('获取客户列表失败', error);
    }
  };

  const columns = [
    {
      title: '客户编码',
      dataIndex: 'code',
      key: 'code',
    },
    {
      title: '客户名称',
      dataIndex: 'name',
      key: 'name',
    },
    {
      title: '客户等级',
      dataIndex: 'customerLevel',
      key: 'customerLevel',
      render: (level) => {
        const levelMap = {
          'VIP': 'VIP客户',
          'NORMAL': '普通客户'
        };
        return levelMap[level] || level;
      }
    },
    {
      title: '状态',
      dataIndex: 'customerStatus',
      key: 'customerStatus',
      render: (status) => {
        const statusMap = {
          'ACTIVE': '启用',
          'INACTIVE': '禁用'
        };
        return statusMap[status] || status;
      }
    },
    {
      title: '联系电话',
      dataIndex: 'phone',
      key: 'phone',
    },
    {
      title: '电子邮箱',
      dataIndex: 'email',
      key: 'email',
    },
    {
      title: '城市',
      dataIndex: 'city',
      key: 'city',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <span>
          <Button type="link" icon={<EditOutlined />} size="small" onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" danger icon={<DeleteOutlined />} size="small" onClick={() => handleDelete(record.id)}>
            删除
          </Button>
        </span>
      ),
    },
  ];

  const handleAdd = () => {
    form.resetFields();
    setVisible(true);
  };

  const handleEdit = (record) => {
    form.setFieldsValue(record);
    setVisible(true);
  };

  const handleDelete = (id) => {
    Modal.confirm({
      title: '确认删除',
      content: '您确定要删除这个客户吗？',
      onOk: async () => {
        try {
          // 实际项目中调用API删除
          await api.delete(`/api/customer/${id}`);
          message.success('删除成功');
          fetchCustomerList();
        } catch (error) {
          message.error('删除失败');
          console.error('删除客户失败', error);
        }
      }
    });
  };

  const handleSubmit = async (values) => {
    try {
      // 构造提交数据，处理字段映射
      const submitData = {
        ...values,
        isEnabled: values.customerStatus === 'ACTIVE'
      };

      if (values.id) {
        // 更新
        await api.put('/api/customer', submitData);
        message.success('更新成功');
      } else {
        // 创建
        await api.post('/api/customer', submitData);
        message.success('创建成功');
      }
      setVisible(false);
      fetchCustomerList();
    } catch (error) {
      message.error(values.id ? '更新失败' : '创建失败');
      console.error('保存客户失败', error);
    }
  };

  return (
    <div>
      <h1>客户管理</h1>

      <Button
        type="primary"
        icon={<PlusOutlined />}
        onClick={handleAdd}
        style={{ marginBottom: 16 }}
      >
        新建客户
      </Button>

      <Card style={{ marginBottom: 16 }}>
        <div style={{ display: 'flex', gap: 16, alignItems: 'center' }}>
          <Input placeholder="客户编码" prefix={<SearchOutlined />} style={{ width: 200 }} />
          <Input placeholder="客户名称" style={{ width: 200 }} />
          <Select placeholder="客户等级" style={{ width: 150 }}>
            <Option value="VIP">VIP客户</Option>
            <Option value="NORMAL">普通客户</Option>
          </Select>
          <Select placeholder="状态" style={{ width: 150 }}>
            <Option value="ACTIVE">启用</Option>
            <Option value="INACTIVE">禁用</Option>
          </Select>
          <Button type="primary">查询</Button>
        </div>
      </Card>

      <Card>
        <Table columns={columns} dataSource={customerList} rowKey="id" />
      </Card>

      <Modal
        title={form.getFieldValue('id') ? '编辑客户' : '新建客户'}
        open={visible}
        onCancel={() => setVisible(false)}
        footer={null}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item name="id" hidden />
          <Form.Item name="code" label="客户编码" rules={[{ required: true, message: '请输入客户编码' }]}>
            <Input />
          </Form.Item>
          <Form.Item name="name" label="客户名称" rules={[{ required: true, message: '请输入客户名称' }]}>
            <Input />
          </Form.Item>
          <Form.Item name="customerLevel" label="客户等级" rules={[{ required: true, message: '请选择客户等级' }]}>
            <Select placeholder="请选择客户等级">
              <Option value="VIP">VIP客户</Option>
              <Option value="NORMAL">普通客户</Option>
            </Select>
          </Form.Item>
          <Form.Item name="customerStatus" label="状态" rules={[{ required: true, message: '请选择状态' }]}>
            <Select placeholder="请选择状态">
              <Option value="ACTIVE">启用</Option>
              <Option value="INACTIVE">禁用</Option>
            </Select>
          </Form.Item>
          <Form.Item name="phone" label="联系电话" rules={[{ required: true, message: '请输入联系电话' }]}>
            <Input />
          </Form.Item>
          <Form.Item name="email" label="电子邮箱">
            <Input />
          </Form.Item>
          <Form.Item name="address" label="地址">
            <Input.TextArea rows={3} />
          </Form.Item>
          <Form.Item name="city" label="城市">
            <Input />
          </Form.Item>
          <Form.Item name="province" label="省份">
            <Input />
          </Form.Item>
          <Form.Item style={{ display: 'flex', justifyContent: 'flex-end', gap: 16 }}>
            <Button onClick={() => setVisible(false)}>取消</Button>
            <Button type="primary" htmlType="submit">保存</Button>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Customer;