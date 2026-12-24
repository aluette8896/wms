import { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, Switch, message, Select, Row, Col } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons';
import api from '../services/api';

const { Option } = Select;

// 兼容后端常见布尔格式：'1'/'0'、1/0、true/false、'true'/'false'
const toBool = (v) => v === true || v === '1' || v === 1 || v === 'true';
const to01 = (v) => (toBool(v) ? '1' : '0');

const Warehouse = () => {
  const [warehouses, setWarehouses] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [form] = Form.useForm();
  const [editingWarehouse, setEditingWarehouse] = useState(null);
  const [searchText, setSearchText] = useState('');
  const [statusFilter, setStatusFilter] = useState(null);

  useEffect(() => {
    fetchWarehouses();
  }, []);

  const fetchWarehouses = async () => {
    setLoading(true);
    try {
      const result = await api.get('/api/warehouse');
      // api 拦截器已经 return response.data，因此这里的 result 就是后端 Result
      const warehousesData = result?.data?.data || result?.data || [];
      setWarehouses(Array.isArray(warehousesData) ? warehousesData : []);
    } catch (error) {
      message.error('获取仓库列表失败');
    } finally {
      setLoading(false);
    }
  };

  const handleAdd = () => {
    setEditingWarehouse(null);
    form.resetFields();
    setIsModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingWarehouse(record);
    form.setFieldsValue({
      ...record,
      isActive: toBool(record?.isActive),
    });
    setIsModalVisible(true);
  };

  const handleDelete = (record) => {
    Modal.confirm({
      title: '确认禁用',
      content: '您确定要将此仓库设置为不可用吗？',
      onOk: async () => {
        try {
          const code = record?.warehouseCode;
          const name = record?.warehouseName;
          const res = code
            ? await api.delete(`/api/warehouse/code/${encodeURIComponent(code)}`)
            : name
              ? await api.delete(`/api/warehouse/name/${encodeURIComponent(name)}`)
              : await api.put('/api/warehouse', { id: record.id, isActive: '0' });
          // 后端返回 Result<Integer>，只需要检查code字段
          if (res?.code !== 200) {
            message.error(res?.message || '操作失败');
            return;
          }

          message.success(res?.message || '仓库已设置为不可用');

          // 先本地乐观更新，避免“请求成功但列表仍显示已启用”的体验
          setWarehouses((prev) =>
            prev.map((w) => {
              if (code && String(w?.warehouseCode) === String(code)) return { ...w, isActive: '0' };
              if (!code && name && String(w?.warehouseName) === String(name)) return { ...w, isActive: '0' };
              if (!code && String(w?.id) === String(record.id)) return { ...w, isActive: '0' };
              return w;
            })
          );

          // 再拉一次兜底（如果后端有更多字段变化）
          fetchWarehouses();
        } catch (error) {
          console.error('删除失败:', error);
          const backendMessage = error?.response?.data?.message;
          const status = error?.response?.status;
          const statusText = error?.response?.statusText;
          const messageText =
            backendMessage ||
            (status ? `请求失败 (${status}${statusText ? ` ${statusText}` : ''})` : null) ||
            error?.message ||
            '操作失败';
          message.error(messageText);
        }
      },
    });
  };

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      const formattedValues = {
        ...values,
        isActive: to01(values.isActive),
      };

      if (editingWarehouse) {
        const res = await api.put('/api/warehouse', { ...formattedValues, id: editingWarehouse.id });
        // 后端返回 Result<Integer>，只需要检查code字段
        if (res?.code !== 200) {
          message.error(res?.message || '更新失败');
          return;
        }
        message.success(res?.message || '更新成功');

        // 本地更新，避免刷新不及时造成“显示编辑成功但信息没变”
        setWarehouses((prev) =>
          prev.map((w) =>
            String(w.id) === String(editingWarehouse.id)
              ? { ...w, ...formattedValues, id: editingWarehouse.id }
              : w
          )
        );
      } else {
        const res = await api.post('/api/warehouse', formattedValues);
        // 后端返回 Result<Integer>，只需要检查code字段
        if (res?.code !== 200) {
          message.error(res?.message || '创建失败');
          return;
        }
        message.success(res?.message || '创建成功');
      }

      setIsModalVisible(false);
      fetchWarehouses();
    } catch (error) {
      console.error('操作失败:', error);
      message.error('操作失败');
    }
  };

  const handleCancel = () => {
    setIsModalVisible(false);
  };

  const columns = [
    {
      title: '仓库编号',
      dataIndex: 'warehouseCode',
      key: 'warehouseCode',
    },
    {
      title: '仓库名称',
      dataIndex: 'warehouseName',
      key: 'warehouseName',
    },
    {
      title: '地址',
      dataIndex: 'address',
      key: 'address',
    },
    {
      title: '备注',
      dataIndex: 'remark',
      key: 'remark',
    },
    {
      title: '是否可用',
      dataIndex: 'isActive',
      key: 'isActive',
      render: (v) => (toBool(v) ? '是' : '否'),
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <div>
          <Button
            type="primary"
            icon={<EditOutlined />}
            size="small"
            style={{ marginRight: 8 }}
            onClick={() => handleEdit(record)}
          >
            编辑
          </Button>
          <Button
            danger
            icon={<DeleteOutlined />}
            size="small"
            onClick={() => handleDelete(record)}
          >
            禁用
          </Button>
        </div>
      ),
    },
  ];

  const filteredWarehouses = warehouses.filter((warehouse) => {
    const name = warehouse?.warehouseName;
    const matchesSearch =
      typeof name === 'string' && name.toLowerCase().includes((searchText || '').toLowerCase());
    const matchesStatus = statusFilter == null ? true : String(to01(warehouse?.isActive)) === String(statusFilter);
    return matchesSearch && matchesStatus;
  });

  return (
    <div>
      <h2>仓库管理</h2>

      <Button
        type="primary"
        icon={<PlusOutlined />}
        onClick={handleAdd}
        style={{ marginBottom: 16 }}
      >
        新建仓库
      </Button>

      <Row gutter={16} style={{ marginBottom: 16 }}>
        <Col span={8}>
          <Input
            placeholder="搜索仓库名称"
            prefix={<SearchOutlined />}
            value={searchText}
            onChange={(e) => setSearchText(e.target.value)}
            style={{ width: '100%' }}
          />
        </Col>
        <Col span={4}>
          <Select
            placeholder="状态过滤"
            value={statusFilter}
            onChange={setStatusFilter}
            allowClear
            style={{ width: '100%' }}
          >
            <Option value="1">可用</Option>
            <Option value="0">不可用</Option>
          </Select>
        </Col>
      </Row>

      <Table
        columns={columns}
        dataSource={filteredWarehouses}
        rowKey="id"
        loading={loading}
        pagination={{ pageSize: 10 }}
        scroll={{ x: 'max-content' }}
      />

      <Modal
        title={editingWarehouse ? '编辑仓库' : '新建仓库'}
        open={isModalVisible}
        onOk={handleOk}
        onCancel={handleCancel}
        okText="保存"
        cancelText="取消"
        width={800}
      >
        <Form form={form} layout="vertical">
          <h3>1. 基本信息</h3>
          <Form.Item
            name="warehouseCode"
            label="仓库编号"
            rules={[{ required: true, message: '请输入仓库编号' }]}
          >
            <Input placeholder="请输入仓库编号" />
          </Form.Item>
          <Form.Item
            name="warehouseName"
            label="仓库名称"
            rules={[{ required: true, message: '请输入仓库名称' }]}
          >
            <Input placeholder="请输入仓库名称" />
          </Form.Item>
          <Form.Item
            name="length"
            label="长度"
            rules={[{ required: true, message: '请输入仓库长度' }]}
          >
            <Input placeholder="请输入仓库长度" />
          </Form.Item>
          <Form.Item
            name="width"
            label="宽度"
            rules={[{ required: true, message: '请输入仓库宽度' }]}
          >
            <Input placeholder="请输入仓库宽度" />
          </Form.Item>
          <Form.Item
            name="remark"
            label="备注"
          >
            <Input.TextArea placeholder="请输入备注信息" rows={3} />
          </Form.Item>
          <Form.Item
            name="isActive"
            label="是否可用"
            valuePropName="checked"
            initialValue={true}
          >
            <Switch />
          </Form.Item>

          <h3 style={{ marginTop: 24 }}>2. 地址</h3>
          <Form.Item
            name="address"
            label="地址"
            rules={[{ required: true, message: '请输入地址' }]}
          >
            <Input placeholder="请输入完整地址" />
          </Form.Item>
          <Form.Item
            name="addressLine1"
            label="Address Line1"
            rules={[{ required: true, message: '请输入地址第一行' }]}
          >
            <Input placeholder="请输入地址第一行" />
          </Form.Item>
          <Form.Item
            name="city"
            label="City"
            rules={[{ required: true, message: '请输入城市' }]}
          >
            <Input placeholder="请输入城市" />
          </Form.Item>
          <Form.Item
            name="zipCode"
            label="Zip/Postal Code"
            rules={[{ required: true, message: '请输入邮政编码' }]}
          >
            <Input placeholder="请输入邮政编码" />
          </Form.Item>
          <Form.Item
            name="addressLine2"
            label="Address Line2"
          >
            <Input placeholder="请输入地址第二行（可选）" />
          </Form.Item>
          <Form.Item
            name="stateProvince"
            label="State/Province"
            rules={[{ required: true, message: '请输入省/州' }]}
          >
            <Input placeholder="请输入省/州" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Warehouse;
