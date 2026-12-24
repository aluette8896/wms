import { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, Select, message, Space, Row, Col, DatePicker, Divider } from 'antd';
import { SearchOutlined, ExportOutlined, DownOutlined, UpOutlined } from '@ant-design/icons';
import api from '../services/api';

const { RangePicker } = DatePicker;
const { Option } = Select;

const Storage = () => {
  const [inventories, setInventories] = useState([]);
  const [loading, setLoading] = useState(false);
  const [expandedRowKeys, setExpandedRowKeys] = useState([]);
  const [expandedLocationKeys, setExpandedLocationKeys] = useState([]);
  const [batchBinsMap, setBatchBinsMap] = useState({});
  const [batchBinsLoadingMap, setBatchBinsLoadingMap] = useState({});
  const [searchText, setSearchText] = useState('');
  const [productFilter, setProductFilter] = useState(null);
  const [warehouseFilter, setWarehouseFilter] = useState(null);
  const [dateRange, setDateRange] = useState([]);
  const [products, setProducts] = useState([]);
  const [warehouses, setWarehouses] = useState([]);

  useEffect(() => {
    fetchInventories();
    fetchProducts();
    fetchWarehouses();
  }, []);

  const fetchInventories = async () => {
    setLoading(true);
    try {
      const response = await api.get('/api/inventory-batch/with-details');
      setInventories(response?.data || []);
    } catch (error) {
      message.error('获取库存列表失败');
      setInventories([]);
    } finally {
      setLoading(false);
    }
  };

  const fetchProducts = async () => {
    try {
      const response = await api.get('/api/prodSku/list');
      setProducts(response?.data || []);
    } catch (error) {
      console.error('获取产品列表失败', error);
      setProducts([]);
    }
  };

  const fetchWarehouses = async () => {
    try {
      const response = await api.get('/api/warehouse');
      setWarehouses(response?.data || []);
    } catch (error) {
      console.error('获取仓库列表失败', error);
      setWarehouses([]);
    }
  };

  const handleExport = () => {
    // 实现导出功能
    message.success('导出功能开发中');
  };

  const handleExpandBatch = (record) => {
    const key = record.id;
    if (expandedRowKeys.includes(key)) {
      setExpandedRowKeys(expandedRowKeys.filter(k => k !== key));
    } else {
      setExpandedRowKeys([...expandedRowKeys, key]);
    }
  };

  const handleExpandLocation = async (record) => {
    const key = record.id;
    const willExpand = !expandedLocationKeys.includes(key);
    if (!willExpand) {
      setExpandedLocationKeys(expandedLocationKeys.filter(k => k !== key));
      return;
    }

    setExpandedLocationKeys([...expandedLocationKeys, key]);
    if (batchBinsMap[record.id]) {
      return;
    }

    setBatchBinsLoadingMap(prev => ({ ...prev, [record.id]: true }));
    try {
      const response = await api.get(`/api/inventory-bin/batch/${record.id}`);
      setBatchBinsMap(prev => ({ ...prev, [record.id]: response?.data || [] }));
    } catch (error) {
      message.error('获取库位库存失败');
      setBatchBinsMap(prev => ({ ...prev, [record.id]: [] }));
    } finally {
      setBatchBinsLoadingMap(prev => ({ ...prev, [record.id]: false }));
    }
  };

  const filteredInventories = inventories.filter(inventory => {
    const matchesSearch = !searchText ||
      (inventory.skuCode?.toLowerCase().includes(searchText.toLowerCase()) ||
        inventory.skuName?.toLowerCase().includes(searchText.toLowerCase()) ||
        inventory.warehouseName?.toLowerCase().includes(searchText.toLowerCase()) ||
        inventory.batchNo?.toLowerCase().includes(searchText.toLowerCase()));

    const matchesProduct = !productFilter || inventory.skuId === productFilter;
    const matchesWarehouse = !warehouseFilter || inventory.warehouseId === warehouseFilter;

    return matchesSearch && matchesProduct && matchesWarehouse;
  });

  // 构建库存数据结构，按SKU分组
  const skuGroups = {};
  filteredInventories.forEach(inventory => {
    const groupKey = inventory.skuId ?? inventory.skuCode;
    if (!skuGroups[groupKey]) {
      skuGroups[groupKey] = {
        id: groupKey,
        skuId: inventory.skuId,
        skuCode: inventory.skuCode,
        skuName: inventory.skuName,
        totalQuantity: 0,
        availableQuantity: 0,
        frozenQuantity: 0,
        batches: []
      };
    }

    skuGroups[groupKey].totalQuantity += Number(inventory.totalQty || 0);
    skuGroups[groupKey].availableQuantity += Number(inventory.availableQty || 0);
    skuGroups[groupKey].frozenQuantity += Number(inventory.frozenQty || 0);

    skuGroups[groupKey].batches.push({
      id: inventory.id,
      warehouseId: inventory.warehouseId,
      warehouseName: inventory.warehouseName,
      batchNo: inventory.batchNo,
      totalQty: Number(inventory.totalQty || 0),
      availableQty: Number(inventory.availableQty || 0),
      frozenQty: Number(inventory.frozenQty || 0)
    });
  });

  const skuData = Object.values(skuGroups);

  // SKU层级列定义
  const skuColumns = [
    {
      title: () => (
        <span>
          <SearchOutlined /> 批次
        </span>
      ),
      key: 'expandBatch',
      render: (_, record) => (
        <Button
          type="link"
          icon={expandedRowKeys.includes(record.id) ? <UpOutlined /> : <DownOutlined />}
          onClick={() => handleExpandBatch(record)}
        >
          批次信息
        </Button>
      ),
      width: 100
    },
    {
      title: 'SKU',
      dataIndex: 'skuCode',
      key: 'skuCode',
    },
    {
      title: 'SKU名称',
      dataIndex: 'skuName',
      key: 'skuName',
    },
    {
      title: '数量',
      dataIndex: 'totalQuantity',
      key: 'totalQuantity',
    },
    {
      title: '可用数量',
      dataIndex: 'availableQuantity',
      key: 'availableQuantity',
    },
    {
      title: '冻结数量',
      dataIndex: 'frozenQuantity',
      key: 'frozenQuantity',
    },
  ];

  // 批次层级列定义
  const batchColumns = [
    {
      title: () => (
        <span>
          <SearchOutlined /> 库位
        </span>
      ),
      key: 'expandLocation',
      render: (_, record) => (
        <Button
          type="link"
          icon={expandedLocationKeys.includes(record.id) ? <UpOutlined /> : <DownOutlined />}
          onClick={() => handleExpandLocation(record)}
        >
          库位信息
        </Button>
      ),
      width: 100
    },
    {
      title: '仓库',
      dataIndex: 'warehouseName',
      key: 'warehouseName',
    },
    {
      title: '批次号',
      dataIndex: 'batchNo',
      key: 'batchNo',
    },
    {
      title: '数量',
      dataIndex: 'totalQty',
      key: 'totalQty',
    },
    {
      title: '可用数量',
      dataIndex: 'availableQty',
      key: 'availableQty',
    },
    {
      title: '冻结数量',
      dataIndex: 'frozenQty',
      key: 'frozenQty',
    },
  ];

  // 库位层级列定义
  const locationColumns = [
    {
      title: '库位',
      dataIndex: 'binId',
      key: 'binId',
    },
    {
      title: '产品状态',
      dataIndex: 'productStatus',
      key: 'productStatus',
    },
    {
      title: '数量',
      dataIndex: 'totalQty',
      key: 'totalQty',
    },
  ];

  // 展开行 - 批次信息
  const expandedBatchRow = (record) => {
    const isExpanded = expandedRowKeys.includes(record.id);
    if (!isExpanded) return null;

    return (
      <div style={{ margin: 0 }}>
        <Table
          columns={batchColumns}
          dataSource={record.batches}
          rowKey="id"
          pagination={false}
          expandable={{
            expandedRowRender: (batchRecord) => {
              const isLocationExpanded = expandedLocationKeys.includes(batchRecord.id);
              if (!isLocationExpanded) return null;

              const bins = batchBinsMap[batchRecord.id] || [];
              const loadingBins = !!batchBinsLoadingMap[batchRecord.id];
              const locationRows = bins.map(b => ({
                id: b.id,
                binId: b.binId,
                productStatus: b.productStatus,
                totalQty: Number(b.totalQty || 0),
              }));

              return (
                <div style={{ margin: 0 }}>
                  <Table
                    columns={locationColumns}
                    dataSource={locationRows}
                    rowKey="id"
                    pagination={false}
                    loading={loadingBins}
                  />
                </div>
              );
            },
            expandedRowKeys: expandedLocationKeys,
            expandIcon: () => null
          }}
        />
      </div>
    );
  };

  return (
    <div style={{ padding: 24 }}>
      <div style={{ marginBottom: 16 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
          <h2>库存详情</h2>
          <Button type="primary" icon={<ExportOutlined />} onClick={handleExport}>
            导出
          </Button>
        </div>

        {/* 筛选条件 */}
        <div style={{ padding: 16, backgroundColor: '#f5f5f5', borderRadius: 8 }}>
          <Row gutter={[16, 16]}>
            <Col span={6}>
              <Input
                placeholder="搜索SKU或产品名称"
                prefix={<SearchOutlined />}
                value={searchText}
                onChange={(e) => setSearchText(e.target.value)}
                style={{ width: '100%' }}
              />
            </Col>
            <Col span={6}>
              <Select
                placeholder="按产品筛选"
                value={productFilter}
                onChange={setProductFilter}
                allowClear
                style={{ width: '100%' }}
              >
                {products.map(product => (
                  <Option key={product.id} value={product.id}>{product.prodNameChn} ({product.skuCode})</Option>
                ))}
              </Select>
            </Col>
            <Col span={6}>
              <Select
                placeholder="按仓库筛选"
                value={warehouseFilter}
                onChange={setWarehouseFilter}
                allowClear
                style={{ width: '100%' }}
              >
                {warehouses.map(warehouse => (
                  <Option key={warehouse.id} value={warehouse.id}>{warehouse.warehouseName}</Option>
                ))}
              </Select>
            </Col>
            <Col span={6}>
              <RangePicker
                placeholder={['开始日期', '结束日期']}
                onChange={setDateRange}
                style={{ width: '100%' }}
              />
            </Col>

            <Col span={24} style={{ textAlign: 'right' }}>
              <Button onClick={() => {
                setSearchText('');
                setProductFilter(null);
                setWarehouseFilter(null);
                setDateRange([]);
              }}>
                重置筛选
              </Button>
              <Button type="primary" onClick={fetchInventories} style={{ marginLeft: 8 }}>
                查询
              </Button>
            </Col>
          </Row>
        </div>
      </div>

      <Table
        columns={skuColumns}
        dataSource={skuData}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 10,
          showSizeChanger: true,
          showTotal: (total) => `共 ${total} 条记录`
        }}
        expandable={{
          expandedRowRender: expandedBatchRow,
          expandedRowKeys,
          expandIcon: () => null
        }}
      />
    </div>
  );
};

export default Storage;
