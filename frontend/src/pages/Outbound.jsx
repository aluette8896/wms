import { Card, Table, Button, Modal, Form, Input, DatePicker, Select, message } from 'antd';
import { PlusOutlined, SearchOutlined } from '@ant-design/icons';
import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';

const { Option } = Select;
const { RangePicker } = DatePicker;

const Outbound = () => {
  const [outboundList, setOutboundList] = useState([]);
  const [visible, setVisible] = useState(false);
  const [form] = Form.useForm();
  const navigate = useNavigate();

  // 筛选
  const [filtersForm] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [customers, setCustomers] = useState([]);
  const [warehouses, setWarehouses] = useState([]);

  useEffect(() => {
    fetchOutboundList();
    fetchCustomers();
    fetchWarehouses();
  }, []);

  const fetchCustomers = async () => {
    try {
      const response = await api.get('/api/customer/list');
      setCustomers(response?.data || []);
    } catch (error) {
      console.error('获取客户列表失败', error);
    }
  };

  const fetchWarehouses = async () => {
    try {
      const response = await api.get('/api/warehouse/list');
      setWarehouses(response?.data || []);
    } catch (error) {
      console.error('获取仓库列表失败', error);
    }
  };

  const fetchOutboundList = async (params = {}) => {
    setLoading(true);
    try {
      const response = await api.get('/api/outbound/list-with-details', { params });
      const data = response?.data || [];
      setOutboundList(Array.isArray(data) ? data : []);
    } catch (error) {
      message.error('获取出库单列表失败');
      console.error('获取出库单列表失败', error);
      setOutboundList([]);
    } finally {
      setLoading(false);
    }
  };

  const columns = [
    {
      title: '出货日期',
      dataIndex: 'outboundDate',
      key: 'outboundDate',
    },
    {
      title: '出库单号',
      dataIndex: 'outboundNo',
      key: 'outboundNo',
    },
    {
      title: '出库单状态',
      dataIndex: 'outboundStatus',
      key: 'outboundStatus',
      render: (status) => {
        const statusMap = {
          'PENDING': '待处理',
          'CONFIRMED': '已确认',
          'CANCELED': '已取消',
          'COMPLETED': '出库完成'
        };
        const label = statusMap[status] || status;
        return status === 'COMPLETED' ? (
          <span style={{ color: '#52c41a', fontWeight: 'bold' }}>{label}</span>
        ) : (
          <span>{label}</span>
        );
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
        <span>
          <Button type="link" size="small" onClick={() => handleDetail(record)}>
            详情
          </Button>
          <Button type="link" size="small" onClick={() => handleCreatePickingTask(record)}>
            创建拣货任务
          </Button>
          <Button type="link" size="small" onClick={() => handlePrint(record)}>
            打印
          </Button>
        </span>
      ),
    },
  ];

  const handleAdd = () => {
    form.resetFields();
    setVisible(true);
  };

  const handleDetail = (record) => {
    message.info('查看详情功能待实现');
  };

  const handleCreatePickingTask = (record) => {
    const id = record?.id;
    const outboundNo = record?.outboundNo;
    const search = new URLSearchParams();
    if (id != null) search.set('outboundId', String(id));
    if (outboundNo) search.set('outboundNo', String(outboundNo));
    navigate(`/picking-task?${search.toString()}`);
  };

  const handlePrint = (record) => {
    message.info('打印功能待实现');
  };

  const handleSubmit = async (values) => {
    try {
      // 构造提交数据
      const submitData = {
        ...values,
        outboundType: '销售出库', // 默认类型
        // 如果有其他字段需要处理
      };

      // 填充冗余字段
      const selectedCustomer = customers.find(c => c.id === values.customerId);
      if (selectedCustomer) {
        submitData.customerName = selectedCustomer.name;
        submitData.customerPhone = selectedCustomer.phone;
      }

      const selectedWarehouse = warehouses.find(w => w.id === values.warehouseId);
      if (selectedWarehouse) {
        // submitData.warehouseName = selectedWarehouse.warehouseName; // 如果DTO需要
      }

      if (values.id) {
        // 更新
        await api.put('/api/outbound', submitData);
        message.success('更新成功');
      } else {
        // 创建
        await api.post('/api/outbound', submitData);
        message.success('创建成功');
      }
      setVisible(false);
      fetchOutboundList();
    } catch (error) {
      message.error(values.id ? '更新失败' : '创建失败');
      console.error('保存出库单失败', error);
    }
  };

  const handleSearch = async () => {
    const v = filtersForm.getFieldsValue();
    const [start, end] = v.dateRange || [];
    const params = {
      outboundNo: v.outboundNo?.trim() || undefined,
      outboundStatus: v.outboundStatus || undefined,
      outboundDate: v.outboundDate ? v.outboundDate.format?.('YYYY-MM-DD') : undefined,
      startTime: start ? start.toISOString?.() : undefined,
      endTime: end ? end.toISOString?.() : undefined,
    };
    await fetchOutboundList(params);
  };

  const handleReset = async () => {
    filtersForm.resetFields();
    await fetchOutboundList({});
  };

  return (
    <div>
      <h1>出库管理</h1>

      <Button
        type="primary"
        icon={<PlusOutlined />}
        onClick={handleAdd}
        style={{ marginBottom: 16 }}
      >
        新建出库单
      </Button>

      <Card style={{ marginBottom: 16 }}>
        <Form
          form={filtersForm}
          layout="inline"
          onFinish={handleSearch}
          style={{ display: 'flex', gap: 16, alignItems: 'center', flexWrap: 'wrap' }}
        >
          <Form.Item name="outboundNo">
            <Input placeholder="出库单号" prefix={<SearchOutlined />} style={{ width: 220 }} allowClear />
          </Form.Item>
          <Form.Item name="outboundStatus">
            <Select placeholder="出库状态" style={{ width: 180 }} allowClear>
              <Option value="PENDING">待处理</Option>
              <Option value="CONFIRMED">已确认</Option>
              <Option value="CANCELED">已取消</Option>
              <Option value="COMPLETED">出库完成</Option>
            </Select>
          </Form.Item>
          <Form.Item name="outboundDate">
            <DatePicker placeholder="出货日期" style={{ width: 180 }} />
          </Form.Item>
          <Form.Item name="dateRange">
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
        <Table columns={columns} dataSource={outboundList} rowKey="id" loading={loading} />
      </Card>

      <Modal
        title="新建出库单"
        open={visible}
        onCancel={() => setVisible(false)}
        footer={null}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <div style={{ marginBottom: 24, padding: 16, border: '1px solid #f0f0f0', borderRadius: 8 }}>
            <h3 style={{ marginBottom: 16 }}>客户信息</h3>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 16 }}>
              <Form.Item name="customerId" label="客户" rules={[{ required: true, message: '请选择客户' }]}>
                <Select
                  placeholder="请选择客户"
                  showSearch
                  filterOption={(input, option) =>
                    (option?.children ?? '').toLowerCase().includes(input.toLowerCase())
                  }
                >
                  {customers.map(customer => (
                    <Option key={customer.id} value={customer.id}>{customer.name}</Option>
                  ))}
                </Select>
              </Form.Item>
              <Form.Item name="addressId" label="地址">
                <Select placeholder="请选择地址">
                  <Option value={1}>地址A</Option>
                  <Option value={2}>地址B</Option>
                  <Option value={3}>地址C</Option>
                </Select>
              </Form.Item>
              <Form.Item name="contactId" label="联系人">
                <Select placeholder="请选择联系人">
                  <Option value={1}>联系人A</Option>
                  <Option value={2}>联系人B</Option>
                  <Option value={3}>联系人C</Option>
                </Select>
              </Form.Item>
              <Form.Item name="customerLevel" label="客户等级">
                <Input placeholder="客户等级" disabled />
              </Form.Item>
              <Form.Item name="customerNo" label="客户编号">
                <Input placeholder="客户编号" disabled />
              </Form.Item>
              <Form.Item name="companyGroup" label="公司组">
                <Input placeholder="公司组" disabled />
              </Form.Item>
              <Form.Item name="email" label="邮箱">
                <Input placeholder="邮箱" disabled />
              </Form.Item>
            </div>
          </div>

          <div style={{ marginBottom: 24, padding: 16, border: '1px solid #f0f0f0', borderRadius: 8 }}>
            <h3 style={{ marginBottom: 16 }}>基本信息</h3>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 16 }}>
              <Form.Item name="warehouseId" label="仓库" rules={[{ required: true, message: '请选择仓库' }]}>
                <Select placeholder="请选择仓库">
                  {warehouses.map(warehouse => (
                    <Option key={warehouse.id} value={warehouse.id}>{warehouse.warehouseName}</Option>
                  ))}
                </Select>
              </Form.Item>
              <Form.Item name="outboundDate" label="出货日期" rules={[{ required: true, message: '请选择出货日期' }]}>
                <DatePicker style={{ width: '100%' }} placeholder="请选择出货日期" />
              </Form.Item>
              <Form.Item name="remark" label="备注">
                <Input placeholder="请输入备注" />
              </Form.Item>
            </div>
          </div>
          <Form.Item style={{ display: 'flex', justifyContent: 'flex-end', gap: 16 }}>
            <Button onClick={() => setVisible(false)}>取消</Button>
            <Button type="primary" htmlType="submit">保存</Button>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Outbound;