import { useState, useEffect, useMemo } from 'react';
import { Card, Table, Button, Input, DatePicker, Form, message, Row, Col, Divider, Alert, Space, InputNumber } from 'antd';
import { SearchOutlined, PlusOutlined, ReloadOutlined } from '@ant-design/icons';
import { useSearchParams } from 'react-router-dom';
import api from '../services/api';

const TrayReceiving = () => {
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [searchText, setSearchText] = useState('');
  const [trayList, setTrayList] = useState([]);
  const [form] = Form.useForm();

  const [searchParams] = useSearchParams();
  const inboundId = searchParams.get('inboundId');
  const inboundNo = searchParams.get('inboundNo');

  const [productList, setProductList] = useState([]);
  const [receivingTasks, setReceivingTasks] = useState([]);
  const [loadingProducts, setLoadingProducts] = useState(false);
  const [loadingTasks, setLoadingTasks] = useState(false);
  const [saving, setSaving] = useState(false);

  const fetchInboundDetails = async () => {
    if (!inboundId) {
      setProductList([]);
      return;
    }
    setLoadingProducts(true);
    try {
      const res = await api.get(`/api/inbound-details/inbound/${inboundId}`);
      const list = res?.data || [];
      setProductList(Array.isArray(list) ? list : []);
    } catch (e) {
      message.error('获取入库明细失败');
      setProductList([]);
    } finally {
      setLoadingProducts(false);
    }
  };

  const fetchReceivingTasks = async () => {
    if (!inboundId) {
      setReceivingTasks([]);
      return;
    }
    setLoadingTasks(true);
    try {
      const res = await api.get(`/api/inbound-receiving-task/inbound/${inboundId}`);
      const list = res?.data || [];
      setReceivingTasks(Array.isArray(list) ? list : []);
    } catch (e) {
      message.error('获取收货任务失败');
      setReceivingTasks([]);
    } finally {
      setLoadingTasks(false);
    }
  };

  useEffect(() => {
    // inboundId 变化时刷新
    setSelectedProduct(null);
    setTrayList([]);
    form.resetFields();
    fetchInboundDetails();
    fetchReceivingTasks();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [inboundId]);

  const mergedProductRows = useMemo(() => {
    // 以收货任务为主：每条任务可被“完成”一次
    // 兼容字段名（不同表/VO 可能不同）
    const getSku = (x) => x.skuCode || x.sku || x.prodSku || x.sku_no;
    const getNameEn = (x) => x.prodNameEng || x.prodNameEn || x.productNameEn || x.prodNameEn;
    const getNameCn = (x) => x.prodNameChn || x.prodNameCn || x.productNameCn || x.prodNameCn;

    const detailsBySku = new Map((productList || []).map(d => [getSku(d), d]));

    return (receivingTasks || []).map(t => {
      const sku = getSku(t);
      const d = detailsBySku.get(sku) || {};
      return {
        ...d,
        ...t,
        id: t.id ?? d.id,
        sku,
        prodNameEn: getNameEn(t) || getNameEn(d) || '-',
        prodNameCn: getNameCn(t) || getNameCn(d) || '-',
        totalQty: t.plannedQuantity ?? t.planQty ?? d.quantity ?? 0,
        actualQuantity: t.actualQuantity ?? t.actualQty ?? 0,
      };
    });
  }, [productList, receivingTasks]);

  const filteredProducts = mergedProductRows.filter(product => {
    const q = (searchText || '').toLowerCase();
    if (!q) return true;
    return (
      (product.prodNameEn || '').toLowerCase().includes(q) ||
      (product.prodNameCn || '').toLowerCase().includes(q) ||
      (product.sku || '').toLowerCase().includes(q)
    );
  });

  const handleProductSelect = (product) => {
    setSelectedProduct(product);
    setTrayList([]);
    form.resetFields();
  };

  const handleAddTray = () => {
    const newTray = {
      id: Date.now(),
      trayNo: `No.${trayList.length + 1}`,
      quantity: 0,
      productionDate: null
    };
    setTrayList([...trayList, newTray]);
  };

  const handleDeleteTray = (trayId) => {
    const newTrayList = trayList.filter(tray => tray.id !== trayId);
    setTrayList(newTrayList);
  };

  const handleTrayQuantityChange = (trayId, value) => {
    const newTrayList = trayList.map(tray => {
      if (tray.id === trayId) {
        return { ...tray, quantity: parseInt(value, 10) || 0 };
      }
      return tray;
    });
    setTrayList(newTrayList);
  };

  const handleTrayDateChange = (trayId, date) => {
    const newTrayList = trayList.map(tray => {
      if (tray.id === trayId) {
        return { ...tray, productionDate: date };
      }
      return tray;
    });
    setTrayList(newTrayList);
  };

  const totalAssigned = trayList.reduce((sum, tray) => sum + (tray.quantity || 0), 0);
  const isFullyAssigned = selectedProduct && totalAssigned === (selectedProduct.totalQty || 0);

  const handleSave = async () => {
    if (!inboundId) {
      message.warning('缺少 inboundId，无法收货');
      return;
    }
    if (!selectedProduct) {
      message.warning('请先选择产品/任务');
      return;
    }

    if (!Array.isArray(trayList)) {
      message.error('数据格式错误，请刷新页面重试');
      return;
    }

    const planned = Number(selectedProduct.totalQty || 0);
    if (totalAssigned !== planned) {
      message.error(`分配数量(${totalAssigned})与计划数量(${planned})不一致，无法保存`);
      return;
    }

    if (trayList.some(tray => !tray.productionDate)) {
      message.error('所有托盘的生产日期都必须填写');
      return;
    }

    const taskId = selectedProduct.id; // mergedProductRows 已优先使用 task.id
    if (!taskId) {
      message.error('缺少收货任务ID，无法提交');
      return;
    }

    const v = form.getFieldsValue();
    const binId = v.binId;
    if (!binId) {
      message.error('请填写上架库位(binId)');
      return;
    }

    // 构造后端需要的 DTO
    const payload = {
      taskId: taskId,
      binId: binId,
      trays: trayList.map(t => ({
        trayNo: t.trayNo,
        quantity: t.quantity,
        productionDate: t.productionDate ? t.productionDate.format('YYYY-MM-DD') : null
      }))
    };

    setSaving(true);
    try {
      await api.post(`/api/inbound/complete-task/${taskId}`, payload);
      message.success('收货任务已完成');
      // 刷新任务与列表
      await fetchReceivingTasks();
      setSelectedProduct(null);
      setTrayList([]);
      form.resetFields();
    } catch (e) {
      message.error('保存失败');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div style={{ padding: 24 }}>
      <h1>托盘收货</h1>

      {!inboundId && (
        <Alert
          type="warning"
          showIcon
          message="未传入 inboundId"
          description="请从入库单列表点击“托盘收货”进入（会自动携带 inboundId 与 inboundNo）。"
          style={{ marginBottom: 16 }}
        />
      )}

      <Space style={{ marginBottom: 16 }}>
        <div>入库单：{inboundNo || '-'}（ID: {inboundId || '-'}）</div>
        <Button icon={<ReloadOutlined />} onClick={() => { fetchInboundDetails(); fetchReceivingTasks(); }} disabled={!inboundId}>
          刷新
        </Button>
      </Space>

      <Row gutter={16}>
        <Col span={8}>
          <Card title="产品/任务列表">
            <Input
              placeholder="搜索产品名称或SKU"
              prefix={<SearchOutlined />}
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              style={{ marginBottom: 16 }}
              allowClear
            />
            <Table
              columns={[
                { title: 'SKU', dataIndex: 'sku', key: 'sku' },
                { title: '产品英文名称', dataIndex: 'prodNameEn', key: 'prodNameEn' },
                { title: '产品中文名称', dataIndex: 'prodNameCn', key: 'prodNameCn' },
                { title: '计划收货数量', dataIndex: 'totalQty', key: 'totalQty' },
              ]}
              dataSource={filteredProducts}
              rowKey={(r) => String(r.id ?? r.sku)}
              pagination={false}
              loading={loadingProducts || loadingTasks}
              onRow={(record) => ({
                onClick: () => handleProductSelect(record),
                style: {
                  cursor: 'pointer',
                  backgroundColor: selectedProduct?.id === record.id ? '#e6f7ff' : ''
                }
              })}
              scroll={{ y: 400 }}
            />
          </Card>
        </Col>

        <Col span={16}>
          {selectedProduct ? (
            <Card title="收货明细">
              <Divider>基本信息</Divider>
              <Row gutter={16}>
                <Col span={8}><div><strong>SKU:</strong> {selectedProduct.sku}</div></Col>
                <Col span={8}><div><strong>产品英文名称:</strong> {selectedProduct.prodNameEn}</div></Col>
                <Col span={8}><div><strong>产品中文名称:</strong> {selectedProduct.prodNameCn}</div></Col>
                <Col span={8}><div><strong>计划收货数量:</strong> {selectedProduct.totalQty}</div></Col>
              </Row>

              <Divider>上架库位</Divider>
              <Form form={form} layout="inline">
                <Form.Item name="binId" label="上架库位(binId)" rules={[{ required: true, message: '请输入 binId' }]}>
                  <InputNumber min={1} precision={0} style={{ width: 180 }} placeholder="例如 1" />
                </Form.Item>
              </Form>

              <Divider>快捷设置</Divider>
              <Form form={form} layout="inline">
                <Form.Item name="trayCapacity" label="产品托盘容量(CS)">
                  <Input style={{ width: 120 }} />
                </Form.Item>
                <Form.Item>
                  <Button type="primary" onClick={handleAddTray} icon={<PlusOutlined />}>
                    新增托盘
                  </Button>
                </Form.Item>
              </Form>

              <Divider>托盘设置</Divider>
              {trayList.length === 0 ? (
                <div style={{ textAlign: 'center', padding: 24, color: '#999' }}>
                  暂无托盘，请点击“新增托盘”按钮添加
                </div>
              ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                  {trayList.map((tray) => (
                    <div key={tray.id} style={{ display: 'flex', alignItems: 'center', gap: 16, padding: 12, border: '1px solid #d9d9d9', borderRadius: 4 }}>
                      <span style={{ fontWeight: 'bold', minWidth: 80 }}>{tray.trayNo}:</span>
                      <Input
                        type="number"
                        placeholder="数量"
                        value={tray.quantity}
                        onChange={(e) => handleTrayQuantityChange(tray.id, e.target.value)}
                        style={{ width: 140 }}
                        min={0}
                      />
                      <DatePicker
                        placeholder="生产日期"
                        value={tray.productionDate}
                        onChange={(date) => handleTrayDateChange(tray.id, date)}
                        style={{ width: 200 }}
                      />
                      <Button type="link" danger onClick={() => handleDeleteTray(tray.id)}>
                        删除
                      </Button>
                    </div>
                  ))}
                </div>
              )}

              <div style={{ marginTop: 24, textAlign: 'right' }}>
                <span style={{ fontSize: 16, marginRight: 16 }}>
                  <strong>已分配数量统计:</strong> {totalAssigned}/{selectedProduct.totalQty}(CS)
                  {isFullyAssigned ? (
                    <span style={{ color: '#52c41a', marginLeft: 8 }}>✓ 已完成分配</span>
                  ) : (
                    <span style={{ color: '#ff4d4f', marginLeft: 8 }}>✗ 未完成分配</span>
                  )}
                </span>
                <Button type="primary" size="large" onClick={handleSave} loading={saving}>
                  保存并完成收货
                </Button>
              </div>
            </Card>
          ) : (
            <Card>
              <div style={{ textAlign: 'center', padding: 48, color: '#999' }}>
                请从左侧选择产品/任务
              </div>
            </Card>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default TrayReceiving;
