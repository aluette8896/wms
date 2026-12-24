import { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, Select, message, Space, Row, Col, Tag, Switch } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined } from '@ant-design/icons';
import api from '../services/api';

const { Option } = Select;

const ProductTag = () => {
  const [tags, setTags] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [form] = Form.useForm();
  const [editingTag, setEditingTag] = useState(null);
  const [searchText, setSearchText] = useState('');

  useEffect(() => {
    fetchTags();
    fetchProducts();
  }, []);

  const fetchTags = async () => {
    setLoading(true);
    try {
      const response = await api.get('/api/prodTag/withProduct');
      setTags(response.data || []);
    } catch (error) {
      message.error('获取标签列表失败');
      setTags([]);
    } finally {
      setLoading(false);
    }
  };

  const fetchProducts = async () => {
    try {
      const response = await api.get('/api/prodSku/list');
      setProducts(response.data || []);
    } catch (error) {
      console.error('获取产品列表失败', error);
      setProducts([]);
    }
  };

  const handleAdd = () => {
    setEditingTag(null);
    form.resetFields();
    form.setFieldsValue({ enableInventoryWarning: false });
    setIsModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingTag(record);
    form.setFieldsValue({
      ...record,
      enableInventoryWarning: record.enableInventoryWarning === true || record.enableInventoryWarning === 1 || record.enableInventoryWarning === '1' || record.enableInventoryWarning === 'true'
    });
    setIsModalVisible(true);
  };

  const handleDelete = (record) => {
    Modal.confirm({
      title: '确认删除',
      content: '您确定要删除此标签吗？',
      onOk: async () => {
        try {
          const res = await api.delete(`/api/prodTag/${record.id}`);
          if (res?.code !== 200 || !res?.data) {
            throw new Error(res?.message || '删除失败');
          }
          message.success('删除成功');
          fetchTags();
        } catch (error) {
          try {
            const res = await api.get(`/api/prodTag/delete/${record.id}`);
            if (res?.code !== 200 || !res?.data) {
              throw new Error(res?.message || '删除失败');
            }
            message.success('删除成功');
            fetchTags();
          } catch (fallbackError) {
            message.error(fallbackError?.message || error?.message || '删除失败');
          }
        }
      }
    });
  };

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      const payload = {
        id: editingTag?.id,
        tagName: values.tagName,
        productId: values.productId,
        enableInventoryWarning: values.enableInventoryWarning,
      };
      if (editingTag) {
        await api.put('/api/prodTag/withProduct', payload);
        message.success('更新成功');
      } else {
        await api.post('/api/prodTag/withProduct', payload);
        message.success('创建成功');
      }
      setIsModalVisible(false);
      fetchTags();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleCancel = () => {
    setIsModalVisible(false);
  };

  const filteredTags = tags.filter(tag =>
    (tag.tagName || '').toLowerCase().includes(searchText.toLowerCase())
  );

  const columns = [
    {
      title: '产品标签',
      dataIndex: 'tagName',
      key: 'tagName',
      render: (text) => <Tag color="blue">{text}</Tag>
    },
    {
      title: '产品（产品详细信息）',
      dataIndex: 'productId',
      key: 'productId',
      render: (productId, record) => {
        const p = products.find(x => String(x.id) === String(productId)) || record.product;
        if (!p) return '-';
        const nameChn = p.prodNameChn || p.productNameChn || p.nameChn;
        const nameEn = p.prodNameEn || p.productNameEn || p.nameEn;
        const sku = p.skuCode || p.sku;
        return `${sku || ''} ${nameChn || ''} ${nameEn ? `(${nameEn})` : ''}`.trim() || '-';
      }
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" size="small" danger icon={<DeleteOutlined />} onClick={() => handleDelete(record)}>
            删除
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div style={{ padding: 24 }}>
      <div style={{ marginBottom: 16, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <Space>
            <Input
              placeholder="搜索标签名称"
              prefix={<SearchOutlined />}
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              onPressEnter={async () => {
                if (!searchText) {
                  fetchTags();
                  return;
                }
                setLoading(true);
                try {
                  const response = await api.post('/api/prodTag/searchWithProduct', { tagName: searchText });
                  setTags(response.data || []);
                } catch (error) {
                  message.error('查询失败');
                } finally {
                  setLoading(false);
                }
              }}
              style={{ width: 300 }}
            />
            <Button
              onClick={async () => {
                if (!searchText) {
                  fetchTags();
                  return;
                }
                setLoading(true);
                try {
                  const response = await api.post('/api/prodTag/searchWithProduct', { tagName: searchText });
                  setTags(response.data || []);
                } catch (error) {
                  message.error('查询失败');
                } finally {
                  setLoading(false);
                }
              }}
            >
              查询
            </Button>
          </Space>
        </div>
        <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
          新建标签
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={filteredTags}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 10,
          showSizeChanger: true,
          showTotal: (total) => `共 ${total} 条记录`
        }}
      />

      <Modal
        title={editingTag ? '编辑标签' : '新建标签'}
        open={isModalVisible}
        onOk={handleOk}
        onCancel={handleCancel}
        width={600}
        okText="保存"
        cancelText="取消"
      >
        <Form
          form={form}
          layout="vertical"
          initialValues={{
            enableInventoryWarning: false
          }}
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="tagName" label="产品标签" rules={[{ required: true, message: '请输入标签名称' }]}>
                <Input placeholder="请输入标签名称" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="productId" label="产品">
                <Select placeholder="请选择产品" style={{ width: '100%' }} allowClear>
                  {products.map(product => (
                    <Option key={product.id} value={product.id}>
                      {(product.skuCode || product.sku || '-') + ' - ' + (product.prodNameChn || product.productNameChn || '-') + (product.prodNameEn || product.productNameEn ? ` (${product.prodNameEn || product.productNameEn})` : '')}
                    </Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
          </Row>

          <Form.Item name="enableInventoryWarning" label="启用库存预警" valuePropName="checked">
            <Switch checkedChildren="启用" unCheckedChildren="关闭" />
          </Form.Item>

        </Form>
      </Modal>
    </div>
  );
};

export default ProductTag;
