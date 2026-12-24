import { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, InputNumber, Select, message, Space, Row, Col, Tag } from 'antd';
import { SearchOutlined, CheckOutlined, CloseOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import api from '../services/api';

const { Option } = Select;

const ReceivingTask = () => {
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [form] = Form.useForm();
  const [currentTask, setCurrentTask] = useState(null);
  const [searchText, setSearchText] = useState('');
  const [statusFilter, setStatusFilter] = useState(null);
  const [warehouseFilter, setWarehouseFilter] = useState(null);
  const [warehouses, setWarehouses] = useState([]);
  const [locations, setLocations] = useState([]);

  useEffect(() => {
    fetchTasks();
    fetchWarehouses();
  }, []);

  const fetchTasks = async () => {
    setLoading(true);
    try {
      // 修正接口路径：前端调用的是 /api/receiving-task，但后端Controller映射的是 /api/inbound-receiving-task
      // 且后端 /api/inbound-receiving-task 对应的GET方法是 /api/inbound-receiving-task (getAll)
      const response = await api.get('/api/inbound-receiving-task');
      console.log('Receiving Tasks Response:', response);
      const list = response?.data;
      if (Array.isArray(list)) {
        setTasks(list);
      } else {
        console.warn('Receiving tasks response data is not an array:', list);
        setTasks([]);
      }
    } catch (error) {
      console.error('获取收货任务列表失败', error);
      // 如果是404或其他错误，尝试给出更具体的提示
      if (error.response) {
        message.error(`获取收货任务列表失败: ${error.response.status} ${error.response.statusText}`);
      } else {
        message.error('获取收货任务列表失败: ' + error.message);
      }
      setTasks([]);
    } finally {
      setLoading(false);
    }
  };

  const fetchWarehouses = async () => {
    try {
      const response = await api.get('/api/warehouse');
      setWarehouses(response.data || []);
    } catch (error) {
      console.error('获取仓库列表失败', error);
      setWarehouses([]);
    }
  };

  const fetchLocations = async (warehouseId) => {
    try {
      const response = await api.get(`/api/warehouse/locations?warehouseId=${warehouseId}`);
      setLocations(response.data || []);
    } catch (error) {
      console.error('获取库位列表失败', error);
      setLocations([]);
    }
  };

  const handleComplete = (task) => {
    setCurrentTask(task);
    form.resetFields();
    form.setFieldsValue({
      inboundOrderId: task.inboundOrderId,
      warehouseId: task.warehouseId,
      productId: task.productId,
      skuCode: task.skuCode,
      plannedQuantity: task.plannedQuantity
    });
    fetchLocations(task.warehouseId);
    setIsModalVisible(true);
  };

  const handleCancel = (task) => {
    Modal.confirm({
      title: '确认撤销',
      content: '您确定要撤销此收货任务吗？',
      onOk: async () => {
        try {
          await api.put(`/api/inbound-receiving-task/cancel/${task.id}`);
          message.success('收货任务已撤销');
          fetchTasks();
        } catch (error) {
          message.error('撤销失败');
        }
      }
    });
  };

  const handleTaskSubmit = async (values) => {
    try {
      // 构造后端需要的参数结构，这里后端 completeReceivingTask 需要 taskId 和 binId
      // 前端传的是 JSON Body: { ..., locationId: ... }
      // 后端 InboundReceivingTaskController.complete 需要适配
      // 注意：后端 complete 接口目前是 @RequestBody InboundReceivingTask task
      // 所以传 binId: values.locationId 即可
      await api.put(`/api/inbound-receiving-task/complete/${currentTask.id}`, {
        binId: values.locationId,
        ...values
      });
      message.success('收货任务已完成');
      setIsModalVisible(false);
      fetchTasks();
    } catch (error) {
      message.error('完成收货失败');
    }
  };

  // 详情 Modal 状态
  const [detailVisible, setDetailVisible] = useState(false);
  const [detailData, setDetailData] = useState(null);

  const handleDetail = (record) => {
    setDetailData(record);
    setDetailVisible(true);
  };

  const filteredTasks = tasks.filter(task => {
    const q = (searchText || '').toLowerCase();
    const matchesSearch = !q ||
      (task.skuCode?.toLowerCase().includes(q) ||
        task.productName?.toLowerCase().includes(q) ||
        task.inboundOrderNo?.toLowerCase().includes(q));

    const matchesStatus = statusFilter === null ? true : task.status === statusFilter;
    const matchesWarehouse = warehouseFilter === null ? true : task.warehouseId === warehouseFilter;

    return matchesSearch && matchesStatus && matchesWarehouse;
  });

  const columns = [
    {
      title: '任务ID',
      dataIndex: 'id',
      key: 'id',
    },
    {
      title: '入库单号',
      dataIndex: 'inboundOrderNo',
      key: 'inboundOrderNo',
    },
    {
      title: '仓库',
      dataIndex: 'warehouseName',
      key: 'warehouseName',
    },
    {
      title: '产品',
      dataIndex: 'productName',
      key: 'productName',
    },
    {
      title: 'SKU',
      dataIndex: 'skuCode',
      key: 'skuCode',
    },
    {
      title: '收货方式',
      dataIndex: 'receivingMethod',
      key: 'receivingMethod',
      render: (method) => {
        const methodMap = {
          'TRAY': '托盘收货',
          'BOX': '箱式收货',
          'PIECE': '件式收货'
        };
        return methodMap[method] || method;
      }
    },
    {
      title: '实际数量',
      dataIndex: 'actualQuantity',
      key: 'actualQuantity',
    },
    {
      title: '计划数量',
      dataIndex: 'plannedQuantity',
      key: 'plannedQuantity',
    },
    {
      title: '总重量',
      dataIndex: 'totalWeight',
      key: 'totalWeight',
      render: (weight) => weight ? `${weight} kg` : '-'
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const statusMap = {
          'CREATED': <Tag color="blue">已创建</Tag>,
          'PENDING': <Tag color="orange">待收货</Tag>,
          'IN_PROGRESS': <Tag color="processing">进行中</Tag>,
          'COMPLETED': <Tag color="green">已完成</Tag>,
          'CANCELLED': <Tag color="red">已作废</Tag>
        };
        return statusMap[status] || status;
      }
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" onClick={() => handleDetail(record)}>
            详情
          </Button>

          {(record.status === 'PENDING' || record.status === 'IN_PROGRESS') && (
            <Button type="primary" size="small" icon={<CheckOutlined />} onClick={() => handleComplete(record)}>
              完成
            </Button>
          )}

          {record.status !== 'COMPLETED' && record.status !== 'CANCELLED' && (
            <Button danger size="small" icon={<CloseOutlined />} onClick={() => handleCancel(record)}>
              撤销
            </Button>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div style={{ padding: 24 }}>
      <div style={{ marginBottom: 16 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
          <h2>收货任务管理</h2>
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
                placeholder="按状态筛选"
                value={statusFilter}
                onChange={setStatusFilter}
                allowClear
                style={{ width: '100%' }}
              >
                <Option value="CREATED">已创建</Option>
                <Option value="PENDING">待收货</Option>
                <Option value="IN_PROGRESS">进行中</Option>
                <Option value="COMPLETED">已完成</Option>
                <Option value="CANCELLED">已作废</Option>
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
              <Button type="primary" onClick={fetchTasks} style={{ width: '100%' }}>
                查询
              </Button>
            </Col>
          </Row>
        </div>
      </div>

      <Table
        columns={columns}
        dataSource={filteredTasks}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 10,
          showSizeChanger: true,
          showTotal: (total) => `共 ${total} 条记录`
        }}
      />

      <Modal
        title="完成收货"
        open={isModalVisible}
        onOk={() => form.submit()}
        onCancel={() => setIsModalVisible(false)}
        okText="确认完成"
        cancelText="取消"
        width={800}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleTaskSubmit}
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="inboundOrderId" label="入库单号" hidden>
                <Input />
              </Form.Item>
              <Form.Item name="warehouseId" label="仓库" rules={[{ required: true, message: '请选择仓库' }]}>
                <Select
                  placeholder="请选择仓库"
                  onChange={(value) => fetchLocations(value)}
                  disabled
                >
                  {warehouses.map(warehouse => (
                    <Option key={warehouse.id} value={warehouse.id}>{warehouse.warehouseName}</Option>
                  ))}
                </Select>
              </Form.Item>
              <Form.Item name="productId" label="产品ID" hidden>
                <Input />
              </Form.Item>
              <Form.Item name="skuCode" label="SKU" rules={[{ required: true, message: '请输入SKU' }]}>
                <Input disabled />
              </Form.Item>
              <Form.Item name="plannedQuantity" label="计划数量" rules={[{ required: true, message: '请输入计划数量' }]}>
                <InputNumber disabled />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="actualQuantity" label="实际数量" rules={[{ required: true, message: '请输入实际数量' }]}>
                <InputNumber min={0} step={1} style={{ width: '100%' }} />
              </Form.Item>
              <Form.Item name="locationId" label="上架库位" rules={[{ required: true, message: '请选择上架库位' }]}>
                <Select placeholder="请选择上架库位" style={{ width: '100%' }}>
                  {locations.map(location => (
                    <Option key={location.id} value={location.id}>{location.binCode}</Option>
                  ))}
                </Select>
              </Form.Item>
              <Form.Item name="remark" label="备注">
                <Input.TextArea rows={3} placeholder="请输入备注信息" />
              </Form.Item>
            </Col>
          </Row>
        </Form>
      </Modal>
    </div>
  );
};

export default ReceivingTask;