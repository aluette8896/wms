import { Card, Table, Button, Modal, Form, Input, DatePicker, Select, message, Upload, Space, Tag, InputNumber } from 'antd';
import { PlusOutlined, SearchOutlined, ReloadOutlined } from '@ant-design/icons';
import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';

const { Option } = Select;
const { RangePicker } = DatePicker;

const Inbound = () => {
  const [inboundList, setInboundList] = useState([]);
  const [visible, setVisible] = useState(false);
  const [detailVisible, setDetailVisible] = useState(false);
  const [currentRecord, setCurrentRecord] = useState(null);
  const [productModalVisible, setProductModalVisible] = useState(false);
  const [productList, setProductList] = useState([]);
  const [form] = Form.useForm();
  const [productForm] = Form.useForm();
  const navigate = useNavigate();

  // 筛选
  const [filtersForm] = Form.useForm();
  const [loading, setLoading] = useState(false);

  // 详情明细
  const [detailItems, setDetailItems] = useState([]);
  const [detailLoading, setDetailLoading] = useState(false);

  // SKU下拉
  const [skuOptions, setSkuOptions] = useState([]);

  useEffect(() => {
    fetchInboundList();
    fetchSkuOptions();
  }, []);

  const fetchSkuOptions = async () => {
    try {
      // 注意：后端映射为 /api/prodSku
      const res = await api.get('/api/prodSku');
      setSkuOptions(res?.data || []);
    } catch {
      setSkuOptions([]);
    }
  };

  const fetchInboundList = async (params = {}) => {
    setLoading(true);
    try {
      const response = await api.get('/api/inbound/list-with-details', { params });
      const data = response?.data || [];
      setInboundList(Array.isArray(data) ? data : []);
    } catch (error) {
      message.error('获取入库单列表失败');
      console.error('获取入库单列表失败', error);
      setInboundList([]);
    } finally {
      setLoading(false);
    }
  };

  const fetchInboundDetailsByInboundId = async (inboundId) => {
    if (!inboundId) {
      setDetailItems([]);
      return;
    }
    setDetailLoading(true);
    try {
      const res = await api.get(`/api/inbound-details/inbound/${inboundId}`);
      const list = res?.data || [];
      setDetailItems(Array.isArray(list) ? list : []);
    } catch {
      setDetailItems([]);
    } finally {
      setDetailLoading(false);
    }
  };

  const statusMap = {
    PENDING: { text: '待收货', color: 'orange' },
    RECEIVING: { text: '收货中', color: 'processing' },
    COMPLETED: { text: '已完成', color: 'green' },
    CANCELED: { text: '已取消', color: 'red' },
  };

  const columns = [
    {
      title: '入库单单号',
      dataIndex: 'inboundNo',
      key: 'inboundNo',
    },
    {
      title: '入库状态',
      dataIndex: 'inboundStatus',
      key: 'inboundStatus',
      render: (status) => {
        const s = statusMap[status];
        return s ? <Tag color={s.color}>{s.text}</Tag> : status;
      }
    },
    {
      title: '仓库',
      dataIndex: 'warehouseName',
      key: 'warehouseName',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" onClick={() => handleDetail(record)}>
            详情
          </Button>
          <Button type="link" size="small" onClick={() => handleTrayReceiving(record)}>
            托盘收货
          </Button>
          <Button type="link" size="small" onClick={() => handlePrint(record)}>
            打印
          </Button>
        </Space>
      ),
    },
  ];

  const handleAdd = () => {
    setCurrentRecord(null);
    setProductList([]);
    form.resetFields();
    setVisible(true);
  };

  const handleDetail = async (record) => {
    setCurrentRecord(record);
    setDetailVisible(true);
    await fetchInboundDetailsByInboundId(record?.id);
  };

  const handleTrayReceiving = (record) => {
    const id = record?.id;
    const inboundNo = record?.inboundNo;
    const search = new URLSearchParams();
    if (id != null) search.set('inboundId', String(id));
    if (inboundNo) search.set('inboundNo', String(inboundNo));
    navigate(`/tray-receiving?${search.toString()}`);
  };

  const handlePrint = () => {
    message.info('打印功能待实现');
  };

  const handleAddProduct = () => {
    productForm.resetFields();
    setProductModalVisible(true);
  };

  const handleProductSubmit = (values) => {
    const sku = skuOptions.find(s => s.id === values.skuId);
    const newProduct = {
      ...values,
      index: productList.length + 1,
      skuCode: sku?.skuCode,
      prodNameEn: sku?.prodNameEng,
      prodNameCn: sku?.prodNameChn,
    };
    setProductList([...productList, newProduct]);
    setProductModalVisible(false);
    message.success('产品添加成功');
  };

  const handleDeleteProduct = (index) => {
    const newProductList = productList.filter((_, i) => i !== index);
    setProductList(newProductList);
    message.success('产品删除成功');
  };

  const normalizeAttachmentUrls = (uploadValue) => {
    // 本项目暂无真正上传接口，这里先兼容 Upload 组件返回的 fileList
    // 使用 name/uid 作为占位 URL（后端只校验非空）；后续接入真实上传后改为返回真实 URL
    // 如果 uploadValue 本身是数组，直接处理
    if (Array.isArray(uploadValue)) {
      return uploadValue.map(f => f.url || f.response?.url || f.name).filter(Boolean).join(',');
    }
    // 如果是 Upload 组件的标准事件对象
    const fileList = uploadValue?.fileList || [];
    const urls = fileList
      .map(f => f.url || f.response?.url || f.name)
      .filter(Boolean);
    return urls.join(',');
  };

  const handleSubmit = async (values) => {
    try {
      if (values.id) {
        await api.put('/api/inbound', {
          id: values.id,
          warehouseId: values.warehouseId,
          remark: values.remark,
        });
        message.success('更新成功');
      } else {
        if (!productList.length) {
          message.error('入库单中包含的产品不能为空');
          return;
        }

        // 确保所有数字类型字段被正确转换
        const formattedDetails = productList.map(p => ({
          skuId: p.skuId,
          batchNo: p.batchNo,
          productionDate: p.productionDate?.toDate?.() || undefined,
          storageUnit: p.storageUnit,
          toReceivedQty: Number(p.quantity) || 0, // 确保是数字
          palletCount: Number(p.palletCount) || 0, // 确保是数字
          remark: p.remark,
        }));

        const payload = {
          warehouseId: values.warehouseId,
          supplierId: values.supplierId,
          inboundType: values.inboundType || 'PURCHASE',
          inboundDate: values.estimatedArrivalTime?.toDate?.() || undefined,
          remark: values.remark,
          attachmentUrls: normalizeAttachmentUrls(values.attachment),
          supplierCode: values.supplierCode,
          supplierContact: values.supplierContact,
          details: formattedDetails,
        };

        console.log('Creating Inbound Payload:', payload); // 调试日志
        await api.post('/api/inbound', payload);
        message.success('创建成功');
      }
      setVisible(false);
      fetchInboundList();
    } catch (error) {
      message.error(values.id ? '更新失败' : '创建失败');
      console.error('保存入库单失败', error);
    }
  };

  const handleSearch = async () => {
    const v = filtersForm.getFieldsValue();
    const [start, end] = v.createTimeRange || [];
    const params = {
      inboundNo: v.inboundNo?.trim() || undefined,
      // 后端 list-with-details 目前未提供 supplierName 条件，这里先保留字段，后续若后端支持即可直接生效
      supplierName: v.supplierName?.trim() || undefined,
      inboundStatus: v.inboundStatus || undefined,
      startTime: start ? start.toISOString?.() : undefined,
      endTime: end ? end.toISOString?.() : undefined,
    };
    await fetchInboundList(params);
  };

  const handleReset = async () => {
    filtersForm.resetFields();
    await fetchInboundList({});
  };

  return (
    <div>
      <h1>入库管理</h1>

      <Space style={{ marginBottom: 16 }}>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          新建入库单
        </Button>
        <Button icon={<ReloadOutlined />} onClick={() => fetchInboundList()}>
          刷新
        </Button>
      </Space>

      <Card style={{ marginBottom: 16 }}>
        <Form
          form={filtersForm}
          layout="inline"
          onFinish={handleSearch}
          style={{ display: 'flex', gap: 16, alignItems: 'center', flexWrap: 'wrap' }}
        >
          <Form.Item name="inboundNo">
            <Input placeholder="入库单号" prefix={<SearchOutlined />} style={{ width: 200 }} allowClear />
          </Form.Item>
          <Form.Item name="supplierName">
            <Input placeholder="供应商名称" style={{ width: 200 }} allowClear />
          </Form.Item>
          <Form.Item name="inboundStatus">
            <Select placeholder="入库状态" style={{ width: 160 }} allowClear>
              <Option value="PENDING">待收货</Option>
              <Option value="RECEIVING">收货中</Option>
              <Option value="COMPLETED">已完成</Option>
              <Option value="CANCELED">已取消</Option>
            </Select>
          </Form.Item>
          <Form.Item name="createTimeRange">
            <RangePicker style={{ width: 320 }} />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit">查询</Button>
          </Form.Item>
          <Form.Item>
            <Button onClick={handleReset}>重置</Button>
          </Form.Item>
        </Form>
      </Card>

      <Card>
        <Table columns={columns} dataSource={inboundList} rowKey="id" scroll={{ x: 'max-content' }} loading={loading} />
      </Card>

      <Modal
        title={form.getFieldValue('id') ? '编辑入库单' : '新建入库单'}
        open={visible}
        onCancel={() => setVisible(false)}
        footer={null}
        width={1000}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item name="id" hidden />

          <div style={{ marginBottom: 24, padding: 16, border: '1px solid #f0f0f0', borderRadius: 8 }}>
            <h3 style={{ marginBottom: 16 }}>供应商信息</h3>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 16 }}>
              <Form.Item name="supplierId" label="供应商" rules={[{ required: true, message: '请选择供应商' }]}>
                <Select placeholder="请选择供应商">
                  <Option value={1}>供应商A（占位）</Option>
                  <Option value={2}>供应商B（占位）</Option>
                  <Option value={3}>供应商C（占位）</Option>
                </Select>
              </Form.Item>
              <Form.Item name="supplierPhone" label="电话">
                <Input placeholder="供应商电话" disabled />
              </Form.Item>
              <Form.Item name="supplierCode" label="供应商编码">
                <Input placeholder="供应商编码" />
              </Form.Item>
              <Form.Item name="supplierContact" label="联系人">
                <Input placeholder="供应商联系人" />
              </Form.Item>
            </div>
          </div>

          <div style={{ marginBottom: 24, padding: 16, border: '1px solid #f0f0f0', borderRadius: 8 }}>
            <h3 style={{ marginBottom: 16 }}>基本信息</h3>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: 16 }}>
              <Form.Item name="warehouseId" label="仓库" rules={[{ required: true, message: '请选择仓库' }]}>
                <Select placeholder="请选择仓库">
                  <Option value={1}>主仓库（占位）</Option>
                  <Option value={2}>备用仓库（占位）</Option>
                </Select>
              </Form.Item>
              <Form.Item name="estimatedArrivalTime" label="预计到达日期" rules={[{ required: true, message: '请选择预计到达日期' }]}>
                <DatePicker style={{ width: '100%' }} />
              </Form.Item>
              <Form.Item name="inboundType" label="入库类型" rules={[{ required: true, message: '请选择入库类型' }]}>
                <Select placeholder="请选择入库类型">
                  <Option value="PURCHASE">采购入库</Option>
                  <Option value="RETURN">退货入库</Option>
                  <Option value="TRANSFER">调拨入库</Option>
                </Select>
              </Form.Item>
              <Form.Item name="remark" label="备注">
                <Input.TextArea rows={4} placeholder="请输入备注信息" />
              </Form.Item>
              <Form.Item
                name="attachment"
                label="追加附件"
                valuePropName="fileList"
                getValueFromEvent={(e) => {
                  if (Array.isArray(e)) {
                    return e;
                  }
                  return e && e.fileList;
                }}
                rules={[{ required: true, message: '请上传附件' }]}
              >
                <Upload beforeUpload={() => false} multiple>
                  <Button>点击选择文件</Button>
                </Upload>
              </Form.Item>
            </div>
          </div>

          <div style={{ marginBottom: 24, padding: 16, border: '1px solid #f0f0f0', borderRadius: 8 }}>
            <h3 style={{ marginBottom: 16, display: 'flex', justifyContent: 'space-between' }}>
              <span>产品添加</span>
              <Button type="primary" size="small" onClick={handleAddProduct}>添加产品</Button>
            </h3>
            <Table
              columns={[
                { title: '序号', dataIndex: 'index', key: 'index' },
                { title: 'SKU', dataIndex: 'skuCode', key: 'skuCode' },
                { title: '产品名称(英)', dataIndex: 'prodNameEn', key: 'prodNameEn' },
                { title: '产品名称(中)', dataIndex: 'prodNameCn', key: 'prodNameCn' },
                { title: '数量', dataIndex: 'quantity', key: 'quantity' },
                { title: '单位', dataIndex: 'storageUnit', key: 'storageUnit' },
                { title: '批号', dataIndex: 'batchNo', key: 'batchNo' },
                {
                  title: '生产日期',
                  dataIndex: 'productionDate',
                  key: 'productionDate',
                  render: (v) => (v?.format ? v.format('YYYY-MM-DD') : v ? String(v).slice(0, 10) : '-'),
                },
                {
                  title: '操作',
                  key: 'action',
                  render: (_, __, index) => (
                    <Button type="link" danger size="small" onClick={() => handleDeleteProduct(index)}>
                      删除
                    </Button>
                  )
                },
              ]}
              dataSource={productList}
              rowKey={(r) => String(r.index)}
              pagination={false}
            />
          </div>

          <Form.Item style={{ display: 'flex', justifyContent: 'flex-end', gap: 16 }}>
            <Button onClick={() => setVisible(false)}>取消</Button>
            <Button type="primary" htmlType="submit">保存</Button>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="添加产品"
        open={productModalVisible}
        onCancel={() => setProductModalVisible(false)}
        footer={null}
        width={600}
      >
        <Form
          form={productForm}
          layout="vertical"
          onFinish={handleProductSubmit}
        >
          <Form.Item name="skuId" label="SKU" rules={[{ required: true, message: '请选择SKU' }]}>
            <Select
              placeholder="请选择SKU"
              showSearch
              optionFilterProp="label"
              options={skuOptions.map(s => ({
                value: s.id,
                label: `${s.skuCode || s.id} | ${s.prodNameEng || ''} | ${s.prodNameChn || ''}`,
              }))}
            />
          </Form.Item>
          <Form.Item name="quantity" label="计划收货数量(toReceivedQty)" rules={[{ required: true, message: '请输入数量' }]}>
            <InputNumber min={0} step={1} precision={0} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="storageUnit" label="库存单位" rules={[{ required: true, message: '请输入库存单位' }]}>
            <Input placeholder="例如 CS" />
          </Form.Item>
          <Form.Item name="batchNo" label="批号" rules={[{ required: true, message: '请输入批号' }]}>
            <Input placeholder="请输入批号" />
          </Form.Item>
          <Form.Item name="productionDate" label="生产日期" rules={[{ required: true, message: '请选择生产日期' }]}>
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="palletCount" label="托盘数">
            <InputNumber min={0} step={1} precision={0} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="remark" label="备注">
            <Input.TextArea rows={2} placeholder="选填" />
          </Form.Item>
          <Form.Item style={{ display: 'flex', justifyContent: 'flex-end', gap: 16 }}>
            <Button onClick={() => setProductModalVisible(false)}>取消</Button>
            <Button type="primary" htmlType="submit">确定</Button>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="入库单详情"
        open={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={null}
        width={1000}
      >
        {currentRecord && (
          <div>
            <div style={{ marginBottom: 16 }}>
              <Space>
                <div><strong>入库单号：</strong>{currentRecord.inboundNo}</div>
                <div><strong>状态：</strong>{statusMap[currentRecord.inboundStatus]?.text || currentRecord.inboundStatus}</div>
                <div><strong>仓库：</strong>{currentRecord.warehouseName || '-'}</div>
              </Space>
            </div>

            <Table
              columns={[
                { title: 'SKU ID', dataIndex: 'skuId', key: 'skuId' },
                { title: '批号', dataIndex: 'batchNo', key: 'batchNo' },
                {
                  title: '生产日期',
                  dataIndex: 'productionDate',
                  key: 'productionDate',
                  render: (v) => (v ? String(v).slice(0, 10) : '-'),
                },
                {
                  title: '计划收货数量',
                  dataIndex: 'toReceivedQty',
                  key: 'toReceivedQty',
                },
                {
                  title: '已收货数量',
                  dataIndex: 'receivedQty',
                  key: 'receivedQty',
                },
                { title: '单位', dataIndex: 'storageUnit', key: 'storageUnit', render: (v) => v || '-' },
                { title: '托盘数', dataIndex: 'palletCount', key: 'palletCount', render: (v) => v ?? '-' },
                { title: '备注', dataIndex: 'remark', key: 'remark', render: (v) => v || '-' },
              ]}
              dataSource={detailItems}
              rowKey={(r) => String(r.id ?? `${r.skuId}-${r.batchNo}`)}
              loading={detailLoading}
              pagination={false}
            />
          </div>
        )}
      </Modal>
    </div>
  );
};

export default Inbound;