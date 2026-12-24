import { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, Select, Switch, message, Row, Col } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons';
import api from '../services/api';

const { Option } = Select;

const WarehouseZone = () => {
  const [zones, setZones] = useState([]);
  const [warehouses, setWarehouses] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [form] = Form.useForm();
  const [editingZone, setEditingZone] = useState(null);
  const [searchText, setSearchText] = useState('');
  const [warehouseFilter, setWarehouseFilter] = useState(null);
  const [statusFilter, setStatusFilter] = useState(null);

  useEffect(() => {
    fetchZones();
    fetchWarehouses();
  }, []);

  const fetchZones = async () => {
    setLoading(true);
    try {
      const response = await api.get('/api/warehouse/zone');
      setZones(response?.data?.data || response?.data || []);
    } catch (error) {
      message.error('获取库区列表失败');
    } finally {
      setLoading(false);
    }
  };

  const fetchWarehouses = async () => {
    try {
      const response = await api.get('/api/warehouse');
      const warehousesData = response?.data?.data || response?.data || [];
      setWarehouses(warehousesData.filter(w => w.isActive === '1'));
    } catch (error) {
      message.error('获取仓库列表失败');
    }
  };

  const handleAdd = () => {
    setEditingZone(null);
    form.resetFields();
    setIsModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingZone(record);
    // 确保isEnabled是布尔值，适应Switch组件
    const recordWithBooleanStatus = {
      ...record,
      isEnabled: record.isEnabled === true || record.isEnabled === 'true' || record.isEnabled === '1'
    };
    form.setFieldsValue(recordWithBooleanStatus);
    setIsModalVisible(true);
  };

  const handleDelete = (record) => {
    Modal.confirm({
      title: '确认禁用',
      content: '您确定要将此库区设置为不可用吗？',
      onOk: async () => {
        try {
          // 转换为与后端一致的格式 boolean
          const payload = {
            ...record,
            isEnabled: false
          };
          const res = await api.put('/api/warehouse/zone', payload);
          // 后端返回 Result<Integer>，只需要检查code字段
          if (res?.code !== 200) {
            message.error(res?.message || '操作失败');
            return;
          }
          message.success(res?.message || '库区已设置为不可用');
          fetchZones();
        } catch (error) {
          console.error('禁用库区失败:', error);
          message.error('操作失败');
        }
      }
    });
  };

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      // 转换为与后端一致的格式 boolean
      const formattedValues = {
        ...values,
        isEnabled: !!values.isEnabled
      };

      if (editingZone) {
        const res = await api.put('/api/warehouse/zone', { ...formattedValues, id: editingZone.id });
        // 后端返回 Result<Integer>，只需要检查code字段
        if (res?.code !== 200) {
          message.error(res?.message || '更新失败');
          return;
        }
        message.success(res?.message || '更新成功');
      } else {
        const res = await api.post('/api/warehouse/zone', formattedValues);
        // 后端返回 Result<Integer>，只需要检查code字段
        if (res?.code !== 200) {
          message.error(res?.message || '创建失败');
          return;
        }
        message.success(res?.message || '创建成功');
      }
      setIsModalVisible(false);
      fetchZones();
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
      title: '库区编号',
      dataIndex: 'zoneCode',
      key: 'zoneCode',
    },
    {
      title: '库区名称',
      dataIndex: 'zoneName',
      key: 'zoneName',
    },
    {
      title: '内部名称',
      dataIndex: 'internalName',
      key: 'internalName',
    },
    {
      title: '仓库',
      dataIndex: 'warehouseId',
      key: 'warehouseId',
      render: (text) => {
        const warehouse = warehouses.find(w => w.id === text);
        return warehouse ? warehouse.warehouseName : '';
      },
    },
    {
      title: '备注',
      dataIndex: 'remark',
      key: 'remark',
    },
    {
      title: '是否可用',
      dataIndex: 'isEnabled',
      key: 'isEnabled',
      render: (text) => text ? '是' : '否',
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

  const filteredZones = zones.filter(zone => {
    const matchesSearch = zone.zoneName?.toLowerCase().includes(searchText.toLowerCase()) ||
      zone.zoneCode?.toLowerCase().includes(searchText.toLowerCase()) ||
      zone.internalName?.toLowerCase().includes(searchText.toLowerCase());
    const matchesWarehouse = warehouseFilter === null ? true : zone.warehouseId === warehouseFilter;
    const matchesStatus = statusFilter === null ? true : zone.isEnabled === (statusFilter === '1');
    return matchesSearch && matchesWarehouse && matchesStatus;
  });

  return (
    <div>
      <h2>库区管理</h2>

      <Button
        type="primary"
        icon={<PlusOutlined />}
        onClick={handleAdd}
        style={{ marginBottom: 16 }}
      >
        新建库区
      </Button>

      <Row gutter={16} style={{ marginBottom: 16 }}>
        <Col span={8}>
          <Input
            placeholder="搜索库区名称、编号或内部名称"
            prefix={<SearchOutlined />}
            value={searchText}
            onChange={(e) => setSearchText(e.target.value)}
            style={{ width: '100%' }}
          />
        </Col>
        <Col span={6}>
          <Select
            placeholder="选择仓库"
            value={warehouseFilter}
            onChange={setWarehouseFilter}
            allowClear
            style={{ width: '100%' }}
          >
            {warehouses.map(warehouse => (
              <Option key={warehouse.id} value={warehouse.id}>
                {warehouse.warehouseName}
              </Option>
            ))}
          </Select>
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
        dataSource={filteredZones}
        rowKey="id"
        loading={loading}
        pagination={{ pageSize: 10 }}
        scroll={{ x: 'max-content' }}
      />

      <Modal
        title={editingZone ? '编辑库区' : '新建库区'}
        open={isModalVisible}
        onOk={handleOk}
        onCancel={handleCancel}
        okText="保存"
        cancelText="取消"
        width={800}
      >
        <Form form={form} layout="vertical">
          <div style={{ display: 'flex', gap: 24 }}>
            <div style={{ flex: 1 }}>
              <Form.Item
                name="warehouseId"
                label="仓库"
                rules={[{ required: true, message: '请选择仓库' }]}
              >
                <Select placeholder="请选择仓库">
                  {warehouses.map(warehouse => (
                    <Option key={warehouse.id} value={warehouse.id}>
                      {warehouse.warehouseName}
                    </Option>
                  ))}
                </Select>
              </Form.Item>
              <Form.Item
                name="zoneCode"
                label="库区编号"
                rules={[{ required: true, message: '请输入库区编号' }]}
              >
                <Input placeholder="请输入库区编号" />
              </Form.Item>
              <Form.Item
                name="zoneName"
                label="库区名称"
                rules={[{ required: true, message: '请输入库区名称' }]}
              >
                <Input placeholder="请输入库区名称" />
              </Form.Item>
              <Form.Item
                name="layers"
                label="层数"
                rules={[{ required: true, message: '请输入层数' }]}
              >
                <Input type="number" placeholder="请输入层数" min={1} />
              </Form.Item>
              <Form.Item
                name="internalName"
                label="内部名称"
              >
                <Input placeholder="请输入内部名称（选填）" />
              </Form.Item>
              <Form.Item
                name="remark"
                label="备注"
              >
                <Input.TextArea rows={3} placeholder="请输入备注（选填）" />
              </Form.Item>
            </div>

            <div style={{ flex: 1 }}>
              <Form.Item
                name="length"
                label="长度"
                rules={[{ required: true, message: '请输入长度' }]}
              >
                <Input type="number" placeholder="请输入长度" min={0} step="0.1" />
              </Form.Item>
              <Form.Item
                name="width"
                label="宽度"
                rules={[{ required: true, message: '请输入宽度' }]}
              >
                <Input type="number" placeholder="请输入宽度" min={0} step="0.1" />
              </Form.Item>
              <Form.Item
                name="zoneTag"
                label="库区标签"
              >
                <Input placeholder="请输入库区标签（选填）" />
              </Form.Item>
              <Form.Item
                name="isEnabled"
                label="是否可用"
                valuePropName="checked"
                initialValue={true}
              >
                <Switch defaultChecked />
              </Form.Item>
            </div>
          </div>
        </Form>
      </Modal>
    </div>
  );
};

export default WarehouseZone;