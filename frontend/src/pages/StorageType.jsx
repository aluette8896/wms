import { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, message, Space, Row, Col, InputNumber } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons';
import api from '../services/api';

const StorageType = () => {
  const [storageTypes, setStorageTypes] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [form] = Form.useForm();
  const [editingStorageType, setEditingStorageType] = useState(null);
  const [searchText, setSearchText] = useState('');

  useEffect(() => {
    fetchStorageTypes();
  }, []);

  const fetchStorageTypes = async () => {
    setLoading(true);
    try {
      const response = await api.get('/api/prodStorageType');
      const list = (response.data || []).map(item => ({
        ...item,
        storageTypeName: item.storageType,
        shelfLife: item.validityDays,
        warningDays: item.alertDays,
      }));
      setStorageTypes(list);
    } catch (error) {
      message.error('获取存放类型列表失败');
      setStorageTypes([]);
    } finally {
      setLoading(false);
    }
  };

  const handleAdd = () => {
    setEditingStorageType(null);
    form.resetFields();
    form.setFieldsValue({ shelfLife: 0, warningDays: 0 });
    setIsModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingStorageType(record);
    form.setFieldsValue({
      ...record,
      shelfLife: record?.shelfLife ?? 0,
      warningDays: record?.warningDays ?? 0,
    });
    setIsModalVisible(true);
  };

  const handleDelete = (record) => {
    Modal.confirm({
      title: '确认删除',
      content: '您确定要删除此存放类型吗？',
          onOk: async () => {
        try {
          await api.delete(`/api/prodStorageType/${record.id}`);
          message.success('删除成功');
          fetchStorageTypes();
        } catch (error) {
          message.error('删除失败');
        }
      }
    });
  };

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      const payload = {
        ...values,
        storageType: values.storageTypeName,
        validityDays: values.shelfLife,
        alertDays: values.warningDays,
      };
      delete payload.storageTypeName;
      delete payload.shelfLife;
      delete payload.warningDays;
      if (editingStorageType) {
        await api.put('/api/prodStorageType', { ...payload, id: editingStorageType.id });
        message.success('更新成功');
      } else {
        await api.post('/api/prodStorageType', payload);
        message.success('创建成功');
      }
      setIsModalVisible(false);
      fetchStorageTypes();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleCancel = () => {
    setIsModalVisible(false);
  };

  const filteredStorageTypes = storageTypes.filter(type =>
    (type.storageTypeName || '').toLowerCase().includes(searchText.toLowerCase())
  );

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      key: 'id',
    },
    {
      title: '存放类型',
      dataIndex: 'storageTypeName',
      key: 'storageTypeName',
    },
    {
      title: '保质期（天）',
      dataIndex: 'shelfLife',
      key: 'shelfLife',
      render: (days) => days || 0
    },
    {
      title: '预警天数',
      dataIndex: 'warningDays',
      key: 'warningDays',
      render: (days) => days || 0
    },
    {
      title: '备注',
      dataIndex: 'remark',
      key: 'remark',
      render: (text) => text || '-'
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" size="small" danger icon={<DeleteOutlined />} onClick={() => handleDelete(record)}>
            删除
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div style={{ padding: 24 }}>
      <div style={{ marginBottom: 16, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <Space>
            <Input
              placeholder="搜索存放类型"
              prefix={<SearchOutlined />}
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              onPressEnter={async () => {
                if (!searchText) {
                  fetchStorageTypes();
                  return;
                }
                setLoading(true);
                try {
                  const response = await api.post('/api/prodStorageType/search', { storageType: searchText });
                  const list = (response.data || []).map(item => ({
                    ...item,
                    storageTypeName: item.storageType,
                    shelfLife: item.validityDays,
                    warningDays: item.alertDays,
                  }));
                  setStorageTypes(list);
                } catch (error) {
                  message.error('查询失败');
                } finally {
                  setLoading(false);
                }
              }}
              style={{ width: 300 }}
            />
            <Button
              onClick={async () => {
                if (!searchText) {
                  fetchStorageTypes();
                  return;
                }
                setLoading(true);
                try {
                  const response = await api.post('/api/prodStorageType/search', { storageType: searchText });
                  const list = (response.data || []).map(item => ({
                    ...item,
                    storageTypeName: item.storageType,
                    shelfLife: item.validityDays,
                    warningDays: item.alertDays,
                  }));
                  setStorageTypes(list);
                } catch (error) {
                  message.error('查询失败');
                } finally {
                  setLoading(false);
                }
              }}
            >
              查询
            </Button>
          </Space>
        </div>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          新建存放类型
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={filteredStorageTypes}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 10,
          showSizeChanger: true,
          showTotal: (total) => `共 ${total} 条记录`
        }}
      />

      <Modal
        title={editingStorageType ? '编辑存放类型' : '新建存放类型'}
        open={isModalVisible}
        onOk={handleOk}
        onCancel={handleCancel}
        width={600}
        okText="保存"
        cancelText="取消"
      >
        <Form
          form={form}
          layout="vertical"
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="storageTypeName" label="存放类型" rules={[{ required: true, message: '请输入存放类型' }]}>
                <Input placeholder="请输入存放类型" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="shelfLife" label="保质期（天）">
                <InputNumber
                  placeholder="请输入保质期天数"
                  min={0}
                  precision={0}
                  style={{ width: '100%' }}
                />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="warningDays" label="预警天数">
                <InputNumber
                  placeholder="请输入预警天数"
                  min={0}
                  precision={0}
                  style={{ width: '100%' }}
                />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item name="remark" label="备注">
            <Input.TextArea rows={3} placeholder="请输入备注（选填）" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default StorageType;
