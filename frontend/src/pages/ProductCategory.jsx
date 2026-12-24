import { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, Select, Upload, message, Space, Row, Col, Tag } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined, UploadOutlined } from '@ant-design/icons';
import api from '../services/api';

const { Option } = Select;

const ProductCategory = () => {
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [form] = Form.useForm();
  const [editingCategory, setEditingCategory] = useState(null);
  const [searchText, setSearchText] = useState('');
  const [imageList, setImageList] = useState([]);
  const [level, setLevel] = useState(1);
  const [parentCategories, setParentCategories] = useState([]);
  const [subCategories, setSubCategories] = useState([]);

  useEffect(() => {
    fetchCategories();
  }, []);

  const fetchCategories = async () => {
    setLoading(true);
    try {
      const response = await api.get('/api/prodCategory');
      setCategories(response.data || []);
    } catch (error) {
      message.error('获取分类列表失败');
      setCategories([]);
    } finally {
      setLoading(false);
    }
  };

  const handleAdd = (parentId = null, parentLevel = 0) => {
    setEditingCategory(null);
    form.resetFields();
    setImageList([]);
    setLevel(parentLevel + 1);

    if (parentLevel === 0) {
      // 新增一级分类
      setParentCategories([]);
      setSubCategories([]);
      form.setFieldsValue({ level: 1, sortOrder: 0 });
    } else if (parentLevel === 1) {
      // 新增二级分类：固定一级
      const parentCats = categories.filter(c => c.level === 1);
      setParentCategories(parentCats);
      setSubCategories([]);
      form.setFieldsValue({ level: 2, parentId, sortOrder: 0 });
    } else if (parentLevel === 2) {
      // 新增三级分类：需要先选一级再选二级。parentId 为二级ID，先推导一级。
      const parentCats = categories.filter(c => c.level === 1);
      const second = categories.find(c => c.id === parentId);
      const firstId = second?.parentId;
      const secondLevelCats = categories.filter(c => c.parentId === firstId);
      setParentCategories(parentCats);
      setSubCategories(secondLevelCats);
      form.setFieldsValue({ level: 3, parentId: firstId || null, secondLevelId: parentId, sortOrder: 0 });
    }
    setIsModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingCategory(record);
    setLevel(record.level);
    setImageList(record.imageUrl ? [{ url: record.imageUrl, uid: '-1', status: 'done', name: 'image' }] : []);

    if (record.level === 1) {
      setParentCategories([]);
      setSubCategories([]);
      form.setFieldsValue(record);
    } else if (record.level === 2) {
      // 编辑二级：不可修改其对应的一级
      const parentCats = categories.filter(c => c.level === 1);
      setParentCategories(parentCats);
      setSubCategories([]);
      form.setFieldsValue(record);
    } else if (record.level === 3) {
      // 编辑三级：不可修改其所在的上级（二级）
      const parentCats = categories.filter(c => c.level === 1);
      const second = categories.find(c => c.id === record.parentId);
      const firstId = second?.parentId;
      const secondLevelCats = categories.filter(c => c.parentId === firstId);
      setParentCategories(parentCats);
      setSubCategories(secondLevelCats);
      form.setFieldsValue({
        ...record,
        parentId: firstId || null,
        secondLevelId: record.parentId
      });
    }

    setIsModalVisible(true);
  };

  const handleDelete = (record) => {
    Modal.confirm({
      title: '确认删除',
      content: '删除该分类将同时删除所有下级分类，您确定要继续吗？',
      onOk: async () => {
        try {
          await api.get(`/api/prodCategory/delete/${record.id}`);
          message.success('删除成功');
          fetchCategories();
        } catch (error) {
          message.error('删除失败');
        }
      }
    });
  };

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      const formattedValues = {
        ...values,
        imageUrl: imageList.length > 0 ? imageList[0].url : null
      };

      // 第三级：后端 parentId 应为二级分类ID
      if (level === 3) {
        formattedValues.parentId = formattedValues.secondLevelId;
      }
      delete formattedValues.secondLevelId;

      if (editingCategory) {
        await api.post('/api/prodCategory/update', { ...formattedValues, id: editingCategory.id });
        message.success('更新成功');
      } else {
        await api.post('/api/prodCategory/add', formattedValues);
        message.success('创建成功');
      }
      setIsModalVisible(false);
      fetchCategories();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleCancel = () => {
    setIsModalVisible(false);
  };

  const handleImageChange = (info) => {
    if (info.file.status === 'done') {
      const fileList = [...info.fileList];
      const url = info.file.response?.url || URL.createObjectURL(info.file.originFileObj);
      fileList[fileList.length - 1].url = url;
      setImageList(fileList);
    }
  };

  const handleParentChange = (parentId) => {
    if (level === 3) {
      const secondLevelCats = categories.filter(c => c.parentId === parentId);
      setSubCategories(secondLevelCats);
      form.setFieldsValue({ secondLevelId: null });
    }
  };

  const filteredCategories = categories.filter(category =>
    (category.categoryName || '').toLowerCase().includes(searchText.toLowerCase())
  );

  const columns = [
    {
      title: '分类编号',
      dataIndex: 'id',
      key: 'id',
    },
    {
      title: '分类名称',
      dataIndex: 'categoryName',
      key: 'categoryName',
      render: (text, record) => (
        <Tag color={record.level === 1 ? 'blue' : record.level === 2 ? 'green' : 'orange'}>
          {'　'.repeat((record.level - 1) * 2)}{text}
        </Tag>
      )
    },
    {
      title: '中文名称',
      dataIndex: 'categoryNameChn',
      key: 'categoryNameChn',
      render: (text) => text || '-'
    },
    {
      title: '层级',
      dataIndex: 'level',
      key: 'level',
      render: (level) => (
        <Tag color={level === 1 ? 'blue' : level === 2 ? 'green' : 'orange'}>
          第{level}级
        </Tag>
      )
    },
    {
      title: '序号',
      dataIndex: 'sortOrder',
      key: 'sortOrder',
    },
    {
      title: '备注',
      dataIndex: 'remark',
      key: 'remark',
      render: (text) => text || '-'
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          {record.level < 3 && (
            <Button type="link" size="small" onClick={() => handleAdd(record.id, record.level)}>
              新增下级
            </Button>
          )}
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
          <Input
            placeholder="搜索分类名称"
            prefix={<SearchOutlined />}
            value={searchText}
            onChange={(e) => setSearchText(e.target.value)}
            style={{ width: 300 }}
          />
        </div>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => handleAdd()}>
          新建一级分类
        </Button>
      </div>

      <Table
        columns={columns}
        dataSource={filteredCategories}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 10,
          showSizeChanger: true,
          showTotal: (total) => `共 ${total} 条记录`
        }}
      />

      <Modal
        title={editingCategory ? '编辑分类' : `新建第${level}级分类`}
        open={isModalVisible}
        onOk={handleOk}
        onCancel={handleCancel}
        width={800}
        okText="保存"
        cancelText="取消"
      >
        <Form
          form={form}
          layout="vertical"
          initialValues={{
            level: 1,
            sortOrder: 0
          }}
        >
          <Form.Item name="level" label="分类层级" hidden>
            <Input />
          </Form.Item>

          {level === 1 && (
            <Row gutter={16}>
              <Col span={12}>
                <Form.Item name="categoryName" label="分类名称" rules={[{ required: true, message: '请输入分类名称' }]}>
                  <Input placeholder="请输入分类名称" />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item name="categoryNameChn" label="中文名称">
                  <Input placeholder="请输入中文名称（选填）" />
                </Form.Item>
              </Col>
            </Row>
          )}

          {level === 2 && (
            <>
              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item name="parentId" label="一级分类" rules={[{ required: true, message: '请选择一级分类' }]}>
                    <Select placeholder="请选择一级分类" disabled={!!editingCategory}>
                      {parentCategories.map(category => (
                        <Option key={category.id} value={category.id}>{category.categoryName}</Option>
                      ))}
                    </Select>
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item name="categoryName" label="分类名称" rules={[{ required: true, message: '请输入分类名称' }]}>
                    <Input placeholder="请输入分类名称" />
                  </Form.Item>
                </Col>
              </Row>
              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item name="categoryNameChn" label="中文名称">
                    <Input placeholder="请输入中文名称（选填）" />
                  </Form.Item>
                </Col>
              </Row>
            </>
          )}

          {level === 3 && (
            <>
              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item name="parentId" label="一级分类" rules={[{ required: true, message: '请选择一级分类' }]}>
                    <Select
                      placeholder="请选择一级分类"
                      onChange={handleParentChange}
                      disabled={!!editingCategory}
                    >
                      {parentCategories.map(category => (
                        <Option key={category.id} value={category.id}>{category.categoryName}</Option>
                      ))}
                    </Select>
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item name="secondLevelId" label="二级分类" rules={[{ required: true, message: '请选择二级分类' }]}>
                    <Select placeholder="请选择二级分类" disabled={!!editingCategory}>
                      {subCategories.map(category => (
                        <Option key={category.id} value={category.id}>{category.categoryName}</Option>
                      ))}
                    </Select>
                  </Form.Item>
                </Col>
              </Row>
              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item name="categoryName" label="分类名称" rules={[{ required: true, message: '请输入分类名称' }]}>
                    <Input placeholder="请输入分类名称" />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item name="categoryNameChn" label="中文名称">
                    <Input placeholder="请输入中文名称（选填）" />
                  </Form.Item>
                </Col>
              </Row>
            </>
          )}

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="sortOrder" label="序号" rules={[{ required: true, message: '请输入序号' }]}>
                <Input type="number" placeholder="请输入序号" min={0} />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item label="图片">
                <Upload
                  listType="picture-card"
                  fileList={imageList}
                  onChange={handleImageChange}
                  maxCount={1}
                >
                  {imageList.length === 0 && (
                    <div>
                      <UploadOutlined />
                      <div style={{ marginTop: 8 }}>上传</div>
                    </div>
                  )}
                </Upload>
              </Form.Item>
            </Col>
          </Row>

          <Form.Item name="remark" label="备注">
            <Input.TextArea rows={3} placeholder="请输入备注（选填）" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default ProductCategory;
