import { useState, useEffect, useMemo } from 'react';
import { Table, Button, Modal, Form, Input, Select, Switch, message, Card, Row, Col } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined, AppstoreOutlined } from '@ant-design/icons';
import api from '../services/api';

const { Option } = Select;

const WarehouseBin = () => {
  const [bins, setBins] = useState([]);
  const [warehouses, setWarehouses] = useState([]);
  const [zones, setZones] = useState([]);
  const [allZones, setAllZones] = useState([]);
  const [racks, setRacks] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [isBatchModalVisible, setIsBatchModalVisible] = useState(false);
  const [form] = Form.useForm();
  const [batchForm] = Form.useForm();
  const [editingBin, setEditingBin] = useState(null);
  const [searchText, setSearchText] = useState('');
  const [warehouseFilter, setWarehouseFilter] = useState(null);
  const [zoneFilter, setZoneFilter] = useState(null);
  const [statusFilter, setStatusFilter] = useState(null);
  const [binTypeFilter, setBinTypeFilter] = useState(null);
  const [storageRuleFilter, setStorageRuleFilter] = useState(null);
  const [occupiedFilter, setOccupiedFilter] = useState(null);

  useEffect(() => {
    fetchBins();
    fetchWarehouses();
    fetchAllZones();
  }, []);

  const fetchBins = async () => {
    setLoading(true);
    try {
      const response = await api.get('/api/warehouse/bin');
      setBins(response?.data?.data || response?.data || []);
    } catch (error) {
      message.error('获取库位列表失败');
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

  const fetchZonesByWarehouse = async (warehouseId) => {
    try {
      const response = await api.get(`/api/warehouse/zone/warehouse/${warehouseId}`);
      const zonesData = response?.data?.data || response?.data || [];
      setZones(zonesData.filter(z => z.isEnabled));
    } catch (error) {
      message.error('获取库区列表失败');
    }
  };

  const fetchRacksByZone = async (zoneId) => {
    try {
      const response = await api.get(`/api/warehouse/rack/zone/${zoneId}`);
      setRacks(response?.data?.data || response?.data || []);
    } catch (error) {
      message.error('获取货架列表失败');
    }
  };

  const fetchAllZones = async () => {
    try {
      const response = await api.get('/api/warehouse/zone');
      const zonesData = response?.data?.data || response?.data || [];
      setAllZones(zonesData.filter(z => z.isEnabled));
    } catch {
      // ignore
    }
  };

  const zonesForFilter = useMemo(() => {
    if (!warehouseFilter) return allZones;
    return allZones.filter(z => z.warehouseId === warehouseFilter);
  }, [allZones, warehouseFilter]);

  const toBool = (v) => v === true || v === 1 || v === '1' || v === 'true';
  const getOccupied = (bin) => {
    if (bin == null) return false;
    if ('occupied' in bin) return toBool(bin.occupied);
    if ('isOccupied' in bin) return toBool(bin.isOccupied);
    if ('occupiedFlag' in bin) return toBool(bin.occupiedFlag);
    return false;
  };

  const handleAdd = () => {
    setEditingBin(null);
    form.resetFields();
    setIsModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingBin(record);
    form.setFieldsValue({
      ...record,
      isEnabled: toBool(record.isEnabled)
    });
    if (record?.warehouseId) fetchZonesByWarehouse(record.warehouseId);
    if (record?.zoneId) fetchRacksByZone(record.zoneId);
    setIsModalVisible(true);
  };

  const handleToggleEnabled = async (record) => {
    const nextEnabled = !toBool(record.isEnabled);
    try {
      // 转换为与后端一致的格式 boolean
      const payload = {
        ...record,
        isEnabled: nextEnabled
      };
      const res = await api.put('/api/warehouse/bin', payload);
      // 后端返回 Result<Integer>，只需要检查code字段
      if (res?.code !== 200) {
        message.error(res?.message || '状态更新失败');
        return;
      }
      message.success(res?.message || (nextEnabled ? '库位已启用' : '库位已禁用'));
      fetchBins();
    } catch (e) {
      console.error('状态更新失败:', e);
      message.error('状态更新失败');
    }
  };

  const handleDelete = (record) => {
    Modal.confirm({
      title: '确认禁用',
      content: '您确定要将此库位设置为不可用吗？',
      onOk: async () => {
        try {
          // 转换为与后端一致的格式 boolean
          const payload = {
            ...record,
            isEnabled: false
          };
          const res = await api.put('/api/warehouse/bin', payload);
          // 后端返回 Result<Integer>，只需要检查code字段
          if (res?.code !== 200) {
            message.error(res?.message || '操作失败');
            return;
          }
          message.success(res?.message || '库位已设置为不可用');
          fetchBins();
        } catch (error) {
          console.error('禁用库位失败:', error);
          message.error('操作失败');
        }
      }
    });
  };

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      // 转换为与后端一致的格式 boolean
      const payload = {
        ...values,
        isEnabled: !!values.isEnabled
      };
      if (editingBin) {
        const res = await api.put('/api/warehouse/bin', { ...editingBin, ...payload });
        // 后端返回 Result<Integer>，只需要检查code字段
        if (res?.code !== 200) {
          message.error(res?.message || '更新失败');
          return;
        }
        message.success(res?.message || '更新成功');
      } else {
        const res = await api.post('/api/warehouse/bin', payload);
        // 后端返回 Result<Integer>，只需要检查code字段
        if (res?.code !== 200) {
          message.error(res?.message || '创建失败');
          return;
        }
        message.success(res?.message || '创建成功');
      }
      setIsModalVisible(false);
      fetchBins();
    } catch (error) {
      console.error('操作失败:', error);
      message.error('操作失败');
    }
  };

  const handleCancel = () => {
    setIsModalVisible(false);
  };

  const handleBatchGenerate = async () => {
    try {
      const values = await batchForm.validateFields();
      const response = await api.post('/api/warehouse/bin/batch-generate', values);
      message.success(`成功生成 ${response.data} 个库位`);
      setIsBatchModalVisible(false);
      fetchBins();
    } catch (error) {
      message.error('批量生成库位失败');
    }
  };

  const handleBatchCancel = () => {
    setIsBatchModalVisible(false);
  };

  // 筛选区联动：仅用于筛选，不要复用到弹窗
  const handleWarehouseChange = (warehouseId) => {
    setWarehouseFilter(warehouseId);
    setZoneFilter(null);
    if (warehouseId) fetchZonesByWarehouse(warehouseId);
    else setZones([]);
  };

  const handleZoneChange = (zoneId) => {
    setZoneFilter(zoneId);
    if (zoneId) fetchRacksByZone(zoneId);
    else setRacks([]);
  };

  // 弹窗联动（避免污染筛选状态）
  const handleFormWarehouseChange = (warehouseId) => {
    form.setFieldsValue({ zoneId: null });
    if (warehouseId) fetchZonesByWarehouse(warehouseId);
    else setZones([]);
  };

  const handleFormZoneChange = (zoneId) => {
    if (zoneId) fetchRacksByZone(zoneId);
    else setRacks([]);
  };

  const columns = [
    {
      title: '库位',
      dataIndex: 'binName',
      key: 'binName',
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
      title: '货架类型',
      dataIndex: 'rackType',
      key: 'rackType',
    },
    {
      title: '库位类型',
      dataIndex: 'binType',
      key: 'binType',
    },
    {
      title: '存放规则',
      dataIndex: 'storageRule',
      key: 'storageRule',
    },
    {
      title: '列数',
      dataIndex: 'column',
      key: 'column',
    },
    {
      title: '层数',
      dataIndex: 'layer',
      key: 'layer',
    },
    {
      title: '是否占用',
      key: 'occupied',
      render: (_, record) => (getOccupied(record) ? '是' : '否'),
    },
    {
      title: '是否可用',
      dataIndex: 'isEnabled',
      key: 'isEnabled',
      render: (text) => toBool(text) ? '是' : '否',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <div style={{ display: 'flex', gap: '8px' }}>
          <Button
            type="primary"
            icon={<EditOutlined />}
            size="small"
            onClick={() => handleEdit(record)}
          >
            编辑
          </Button>
          <Button
            type={toBool(record.isEnabled) ? 'default' : 'primary'}
            size="small"
            onClick={() => handleToggleEnabled(record)}
          >
            {toBool(record.isEnabled) ? '禁用' : '启用'}
          </Button>
        </div>
      ),
    },
  ];

  const filteredBins = bins.filter(bin => {
    const matchesSearch = (bin.binName || '').toLowerCase().includes(searchText.toLowerCase());
    const matchesWarehouse = warehouseFilter === null ? true : bin.warehouseId === warehouseFilter;
    const matchesZone = zoneFilter === null ? true : bin.zoneId === zoneFilter;
    const matchesStatus = statusFilter === null ? true : (toBool(bin.isEnabled) === (statusFilter === '1'));
    const matchesBinType = binTypeFilter === null ? true : bin.binType === binTypeFilter;
    const matchesStorageRule = storageRuleFilter === null ? true : bin.storageRule === storageRuleFilter;
    const matchesOccupied = occupiedFilter === null ? true : (getOccupied(bin) === (occupiedFilter === '1'));
    return matchesSearch && matchesWarehouse && matchesZone && matchesStatus && matchesBinType && matchesStorageRule && matchesOccupied;
  });

  return (
    <div>
      <h2>库位管理</h2>

      <div style={{ marginBottom: 16 }}>
        <Button
          type="primary"
          icon={<AppstoreOutlined />}
          style={{ marginRight: 8 }}
          onClick={() => setIsBatchModalVisible(true)}
        >
          批量生成库位
        </Button>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          新建库位
        </Button>
      </div>

      <Row gutter={16} style={{ marginBottom: 16 }}>
        <Col span={8}>
          <Input
            placeholder="搜索库位名称"
            prefix={<SearchOutlined />}
            value={searchText}
            onChange={(e) => setSearchText(e.target.value)}
            style={{ width: '100%' }}
          />
        </Col>
        <Col span={4}>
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
        <Col span={4}>
          <Select
            placeholder="选择库区"
            value={zoneFilter}
            onChange={handleZoneChange}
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
        <Col span={3}>
          <Select
            placeholder="状态"
            value={statusFilter}
            onChange={setStatusFilter}
            allowClear
            style={{ width: '100%' }}
          >
            <Option value="1">可用</Option>
            <Option value="0">不可用</Option>
          </Select>
        </Col>
        <Col span={3}>
          <Select
            placeholder="库位类型"
            value={binTypeFilter}
            onChange={setBinTypeFilter}
            allowClear
            style={{ width: '100%' }}
          >
            <Option value="NORMAL">普通</Option>
            <Option value="COLD">冷藏</Option>
            <Option value="HIGH">高层</Option>
          </Select>
        </Col>
        <Col span={3}>
          <Select
            placeholder="存放规则"
            value={storageRuleFilter}
            onChange={setStorageRuleFilter}
            allowClear
            style={{ width: '100%' }}
          >
            <Option value="SINGLE_SKU">单SKU存放</Option>
            <Option value="FIFO">先进先出</Option>
            <Option value="LIFO">后进先出</Option>
            <Option value="FEFO">先过期先出</Option>
          </Select>
        </Col>
        <Col span={3}>
          <Select
            placeholder="是否占用"
            value={occupiedFilter}
            onChange={setOccupiedFilter}
            allowClear
            style={{ width: '100%' }}
          >
            <Option value="1">占用</Option>
            <Option value="0">未占用</Option>
          </Select>
        </Col>
      </Row>

      <Table
        columns={columns}
        dataSource={filteredBins}
        rowKey="id"
        loading={loading}
        pagination={{ pageSize: 10 }}
      />

      {/* 新建/编辑库位弹窗 */}
      <Modal
        title={editingBin ? '编辑库位' : '新建库位'}
        open={isModalVisible}
        onOk={handleOk}
        onCancel={handleCancel}
        okText="确定"
        cancelText="取消"
        width={800}
      >
        <Form form={form} layout="vertical">
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="warehouseId"
                label="仓库"
                rules={[{ required: true, message: '请选择仓库' }]}
              >
                <Select placeholder="请选择仓库" onChange={handleFormWarehouseChange} allowClear>
                  {warehouses.map(warehouse => (
                    <Option key={warehouse.id} value={warehouse.id}>
                      {warehouse.warehouseName}
                    </Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="zoneId"
                label="库区"
                rules={[{ required: true, message: '请选择库区' }]}
              >
                <Select placeholder="请选择库区" onChange={handleFormZoneChange} allowClear>
                  {zones.map(zone => (
                    <Option key={zone.id} value={zone.id}>
                      {zone.zoneName}
                    </Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="zoneLayer"
                label="库区层数"
                rules={[{ required: true, message: '请输入库区层数' }]}
              >
                <Input type="number" placeholder="请输入库区层数" min={1} />
              </Form.Item>
            </Col>
            <Col span={12}>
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
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="binType"
                label="库位类型"
                rules={[{ required: true, message: '请选择库位类型' }]}
              >
                <Select placeholder="请选择库位类型">
                  <Option value="NORMAL">普通</Option>
                  <Option value="COLD">冷藏</Option>
                  <Option value="HIGH">高层</Option>
                </Select>
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="layer"
                label="库位层数"
                rules={[{ required: true, message: '请输入库位层数' }]}
              >
                <Input type="number" placeholder="请输入库位层数" min={1} />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="binName"
                label="名称"
                rules={[{ required: true, message: '请输入名称' }]}
              >
                <Input placeholder="请输入名称" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="maxWeight"
                label="单库区最大承重(单位：lb)"
                rules={[{ required: true, message: '请输入单库区最大承重' }]}
              >
                <Input type="number" placeholder="请输入单库区最大承重" min={0} />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="isEnabled"
                label="是否可用"
                valuePropName="checked"
                initialValue={true}
              >
                <Switch defaultChecked />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="volume"
                label="单库位容积(单位：ft³)"
                rules={[{ required: true, message: '请输入单库位容积' }]}
              >
                <Input type="number" placeholder="请输入单库位容积" min={0} />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="storageRule"
                label="存放规则"
                rules={[{ required: true, message: '请选择存放规则' }]}
              >
                <Select placeholder="请选择存放规则">
                  <Option value="SINGLE_SKU">单SKU存放</Option>
                  <Option value="FIFO">先进先出</Option>
                  <Option value="LIFO">后进先出</Option>
                  <Option value="FEFO">先过期先出</Option>
                </Select>
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="lowOccupancyAlert"
                label="低占用率提醒"
              >
                <Input placeholder="请输入" suffix="%" />
              </Form.Item>
            </Col>
          </Row>
        </Form>
      </Modal>

      {/* 批量生成库位弹窗 */}
      <Modal
        title="批量生成库位"
        open={isBatchModalVisible}
        onOk={handleBatchGenerate}
        onCancel={handleBatchCancel}
        okText="生成"
        cancelText="取消"
        width={800}
      >
        <Form form={batchForm} layout="vertical">
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="warehouseId"
                label="仓库"
                rules={[{ required: true, message: '请选择仓库' }]}
              >
                <Select placeholder="请选择仓库" onChange={handleWarehouseChange}>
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
                <Select placeholder="请选择库区" onChange={handleZoneChange}>
                  {zones.map(zone => (
                    <Option key={zone.id} value={zone.id}>
                      {zone.zoneName}
                    </Option>
                  ))}
                </Select>
              </Form.Item>
              <Form.Item
                name="zoneLayer"
                label="库区层数"
                rules={[{ required: true, message: '请输入库区层数' }]}
              >
                <Select placeholder="请选择库区层数">
                  {[1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map(layer => (
                    <Option key={layer} value={layer}>{layer}</Option>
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
              <Form.Item
                name="maxWeight"
                label="单库位最大承重(lb)"
                rules={[{ required: true, message: '请输入单库位最大承重' }]}
              >
                <Input type="number" placeholder="请输入单库位最大承重" min={0} />
              </Form.Item>
              <Form.Item
                name="lowOccupancyAlert"
                label="低占用率提醒(%)"
              >
                <Input type="number" placeholder="请输入低占用率提醒" min={0} max={100} />
              </Form.Item>
            </Col>
            <Col span={12}>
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
                name="columns"
                label="列数"
                rules={[{ required: true, message: '请输入列数' }]}
              >
                <Input type="number" placeholder="请输入列数" min={1} />
              </Form.Item>
              <Form.Item
                name="layers"
                label="层数"
                rules={[{ required: true, message: '请输入层数' }]}
              >
                <Input type="number" placeholder="请输入层数" min={1} />
              </Form.Item>
              <Form.Item
                name="binType"
                label="库位类型"
                rules={[{ required: true, message: '请选择库位类型' }]}
              >
                <Select placeholder="请选择库位类型">
                  <Option value="NORMAL">普通</Option>
                  <Option value="COLD">冷藏</Option>
                  <Option value="HIGH">高层</Option>
                </Select>
              </Form.Item>
              <Form.Item
                name="volume"
                label="单库位容积(ft³)"
              >
                <Input type="number" placeholder="请输入单库位容积" min={0} />
              </Form.Item>
              <Form.Item
                name="storageRule"
                label="存放规则"
                rules={[{ required: true, message: '请选择存放规则' }]}
              >
                <Select placeholder="请选择存放规则">
                  <Option value="SINGLE_SKU">单SKU存放</Option>
                  <Option value="FIFO">先进先出</Option>
                  <Option value="LIFO">后进先出</Option>
                  <Option value="FEFO">先过期先出</Option>
                </Select>
              </Form.Item>
            </Col>
          </Row>
          <Card title="库位生成规则" size="small" style={{ marginTop: 16 }}>
            <p>1. 库位编号格式：货架名称-列数-层数</p>
            <p>2. 示例：A1-3-1 表示 A1 货架 第三列 第一层</p>
            <p>3. 生成的库位默认启用</p>
          </Card>
        </Form>
      </Modal>
    </div>
  );
};

export default WarehouseBin;