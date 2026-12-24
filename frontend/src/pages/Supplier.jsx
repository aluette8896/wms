import { Card, Table, Button, Modal, Form, Input, Select, message } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons';
import { useState, useEffect } from 'react';
import api from '../services/api';

const { Option } = Select;

const Supplier = () => {
  const [supplierList, setSupplierList] = useState([]);
  const [visible, setVisible] = useState(false);
  const [form] = Form.useForm();
  const [searchForm, setSearchForm] = useState({
    supplierCode: '',
    supplierName: '',
    supplierLevel: undefined,
    supplierStatus: undefined
  });

  useEffect(() => {
    fetchSupplierList();
  }, []);

  const fetchSupplierList = async (condition) => {
    try {
      if (condition) {
        const res = await api.post('/api/supplier/search', condition);
        setSupplierList(res.data || []);
      } else {
        const res = await api.get('/api/supplier');
        setSupplierList(res.data || []);
      }
    } catch (error) {
      message.error('获取供应商列表失败');
      console.error('获取供应商列表失败', error);
    }
  };

  const columns = [
    {
      title: '供应商编码',
      dataIndex: 'supplierCode',
      key: 'supplierCode',
    },
    {
      title: '供应商名称',
      dataIndex: 'supplierName',
      key: 'supplierName',
    },
    {
      title: '供应商等级',
      dataIndex: 'supplierLevel',
      key: 'supplierLevel',
      render: (level) => {
        const levelMap = {
          'VIP': 'VIP供应商',
          'NORMAL': '普通供应商'
        };
        return levelMap[level] || level;
      }
    },
    {
      title: '状态',
      dataIndex: 'supplierStatus',
      key: 'supplierStatus',
      render: (status) => {
        const statusMap = {
          'ACTIVE': '启用',
          'INACTIVE': '禁用'
        };
        return statusMap[status] || status;
      }
    },
    {
      title: '联系人',
      dataIndex: 'contactPerson',
      key: 'contactPerson',
    },
    {
      title: '联系电话',
      dataIndex: 'phone',
      key: 'phone',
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
      content: '您确定要删除这个供应商吗？',
      onOk: async () => {
        try {
          const res = await api.delete(`/api/supplier/${id}`);
          if (res?.code !== 200 || !res?.data) {
            throw new Error(res?.message || '删除失败');
          }
          message.success('删除成功');
          fetchSupplierList();
        } catch (error) {
          message.error(error?.message || '删除失败');
          console.error('删除供应商失败', error);
        }
      }
    });
  };

  const handleSubmit = async (values) => {
    try {
      if (values.id) {
        // 更新
        const res = await api.put('/api/supplier', values);
        if (res?.code !== 200 || !res?.data) {
          throw new Error(res?.message || '更新失败');
        }
        message.success('更新成功');
      } else {
        // 创建
        const res = await api.post('/api/supplier', values);
        if (res?.code !== 200 || !res?.data) {
          throw new Error(res?.message || '创建失败');
        }
        message.success('创建成功');
      }
      setVisible(false);
      fetchSupplierList();
    } catch (error) {
      message.error(error?.message || (values.id ? '更新失败' : '创建失败'));
      console.error('保存供应商失败', error);
    }
  };

  return (
    <div>
      <h1>供应商管理</h1>

      <Button
        type="primary"
        icon={<PlusOutlined />}
        onClick={handleAdd}
        style={{ marginBottom: 16 }}
      >
        新建供应商
      </Button>

      <Card style={{ marginBottom: 16 }}>
        <div style={{ display: 'flex', gap: 16, alignItems: 'center' }}>
          <Input
            placeholder="供应商编码"
            prefix={<SearchOutlined />}
            style={{ width: 200 }}
            value={searchForm.supplierCode}
            onChange={(e) => setSearchForm(prev => ({ ...prev, supplierCode: e.target.value }))}
          />
          <Input
            placeholder="供应商名称"
            style={{ width: 200 }}
            value={searchForm.supplierName}
            onChange={(e) => setSearchForm(prev => ({ ...prev, supplierName: e.target.value }))}
          />
          <Select
            placeholder="供应商等级"
            style={{ width: 150 }}
            allowClear
            value={searchForm.supplierLevel}
            onChange={(v) => setSearchForm(prev => ({ ...prev, supplierLevel: v }))}
          >
            <Option value="VIP">VIP供应商</Option>
            <Option value="NORMAL">普通供应商</Option>
          </Select>
          <Select
            placeholder="状态"
            style={{ width: 150 }}
            allowClear
            value={searchForm.supplierStatus}
            onChange={(v) => setSearchForm(prev => ({ ...prev, supplierStatus: v }))}
          >
            <Option value="ACTIVE">启用</Option>
            <Option value="INACTIVE">禁用</Option>
          </Select>
          <Button
            type="primary"
            onClick={() => {
              const condition = {
                supplierCode: searchForm.supplierCode,
                supplierName: searchForm.supplierName,
                supplierLevel: searchForm.supplierLevel,
                supplierStatus: searchForm.supplierStatus
              };
              fetchSupplierList(condition);
            }}
          >
            查询
          </Button>
        </div>
      </Card>

      <Card>
        <Table columns={columns} dataSource={supplierList} rowKey="id" />
      </Card>

      <Modal
        title={form.getFieldValue('id') ? '编辑供应商' : '新建供应商'}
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
          <Form.Item name="supplierCode" label="供应商编码" rules={[{ required: true, message: '请输入供应商编码' }]}>
            <Input />
          </Form.Item>
          <Form.Item name="supplierName" label="供应商名称" rules={[{ required: true, message: '请输入供应商名称' }]}>
            <Input />
          </Form.Item>
          <Form.Item name="supplierLevel" label="供应商等级" rules={[{ required: true, message: '请选择供应商等级' }]}>
            <Select placeholder="请选择供应商等级">
              <Option value="VIP">VIP供应商</Option>
              <Option value="NORMAL">普通供应商</Option>
            </Select>
          </Form.Item>
          <Form.Item name="supplierStatus" label="状态" rules={[{ required: true, message: '请选择状态' }]}>
            <Select placeholder="请选择状态">
              <Option value="ACTIVE">启用</Option>
              <Option value="INACTIVE">禁用</Option>
            </Select>
          </Form.Item>
          <Form.Item name="contactPerson" label="联系人" rules={[{ required: true, message: '请输入联系人' }]}>
            <Input />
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

export default Supplier;
