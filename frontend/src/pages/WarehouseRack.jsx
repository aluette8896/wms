import { useState, useEffect, useMemo } from 'react';
import { Table, Button, Modal, Form, Input, Select, Switch, message, Row, Col, Space, Tag } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons';
import api from '../services/api';

const { Option } = Select;

const WarehouseRack = () => {
  const [racks, setRacks] = useState([]);
  const [warehouses, setWarehouses] = useState([]);
  const [zones, setZones] = useState([]);
  const [allZones, setAllZones] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [form] = Form.useForm();
  const [editingRack, setEditingRack] = useState(null);
  const [searchText, setSearchText] = useState('');
  const [warehouseFilter, setWarehouseFilter] = useState(null);
  const [zoneFilter, setZoneFilter] = useState(null);
  const [typeFilter, setTypeFilter] = useState(null);

  useEffect(() => {
    fetchRacks();
    fetchWarehouses();
    fetchAllZones();
  }, []);

  const fetchRacks = async () => {
    setLoading(true);
    try {
      const response = await api.get('/api/warehouse/rack');
      setRacks(response?.data?.data || response?.data || []);
    } catch (error) {
      message.error('获取货架列表失败');
    } finally {
      setLoading(false);
    }
  };

  const toBool = (v) => v === true || v === 1 || v === '1' || v === 'true' || v === 'Y' || v === 'y';

  const fetchWarehouses = async () => {
    try {
      const response = await api.get('/api/warehouse');
      const warehousesData = response?.data?.data || response?.data || [];
      setWarehouses(warehousesData.filter(w => toBool(w.isActive)));
    } catch (error) {
      message.error('获取仓库列表失败');
    }
  };

  const fetchZonesByWarehouse = async (warehouseId) => {
    try {
      const response = await api.get(`/api/warehouse/zone/warehouse/${warehouseId}`);
      const zonesData = response?.data?.data || response?.data || [];
      setZones(zonesData.filter(z => toBool(z.isEnabled)));
    } catch (error) {
      message.error('获取库区列表失败');
    }
  };

  const fetchAllZones = async () => {
    try {
      const response = await api.get('/api/warehouse/zone');
      const zonesData = response?.data?.data || response?.data || [];
      setAllZones(zonesData.filter(z => toBool(z.isEnabled)));
    } catch {
      // ignore
    }
  };

  const zonesForFilter = useMemo(() => {
    if (!warehouseFilter) return allZones;
    return allZones.filter(z => z.warehouseId === warehouseFilter);
  }, [allZones, warehouseFilter]);

  const handleAdd = () => {
    setEditingRack(null);
    form.resetFields();
    form.setFieldsValue({ isDoubleRack: false });
    setZones([]);
    setIsModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingRack(record);
    const normalized = {
      ...record,
      isDoubleRack: record.isDoubleRack === true || record.isDoubleRack === '1' || record.isDoubleRack === 1
    };
    form.setFieldsValue(normalized);
    fetchZonesByWarehouse(record.warehouseId);
    setIsModalVisible(true);
  };

  const handleDelete = (id) => {
    Modal.confirm({
      title: '确认删除',
      content: '您确定要删除这个货架吗？',
      okText: '删除',
      okButtonProps: { danger: true },
      cancelText: '取消',
      onOk: async () => {
        try {
          const res = await api.delete(`/api/warehouse/rack/${id}`);
          // 后端返回 Result<Integer>，只需要检查code字段
          if (res?.code !== 200) {
            message.error(res?.message || '删除失败');
            return;
          }
          message.success(res?.message || '删除成功');
          fetchRacks();
        } catch (error) {
          console.error('删除货架失败:', error);
          message.error('删除失败');
        }
      }
    });
  };

  const handleToggleEnabled = async (record) => {
    const nextEnabled = !toBool(record.isEnabled);
    try {
      // 转换为与后端一致的格式 '1'/'0'
      const payload = {
        ...record,
        id: record.id,
        isEnabled: nextEnabled ? '1' : '0',
      };
      const res = await api.put('/api/warehouse/rack', payload);
      // 后端返回 Result<Integer>，只需要检查code字段
      if (res?.code !== 200) {
        message.error(res?.message || '状态更新失败');
        return;
      }
      message.success(res?.message || (nextEnabled ? '已启用' : '已禁用'));
      fetchRacks();
    } catch (e) {
      console.error('状态更新失败:', e);
      message.error('状态更新失败');
    }
  };

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      if (values.isDoubleRack) {
        if (!values.rackPosition) {
          message.error('双排货架必须选择货架位置');
          return;
        }
        if (!values.relatedRackId) {
          message.error('双排货架必须选择关联货架');
          return;
        }
      } else {
        values.rackPosition = null;
        values.relatedRackId = null;
      }

      // 转换为与后端一致的格式 '1'/'0'
      const formattedValues = {
        ...values,
        isDoubleRack: values.isDoubleRack ? '1' : '0',
        isEnabled: values.isEnabled ? '1' : '0'
      };

      if (editingRack) {
        const res = await api.put('/api/warehouse/rack', { ...formattedValues, id: editingRack.id });
        // 后端返回 Result<Integer>，只需要检查code字段
        if (res?.code !== 200) {
          message.error(res?.message || '更新失败');
          return;
        }
        message.success(res?.message || '更新成功');
      } else {
        const res = await api.post('/api/warehouse/rack', formattedValues);
        // 后端返回 Result<Integer>，只需要检查code字段
        if (res?.code !== 200) {
          message.error(res?.message || '创建失败');
          return;
        }
        message.success(res?.message || '创建成功');
      }
      setIsModalVisible(false);
      fetchRacks();
    } catch (error) {
      console.error('操作失败:', error);
      message.error('操作失败');
    }
  };

  const handleCancel = () => {
    setIsModalVisible(false);
  };

  const handleWarehouseChange = (warehouseId) => {
    setWarehouseFilter(warehouseId);
    setZoneFilter(null);
    if (warehouseId) {
      fetchZonesByWarehouse(warehouseId);
    } else {
      setZones([]);
    }
  };

  const columns = [
    {
      title: '货架名称',
      dataIndex: 'rackName',
      key: 'rackName',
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
      title: '库区',
      dataIndex: 'zoneId',
      key: 'zoneId',
      render: (text) => {
        const zone = allZones.find(z => z.id === text);
        return zone ? zone.zoneName : '';
      },
    },
    {
      title: '库区层数',
      dataIndex: 'zoneLayer',
      key: 'zoneLayer',
      render: (text) => text || 0,
    },
    {
      title: '库区位数',
      dataIndex: 'zoneSlots',
      key: 'zoneSlots',
      render: (text) => text ?? '-',
    },
    {
      title: '档案类型',
      dataIndex: 'archiveType',
      key: 'archiveType',
      render: (text) => text ?? '-',
    },
    {
      title: '货架类型',
      dataIndex: 'rackType',
      key: 'rackType',
    },
    {
      title: '货架位置',
      dataIndex: 'rackPosition',
      key: 'rackPosition',
    },
    {
      title: '关联货架',
      dataIndex: 'relatedRackId',
      key: 'relatedRackId',
      render: (text) => {
        const relatedRack = racks.find(r => r.id === text);
        return relatedRack ? relatedRack.rackName : '-';
      },
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" size="small" danger icon={<DeleteOutlined />} onClick={() => handleDelete(record.id)}>
            删除
          </Button>
        </Space>
      ),
    },
  ];

  const filteredRacks = racks.filter(rack => {
    const matchesSearch = (rack.rackName || '').toLowerCase().includes((searchText || '').toLowerCase());
    const matchesWarehouse = warehouseFilter === null ? true : rack.warehouseId === warehouseFilter;
    const matchesZone = zoneFilter === null ? true : rack.zoneId === zoneFilter;
    const matchesType = typeFilter === null ? true : rack.rackType === typeFilter;
    return matchesSearch && matchesWarehouse && matchesZone && matchesType;
  });

  return (
    <div>
      <h2>货架管理</h2>

      <Button
        type="primary"
        icon={<PlusOutlined />}
        onClick={handleAdd}
        style={{ marginBottom: 16 }}
      >
        新建货架
      </Button>

      <Row gutter={16} style={{ marginBottom: 16 }}>
        <Col span={8}>
          <Input
            placeholder="搜索货架名称"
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
            onChange={handleWarehouseChange}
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
        <Col span={6}>
          <Select
            placeholder="选择库区"
            value={zoneFilter}
            onChange={setZoneFilter}
            allowClear
            style={{ width: '100%' }}
          >
            {zonesForFilter.map(zone => (
              <Option key={zone.id} value={zone.id}>
                {zone.zoneName}
              </Option>
            ))}
          </Select>
        </Col>
        <Col span={4}>
          <Select
            placeholder="选择类型"
            value={typeFilter}
            onChange={setTypeFilter}
            allowClear
            style={{ width: '100%' }}
          >
            <Option value="SINGLE">单排</Option>
            <Option value="DOUBLE">双排</Option>
            <Option value="MULTI">多排</Option>
          </Select>
        </Col>
      </Row>

      <Table
        columns={columns}
        dataSource={filteredRacks}
        rowKey="id"
        loading={loading}
        pagination={{ pageSize: 10 }}
      />

      <Modal
        title={editingRack ? '编辑货架' : '新建货架'}
        open={isModalVisible}
        onOk={handleOk}
        onCancel={handleCancel}
        okText="保存"
        cancelText="取消"
      >
        <Form form={form} layout="vertical">
          <Form.Item
            name="rackName"
            label="货架名称"
            rules={[{ required: true, message: '请输入货架名称' }]}
          >
            <Input placeholder="请输入货架名称" />
          </Form.Item>

          <Form.Item
            name="warehouseId"
            label="仓库"
            rules={[{ required: true, message: '请选择仓库' }]}
          >
            <Select
              placeholder="请选择仓库"
              allowClear
              onChange={(id) => {
                form.setFieldsValue({ zoneId: null });
                if (id) fetchZonesByWarehouse(id);
                else setZones([]);
              }}
            >
              {warehouses.map(warehouse => (
                <Option key={warehouse.id} value={warehouse.id}>
                  {warehouse.warehouseName}
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="zoneId"
            label="库区"
            rules={[{ required: true, message: '请选择库区' }]}
          >
            <Select placeholder="请选择库区" allowClear>
              {zones.map(zone => (
                <Option key={zone.id} value={zone.id}>
                  {zone.zoneName}
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="rackLength"
            label="货架长度"
            rules={[{ required: true, message: '请输入货架长度' }]}
          >
            <Input type="number" placeholder="请输入货架长度" min={0} />
          </Form.Item>

          <Form.Item
            name="rackWidth"
            label="货架宽度"
            rules={[{ required: true, message: '请输入货架宽度' }]}
          >
            <Input type="number" placeholder="请输入货架宽度" min={0} />
          </Form.Item>

          <Form.Item name="zoneLayer" label="库区层数（选填）">
            <Input type="number" placeholder="不填则默认0" min={0} />
          </Form.Item>

          <Form.Item
            name="rackType"
            label="货架类型"
            rules={[{ required: true, message: '请选择货架类型' }]}
          >
            <Select placeholder="请选择货架类型">
              <Option value="SINGLE">单排</Option>
              <Option value="DOUBLE">双排</Option>
              <Option value="MULTI">多排</Option>
            </Select>
          </Form.Item>

          <Form.Item
            name="isDoubleRack"
            label="双排货架"
            valuePropName="checked"
            initialValue={false}
          >
            <Switch />
          </Form.Item>

          <Form.Item shouldUpdate={(prev, cur) => prev.isDoubleRack !== cur.isDoubleRack} noStyle>
            {({ getFieldValue }) => {
              const isDouble = !!getFieldValue('isDoubleRack');
              return (
                <>
                  <Form.Item
                    name="rackPosition"
                    label="货架位置"
                    rules={isDouble ? [{ required: true, message: '双排货架必须选择货架位置' }] : []}
                  >
                    <Select
                      placeholder={isDouble ? '请选择货架位置' : '单排/多排可不选'}
                      allowClear
                      disabled={!isDouble}
                    >
                      <Option value="OUTER">外</Option>
                      <Option value="INNER">内</Option>
                    </Select>
                  </Form.Item>

                  <Form.Item
                    name="relatedRackId"
                    label="关联货架"
                    rules={isDouble ? [{ required: true, message: '双排货架必须选择关联货架' }] : []}
                  >
                    <Select
                      placeholder={isDouble ? '请选择关联货架' : '单排/多排可不选'}
                      allowClear
                      disabled={!isDouble}
                    >
                      {racks.filter(r => r.id !== editingRack?.id).map(rack => (
                        <Option key={rack.id} value={rack.id}>
                          {rack.rackName}
                        </Option>
                      ))}
                    </Select>
                  </Form.Item>
                </>
              );
            }}
          </Form.Item>

          <Form.Item name="zoneSlots" label="库区位数">
            <Input type="number" placeholder="选填" min={0} />
          </Form.Item>

          <Form.Item name="archiveType" label="档案类型">
            <Input placeholder="选填" />
          </Form.Item>

        </Form>
      </Modal>
    </div>
  );
};

export default WarehouseRack;