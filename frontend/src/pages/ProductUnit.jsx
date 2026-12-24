import { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, message, Space, Row, Col, InputNumber } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons';
import api from '../services/api';

const ProductUnit = () => {
  const [units, setUnits] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [form] = Form.useForm();
  const [editingUnit, setEditingUnit] = useState(null);
  const [searchText, setSearchText] = useState('');

  useEffect(() => {
    fetchUnits();
  }, []);

  const fetchUnits = async () => {
    setLoading(true);
    try {
      const response = await api.get('/api/unit');
      const list = (response.data || []).map(item => ({
        ...item,
        remark: item.description
      }));
      setUnits(list);
    } catch (error) {
      message.error('获取单位列表失败');
      setUnits([]);
    } finally {
      setLoading(false);
    }
  };

  const handleAdd = () => {
    setEditingUnit(null);
    form.resetFields();
    setIsModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingUnit(record);
    form.setFieldsValue(record);
    setIsModalVisible(true);
  };

  const handleDelete = (record) => {
    Modal.confirm({
      title: '确认删除',
      content: '您确定要删除此单位吗？',
          onOk: async () => {
        try {
          await api.delete(`/api/unit/${record.id}`);
          message.success('删除成功');
          fetchUnits();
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
        description: values.remark,
      };
      delete payload.remark;
      if (editingUnit) {
        await api.put('/api/unit', { ...payload, id: editingUnit.id });
        message.success('更新成功');
      } else {
        await api.post('/api/unit', payload);
        message.success('创建成功');
      }
      setIsModalVisible(false);
      fetchUnits();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleCancel = () => {
    setIsModalVisible(false);
  };

  const filteredUnits = units.filter(unit =>
    (unit.unitName || '').toLowerCase().includes(searchText.toLowerCase())
  );

  const columns = [
    {
      title: '单位编号',
      dataIndex: 'id',
      key: 'id',
    },
    {
      title: '单位',
      dataIndex: 'unitName',
      key: 'unitName',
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
              placeholder="搜索单位名称"
              prefix={<SearchOutlined />}
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              onPressEnter={async () => {
                if (!searchText) {
                  fetchUnits();
                  return;
                }
                setLoading(true);
                try {
                  const response = await api.post('/api/unit/search', { unitName: searchText });
                  const list = (response.data || []).map(item => ({
                    ...item,
                    remark: item.description
                  }));
                  setUnits(list);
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
                  fetchUnits();
                  return;
                }
                setLoading(true);
                try {
                  const response = await api.post('/api/unit/search', { unitName: searchText });
                  const list = (response.data || []).map(item => ({
                    ...item,
                    remark: item.description
                  }));
                  setUnits(list);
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
          新建单位
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={filteredUnits}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 10,
          showSizeChanger: true,
          showTotal: (total) => `共 ${total} 条记录`
        }}
      />

      <Modal
        title={editingUnit ? '编辑单位' : '新建单位'}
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
          <Form.Item
            name="unitName"
            label="单位"
            rules={[{ required: true, message: '请输入单位' }]}
          >
            <Input placeholder="请输入单位" />
          </Form.Item>

          <Form.Item name="remark" label="备注">
            <Input.TextArea rows={3} placeholder="请输入备注（选填）" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default ProductUnit;
