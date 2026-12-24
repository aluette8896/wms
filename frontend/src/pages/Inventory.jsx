import { Card, Table, Button, Modal, Form, Input, Select, message } from 'antd';
import { EditOutlined, DeleteOutlined, SearchOutlined, DownloadOutlined } from '@ant-design/icons';
import { useState, useEffect } from 'react';
import api from '../services/api';

const { Option } = Select;

const Inventory = () => {
  const [inventoryList, setInventoryList] = useState([]);
  const [visible, setVisible] = useState(false);
  const [form] = Form.useForm();

  // 筛选
  const [filterForm] = Form.useForm();
  const [warehouseOptions, setWarehouseOptions] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    fetchWarehouses();
    fetchInventoryList();
  }, []);

  const fetchWarehouses = async () => {
    try {
      const res = await api.get('/api/warehouse');
      setWarehouseOptions(res?.data || []);
    } catch {
      setWarehouseOptions([]);
    }
  };

  const fetchInventoryList = async (filters = {}) => {
    setLoading(true);
    try {
      // 目前后端仅发现 with-details 接口；若后端支持条件查询，可在此处改为 params 方式
      const response = await api.get('/api/inventory-batch/with-details', { params: filters });
      setInventoryList(response?.data || []);
    } catch (error) {
      message.error('获取库存列表失败');
      console.error('获取库存列表失败', error);
      setInventoryList([]);
    } finally {
      setLoading(false);
    }
  };

  const columns = [
    {
      title: '批次号',
      dataIndex: 'batchNo',
      key: 'batchNo',
    },
    {
      title: 'SKU编码',
      dataIndex: 'skuCode',
      key: 'skuCode',
    },
    {
      title: '产品名称',
      dataIndex: 'skuName',
      key: 'skuName',
    },
    {
      title: '仓库',
      dataIndex: 'warehouseName',
      key: 'warehouseName',
    },
    {
      title: '总数量',
      dataIndex: 'totalQty',
      key: 'totalQty',
    },
    {
      title: '可用数量',
      dataIndex: 'availableQty',
      key: 'availableQty',
      render: (qty) => (
        <span style={{ color: qty < 10 ? '#cf1322' : '#3f8600' }}>
          {qty}
        </span>
      )
    },
    {
      title: '冻结数量',
      dataIndex: 'frozenQty',
      key: 'frozenQty',
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <span>
          <Button type="link" icon={<EditOutlined />} size="small" onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" danger icon={<DeleteOutlined />} size="small" onClick={() => handleDelete(record.id)}>
            删除
          </Button>
        </span>
      ),
    },
  ];

  const handleEdit = (record) => {
    form.setFieldsValue(record);
    setVisible(true);
  };

  const handleDelete = (id) => {
    Modal.confirm({
      title: '确认删除',
      content: '您确定要删除这条库存记录吗？',
      onOk: async () => {
        try {
          await api.delete(`/api/inventory-batch/${id}`);
          message.success('删除成功');
          handleSearch();
        } catch (error) {
          message.error('删除失败');
          console.error('删除库存记录失败', error);
        }
      }
    });
  };

  const handleSubmit = async (values) => {
    try {
      if (values.id) {
        await api.put('/api/inventory-batch', values);
        message.success('更新成功');
      }
      setVisible(false);
      handleSearch();
    } catch (error) {
      message.error(values.id ? '更新失败' : '创建失败');
      console.error('保存库存记录失败', error);
    }
  };

  const handleSearch = async () => {
    const v = filterForm.getFieldsValue();
    const filters = {
      batchNo: v.batchNo?.trim() || undefined,
      skuName: v.skuName?.trim() || undefined,
      warehouseId: v.warehouseId ?? undefined,
    };
    await fetchInventoryList(filters);
  };

  const handleReset = async () => {
    filterForm.resetFields();
    await fetchInventoryList({});
  };

  const handleExport = async () => {
    try {
      // 使用原始 axios 实例，绕过 api.js 的 response 拦截器，确保能拿到 blob
      const axiosInstance = api?.defaults ? api : null;
      const http = axiosInstance;
      if (!http?.request) {
        message.error('导出失败：HTTP 客户端不可用');
        return;
      }

      const v = filterForm.getFieldsValue();
      const payload = {
        batchNo: v.batchNo?.trim() || undefined,
        skuName: v.skuName?.trim() || undefined,
        warehouseId: v.warehouseId ?? undefined,
      };

      const response = await http.request({
        url: '/api/inventory-summary/export',
        method: 'post',
        data: payload,
        responseType: 'blob'
      });

      const blobData = response?.data;
      const blob = new Blob([blobData], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `inventory_data_${new Date().getTime()}.xlsx`;
      document.body.appendChild(link);
      link.click();

      window.URL.revokeObjectURL(url);
      document.body.removeChild(link);

      message.success('导出成功');
    } catch (error) {
      message.error('导出失败');
      console.error('导出库存数据失败', error);
    }
  };

  return (
    <div>
      <h1>库存管理</h1>

      <Button
        type="primary"
        icon={<DownloadOutlined />}
        onClick={handleExport}
        style={{ marginBottom: 16 }}
      >
        导出库存数据
      </Button>

      <Card style={{ marginBottom: 16 }}>
        <Form
          form={filterForm}
          layout="inline"
          onFinish={handleSearch}
          style={{ display: 'flex', gap: 16, alignItems: 'center', flexWrap: 'wrap' }}
        >
          <Form.Item name="batchNo">
            <Input placeholder="批次号" prefix={<SearchOutlined />} style={{ width: 200 }} allowClear />
          </Form.Item>
          <Form.Item name="skuName">
            <Input placeholder="产品名称" style={{ width: 200 }} allowClear />
          </Form.Item>
          <Form.Item name="warehouseId">
            <Select placeholder="仓库" style={{ width: 200 }} allowClear>
              {warehouseOptions.map(w => (
                <Option key={w.id} value={w.id}>{w.warehouseName || w.name || w.code || w.id}</Option>
              ))}
            </Select>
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
        <Table columns={columns} dataSource={inventoryList} rowKey="id" loading={loading} />
      </Card>

      <Modal
        title="编辑库存记录"
        open={visible}
        onCancel={() => setVisible(false)}
        footer={null}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item name="id" hidden />
          <Form.Item name="batchNo" label="批次号" rules={[{ required: true, message: '请输入批次号' }]}
          >
            <Input disabled />
          </Form.Item>
          <Form.Item name="skuCode" label="SKU编码" rules={[{ required: true, message: '请输入SKU编码' }]}>
            <Input disabled />
          </Form.Item>
          <Form.Item name="prodNameChn" label="产品名称" rules={[{ required: true, message: '请输入产品名称' }]}>
            <Input disabled />
          </Form.Item>
          <Form.Item name="totalQty" label="总数量" rules={[{ required: true, message: '请输入总数量' }]}>
            <Input type="number" />
          </Form.Item>
          <Form.Item name="availableQty" label="可用数量" rules={[{ required: true, message: '请输入可用数量' }]}>
            <Input type="number" />
          </Form.Item>
          <Form.Item name="frozenQty" label="冻结数量" rules={[{ required: true, message: '请输入冻结数量' }]}>
            <Input type="number" />
          </Form.Item>
          <Form.Item style={{ display: 'flex', justifyContent: 'flex-end', gap: 16 }}>
            <Button onClick={() => setVisible(false)}>取消</Button>
            <Button type="primary" htmlType="submit">保存</Button>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Inventory;