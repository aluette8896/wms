import { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, InputNumber, Select, message, Space, Row, Col, Tag, Alert } from 'antd';
import { SearchOutlined, CheckOutlined, CloseOutlined, ReloadOutlined, RocketOutlined } from '@ant-design/icons';
import api from '../services/api';
import { useSearchParams } from 'react-router-dom';

const { Option } = Select;

const PickingTask = () => {
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [form] = Form.useForm();
  const [currentTask, setCurrentTask] = useState(null);
  const [searchText, setSearchText] = useState('');
  const [statusFilter, setStatusFilter] = useState(null);
  const [warehouseFilter, setWarehouseFilter] = useState(null);
  const [warehouses, setWarehouses] = useState([]);

  const [searchParams] = useSearchParams();
  const outboundId = searchParams.get('outboundId');
  const outboundNo = searchParams.get('outboundNo');

  useEffect(() => {
    fetchWarehouses();
  }, []);

  useEffect(() => {
    // 带 outboundId 进入时优先按出库单加载
    fetchTasks();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [outboundId]);

  const fetchTasks = async () => {
    setLoading(true);
    try {
      if (outboundId) {
        const res = await api.get(`/api/outbound-picking-task/outbound/${outboundId}`);
        setTasks(res?.data || []);
      } else {
        const res = await api.get('/api/outbound-picking-task');
        setTasks(res?.data || []);
      }
    } catch (error) {
      message.error('获取拣货任务列表失败');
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

  const handleGenerateTasks = async () => {
    if (!outboundId) {
      message.warning('缺少 outboundId，无法生成拣货任务');
      return;
    }
    try {
      await api.post(`/api/outbound/generatePickingTask/${outboundId}`);
      message.success('已生成拣货任务');
      fetchTasks();
    } catch {
      message.error('生成拣货任务失败');
    }
  };

  const handleComplete = (task) => {
    setCurrentTask(task);
    form.resetFields();
    form.setFieldsValue({
      plannedQuantity: task.plannedQuantity,
      actualQuantity: task.actualQuantity ?? task.plannedQuantity,
      remark: ''
    });
    setIsModalVisible(true);
  };

  const handleCancel = (task) => {
    Modal.confirm({
      title: '确认作废',
      content: '您确定要作废此拣货任务吗？',
      okText: '作废',
      okButtonProps: { danger: true },
      cancelText: '取消',
      onOk: async () => {
        try {
          await api.post(`/api/outbound-picking-task/cancel/${task.id}`);
          message.success('拣货任务已作废');
          fetchTasks();
        } catch (error) {
          message.error('作废失败');
        }
      }
    });
  };

  const handleTaskSubmit = async (values) => {
    try {
      // 目前后端完成接口不接收 body，仅按 taskId 完成
      await api.post(`/api/outbound/completePickingTask/${currentTask.id}`);
      message.success('拣货任务已完成');
      setIsModalVisible(false);
      fetchTasks();
    } catch (error) {
      message.error('完成拣货失败');
    }
  };

  const filteredTasks = tasks.filter(task => {
    const q = (searchText || '').toLowerCase();
    const matchesSearch = !q ||
      (String(task.id || '').includes(q) ||
        task.outboundNo?.toLowerCase().includes(q) ||
        task.skuCode?.toLowerCase().includes(q) ||
        task.prodNameEng?.toLowerCase().includes(q) ||
        task.prodNameChn?.toLowerCase().includes(q));

    // 后端 status 字段可能为 Boolean 或数值，这里尽量兼容
    const statusVal = task.taskStatus ?? task.status;
    const matchesStatus = statusFilter === null ? true : String(statusVal) === String(statusFilter);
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
      title: '出库单号',
      dataIndex: 'outboundNo',
      key: 'outboundNo',
      render: (v) => v || '-',
    },
    {
      title: '仓库',
      dataIndex: 'warehouseName',
      key: 'warehouseName',
      render: (v) => v || '-',
    },
    {
      title: 'SKU',
      dataIndex: 'skuCode',
      key: 'skuCode',
      render: (v) => v || '-',
    },
    {
      title: '产品名称(英)',
      dataIndex: 'prodNameEng',
      key: 'prodNameEng',
      render: (v) => v || '-',
    },
    {
      title: '产品名称(中)',
      dataIndex: 'prodNameChn',
      key: 'prodNameChn',
      render: (v) => v || '-',
    },
    {
      title: '计划数量',
      dataIndex: 'plannedQuantity',
      key: 'plannedQuantity',
      render: (v) => v ?? '-',
    },
    {
      title: '实际数量',
      dataIndex: 'actualQuantity',
      key: 'actualQuantity',
      render: (v) => v ?? '-',
    },
    {
      title: '任务状态',
      dataIndex: 'taskStatus',
      key: 'taskStatus',
      render: (status) => {
        // 尝试映射：Boolean/0/1/status 字符串
        if (status === true || status === 1 || status === '1' || status === 'true') return <Tag color="green">已完成</Tag>;
        if (status === false || status === 0 || status === '0' || status === 'false') return <Tag color="orange">待拣货</Tag>;
        return status ? <Tag>{String(status)}</Tag> : <Tag color="orange">待拣货</Tag>;
      }
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          {(record.taskStatus === false || record.taskStatus === 0 || record.taskStatus === '0' || record.taskStatus === 'false' || record.taskStatus == null) && (
            <Button type="primary" size="small" icon={<CheckOutlined />} onClick={() => handleComplete(record)}>
              完成
            </Button>
          )}

          <Button danger size="small" icon={<CloseOutlined />} onClick={() => handleCancel(record)}>
            作废
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div style={{ padding: 24 }}>
      <div style={{ marginBottom: 16 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
          <h2>拣货任务管理</h2>
          <Space>
            <Button icon={<ReloadOutlined />} onClick={fetchTasks}>
              刷新
            </Button>
            {outboundId && (
              <Button type="primary" icon={<RocketOutlined />} onClick={handleGenerateTasks}>
                生成拣货任务
              </Button>
            )}
          </Space>
        </div>

        {outboundId && (
          <Alert
            type="info"
            showIcon
            style={{ marginBottom: 12 }}
            message="当前为按出库单查看拣货任务"
            description={`出库单：${outboundNo || '-'}（ID: ${outboundId}）`}
          />
        )}

        <div style={{ padding: 16, backgroundColor: '#f5f5f5', borderRadius: 8 }}>
          <Row gutter={[16, 16]}>
            <Col span={6}>
              <Input
                placeholder="搜索任务ID/出库单号/SKU/产品名"
                prefix={<SearchOutlined />}
                value={searchText}
                onChange={(e) => setSearchText(e.target.value)}
                style={{ width: '100%' }}
                allowClear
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
                <Option value={'0'}>待拣货</Option>
                <Option value={'1'}>已完成</Option>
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
        title="完成拣货"
        open={isModalVisible}
        onOk={() => form.submit()}
        onCancel={() => setIsModalVisible(false)}
        okText="确认完成"
        cancelText="取消"
        width={640}
      >
        <Alert
          type="warning"
          showIcon
          style={{ marginBottom: 12 }}
          message="当前后端完成拣货接口不接收参数"
          description="确认完成会直接调用 /api/outbound/completePickingTask/{taskId}。若后端后续需要填写实际数量/库位，再补齐表单与接口。"
        />
        <Form
          form={form}
          layout="vertical"
          onFinish={handleTaskSubmit}
        >
          <Form.Item name="plannedQuantity" label="计划数量">
            <InputNumber disabled style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="actualQuantity" label="实际数量">
            <InputNumber min={0} step={1} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="remark" label="备注">
            <Input.TextArea rows={3} placeholder="请输入备注信息" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default PickingTask;