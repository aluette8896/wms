import { Card, Row, Col, Statistic, Table, Progress, Tag, Space } from 'antd';
import { GiftOutlined, InboxOutlined, ShoppingOutlined, StockOutlined, ClockCircleOutlined, BarChartOutlined } from '@ant-design/icons';
import { useEffect, useState } from 'react';
import api from '../services/api';

const Dashboard = () => {
  const [statistics, setStatistics] = useState({
    totalProducts: 0,
    pendingReceivingTasks: 0,
    pendingPickingTasks: 0,
    totalInventory: 0,
    lowStockItems: 0,
    pendingInboundOrders: 0,
    pendingOutboundOrders: 0
  });

  const [recentInbound, setRecentInbound] = useState([]);
  const [recentOutbound, setRecentOutbound] = useState([]);
  const [lowStockProducts, setLowStockProducts] = useState([]);
  const [tableLoading, setTableLoading] = useState(false);

  useEffect(() => {
    const formatDateTime = (value) => {
      if (!value) return '';
      const d = new Date(value);
      if (Number.isNaN(d.getTime())) return String(value);
      return d.toLocaleString('zh-CN', { hour12: false });
    };

    const sum = (arr, selector) =>
      arr.reduce((acc, item) => {
        const v = selector(item);
        const n = v == null ? 0 : Number(v);
        return acc + (Number.isFinite(n) ? n : 0);
      }, 0);

    const distinctCount = (arr, selector) => new Set(arr.map(selector).filter(v => v != null)).size;

    const mapInboundStatusToDashboard = (status) => {
      if (status === 'RECEIVING') return 'IN_PROGRESS';
      if (status === 'CANCELED') return 'PENDING';
      return status;
    };

    const mapOutboundStatusToDashboard = (status) => {
      if (status === 'PICKING') return 'IN_PROGRESS';
      if (status === 'CANCELED') return 'PENDING';
      return status;
    };

    const fetchAll = async () => {
      setTableLoading(true);
      try {
        const [statRes, inboundRes, outboundRes, inventoryRes] = await Promise.all([
          api.get('/api/dashboard/statistics'),
          api.get('/api/inbound/list-with-details'),
          api.get('/api/outbound/list-with-details'),
          api.get('/api/inventory-batch/with-details'),
        ]);

        const stat = statRes?.data || {};
        const inboundList = Array.isArray(inboundRes?.data) ? inboundRes.data : [];
        const outboundList = Array.isArray(outboundRes?.data) ? outboundRes.data : [];

        const pendingInboundOrders = inboundList.filter(x => x?.inboundStatus === 'PENDING').length;
        const pendingOutboundOrders = outboundList.filter(x => x?.outboundStatus === 'PENDING').length;

        setStatistics({
          totalProducts: stat.productCount ?? 0,
          pendingReceivingTasks: stat.pendingReceivingTasks ?? 0,
          pendingPickingTasks: stat.pendingPickingTasks ?? 0,
          totalInventory: stat.totalInventory ?? 0,
          lowStockItems: stat.lowStockCount ?? 0,
          pendingInboundOrders,
          pendingOutboundOrders
        });

        const recentInbounds = [...inboundList]
          .sort((a, b) => new Date(b?.createTime || 0).getTime() - new Date(a?.createTime || 0).getTime())
          .slice(0, 5);

        const inboundRows = await Promise.all(recentInbounds.map(async (x) => {
          let detailList = [];
          try {
            const r = await api.get(`/api/inbound-details/inbound/${x.id}`);
            detailList = Array.isArray(r?.data) ? r.data : [];
          } catch {
            detailList = [];
          }
          const products = distinctCount(detailList, d => d?.skuId);
          const quantity = sum(detailList, d => d?.toReceivedQty);
          return {
            id: x.id,
            orderNo: x.inboundNo,
            warehouse: x.warehouseName,
            products,
            quantity,
            status: mapInboundStatusToDashboard(x.inboundStatus),
            date: formatDateTime(x.createTime)
          };
        }));
        setRecentInbound(inboundRows);

        const recentOutbounds = [...outboundList]
          .sort((a, b) => new Date(b?.createTime || 0).getTime() - new Date(a?.createTime || 0).getTime())
          .slice(0, 5);

        const outboundRows = await Promise.all(recentOutbounds.map(async (x) => {
          let detailList = [];
          try {
            const r = await api.get(`/api/outbound-details/outbound/${x.id}`);
            detailList = Array.isArray(r?.data) ? r.data : [];
          } catch {
            detailList = [];
          }
          const products = distinctCount(detailList, d => d?.skuId);
          const quantity = sum(detailList, d => d?.outQty);
          return {
            id: x.id,
            orderNo: x.outboundNo,
            customer: x.customerName,
            products,
            quantity,
            status: mapOutboundStatusToDashboard(x.outboundStatus),
            date: formatDateTime(x.createTime)
          };
        }));
        setRecentOutbound(outboundRows);

        const minStock = 10;
        const batches = Array.isArray(inventoryRes?.data) ? inventoryRes.data : [];
        const skuMap = new Map();
        for (const b of batches) {
          const key = b?.skuCode || b?.skuId || b?.id;
          if (!key) continue;
          const current = skuMap.get(key) || {
            id: b?.skuId || b?.id,
            sku: b?.skuCode,
            name: b?.skuName,
            currentStock: 0,
            minStock,
            unit: '件'
          };
          const addQty = b?.availableQty == null ? 0 : Number(b.availableQty);
          current.currentStock += Number.isFinite(addQty) ? addQty : 0;
          skuMap.set(key, current);
        }
        const lowStock = Array.from(skuMap.values())
          .filter(x => x.currentStock < minStock)
          .sort((a, b) => a.currentStock - b.currentStock)
          .slice(0, 20);
        setLowStockProducts(lowStock);
      } finally {
        setTableLoading(false);
      }
    };

    fetchAll();
  }, []);

  const inboundColumns = [
    {
      title: '入库单号',
      dataIndex: 'orderNo',
      key: 'orderNo',
    },
    {
      title: '仓库',
      dataIndex: 'warehouse',
      key: 'warehouse',
    },
    {
      title: '产品数量',
      dataIndex: 'products',
      key: 'products',
    },
    {
      title: '总数量',
      dataIndex: 'quantity',
      key: 'quantity',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const statusMap = {
          'PENDING': <Tag color="orange">待处理</Tag>,
          'IN_PROGRESS': <Tag color="blue">进行中</Tag>,
          'COMPLETED': <Tag color="green">已完成</Tag>
        };
        return statusMap[status] || status;
      }
    },
    {
      title: '日期',
      dataIndex: 'date',
      key: 'date',
    },
  ];

  const outboundColumns = [
    {
      title: '出库单号',
      dataIndex: 'orderNo',
      key: 'orderNo',
    },
    {
      title: '客户',
      dataIndex: 'customer',
      key: 'customer',
    },
    {
      title: '产品数量',
      dataIndex: 'products',
      key: 'products',
    },
    {
      title: '总数量',
      dataIndex: 'quantity',
      key: 'quantity',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const statusMap = {
          'PENDING': <Tag color="orange">待处理</Tag>,
          'IN_PROGRESS': <Tag color="blue">进行中</Tag>,
          'COMPLETED': <Tag color="green">已完成</Tag>
        };
        return statusMap[status] || status;
      }
    },
    {
      title: '日期',
      dataIndex: 'date',
      key: 'date',
    },
  ];

  const lowStockColumns = [
    {
      title: 'SKU',
      dataIndex: 'sku',
      key: 'sku',
    },
    {
      title: '产品名称',
      dataIndex: 'name',
      key: 'name',
    },
    {
      title: '当前库存',
      dataIndex: 'currentStock',
      key: 'currentStock',
    },
    {
      title: '最低库存',
      dataIndex: 'minStock',
      key: 'minStock',
    },
    {
      title: '单位',
      dataIndex: 'unit',
      key: 'unit',
    },
    {
      title: '库存预警',
      key: 'progress',
      render: (_, record) => {
        const minStock = Number(record.minStock) || 1;
        const currentStock = Number(record.currentStock) || 0;
        const percent = (currentStock / minStock) * 100;
        return <Progress percent={Math.min(percent, 100)} status={percent < 50 ? 'exception' : 'normal'} />;
      },
    },
  ];

  return (
    <div style={{ padding: 24 }}>
      <div style={{ marginBottom: 24 }}>
        <h2>仪表盘</h2>
        <p style={{ color: '#999' }}>欢迎使用仓库管理系统，以下是系统的实时统计数据</p>
      </div>

      {/* 核心统计卡片 */}
      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col span={6}>
          <Card hoverable>
            <Statistic
              title="产品数量"
              value={statistics.totalProducts}
              prefix={<GiftOutlined />}
              valueStyle={{ color: '#52c41a' }}
              suffix="种"
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card hoverable>
            <Statistic
              title="待收货任务"
              value={statistics.pendingReceivingTasks}
              prefix={<InboxOutlined />}
              valueStyle={{ color: '#1890ff' }}
              suffix="个"
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card hoverable>
            <Statistic
              title="待拣货任务"
              value={statistics.pendingPickingTasks}
              prefix={<ShoppingOutlined />}
              valueStyle={{ color: '#fa8c16' }}
              suffix="个"
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card hoverable>
            <Statistic
              title="总库存数量"
              value={statistics.totalInventory}
              prefix={<StockOutlined />}
              valueStyle={{ color: '#722ed1' }}
              suffix="件"
            />
          </Card>
        </Col>
      </Row>

      {/* 辅助统计卡片 */}
      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col span={8}>
          <Card hoverable>
            <Statistic
              title="待处理入库单"
              value={statistics.pendingInboundOrders}
              prefix={<InboxOutlined />}
              valueStyle={{ color: '#52c41a' }}
              suffix="张"
            />
          </Card>
        </Col>
        <Col span={8}>
          <Card hoverable>
            <Statistic
              title="待处理出库单"
              value={statistics.pendingOutboundOrders}
              prefix={<ShoppingOutlined />}
              valueStyle={{ color: '#1890ff' }}
              suffix="张"
            />
          </Card>
        </Col>
        <Col span={8}>
          <Card hoverable>
            <Statistic
              title="低库存商品"
              value={statistics.lowStockItems}
              prefix={<ClockCircleOutlined />}
              valueStyle={{ color: '#cf1322' }}
              suffix="种"
            />
          </Card>
        </Col>
      </Row>

      {/* 详细数据表格 */}
      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col span={12}>
          <Card title="近期入库记录" extra={<a href="/inbound">查看更多</a>}>
            <Table columns={inboundColumns} dataSource={recentInbound} rowKey="id" pagination={false} loading={tableLoading} />
          </Card>
        </Col>
        <Col span={12}>
          <Card title="近期出库记录" extra={<a href="/outbound">查看更多</a>}>
            <Table columns={outboundColumns} dataSource={recentOutbound} rowKey="id" pagination={false} loading={tableLoading} />
          </Card>
        </Col>
      </Row>

      {/* 低库存预警 */}
      <Row gutter={16}>
        <Col span={24}>
          <Card title="低库存商品预警" extra={<a href="/inventory">查看所有</a>}>
            <Table columns={lowStockColumns} dataSource={lowStockProducts} rowKey="id" pagination={{ pageSize: 5 }} loading={tableLoading} />
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default Dashboard;
