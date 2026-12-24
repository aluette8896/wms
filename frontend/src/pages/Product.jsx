import { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, Select, Switch, InputNumber, Upload, message, Tag, Space, Row, Col, DatePicker, Image } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined, ScanOutlined, UploadOutlined } from '@ant-design/icons';
import api from '../services/api';

const { RangePicker } = DatePicker;

const { Option } = Select;
const { TextArea } = Input;

const Product = () => {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [isScanModalVisible, setIsScanModalVisible] = useState(false);
  const [form] = Form.useForm();
  const [scanForm] = Form.useForm();
  const [editingProduct, setEditingProduct] = useState(null);
  const [searchText, setSearchText] = useState('');
  const [categories, setCategories] = useState([]);
  const [storageTypes, setStorageTypes] = useState([]);
  const [units, setUnits] = useState([]);
  const [tags, setTags] = useState([]);
  const [brands, setBrands] = useState([]);
  const [imageList, setImageList] = useState([]);
  const [outerImageList, setOuterImageList] = useState([]);
  const [innerImageList, setInnerImageList] = useState([]);
  // 筛选条件
  const [categoryFilter, setCategoryFilter] = useState(null);
  const [storageTypeFilter, setStorageTypeFilter] = useState(null);
  const [productTypeFilter, setProductTypeFilter] = useState(null);
  const [statusFilter, setStatusFilter] = useState(null);
  const [createTimeRange, setCreateTimeRange] = useState([]);
  const [weightRange, setWeightRange] = useState([]);
  const [volumeRange, setVolumeRange] = useState([]);
  const [costRange, setCostRange] = useState([]);
  // 品牌集合
  const [brandCollection, setBrandCollection] = useState([]);
  const [isBrandModalVisible, setIsBrandModalVisible] = useState(false);
  const [brandForm] = Form.useForm();
  const [isPreviewVisible, setIsPreviewVisible] = useState(false);
  const [previewImages, setPreviewImages] = useState([]);

  useEffect(() => {
    fetchProducts();
    fetchCategories();
    fetchStorageTypes();
    fetchUnits();
    fetchTags();
    fetchBrands();
  }, []);

  const fetchProducts = async () => {
    setLoading(true);
    try {
      const response = await api.get('/api/prodSku');
      setProducts(response.data || []);
    } catch (error) {
      message.error('获取产品列表失败');
      setProducts([]);
    } finally {
      setLoading(false);
    }
  };

  const fetchCategories = async () => {
    try {
      const response = await api.get('/api/prodCategory');
      setCategories(response.data || []);
    } catch (error) {
      console.error('获取分类列表失败', error);
    }
  };

  const fetchStorageTypes = async () => {
    try {
      const response = await api.get('/api/prodStorageType');
      setStorageTypes(response.data || []);
    } catch (error) {
      console.error('获取存储类型列表失败', error);
    }
  };

  const fetchUnits = async () => {
    try {
      const response = await api.get('/api/unit');
      setUnits(response.data || []);
    } catch (error) {
      console.error('获取单位列表失败', error);
    }
  };

  const fetchTags = async () => {
    try {
      const response = await api.get('/api/prodTag/list');
      setTags(response.data || []);
    } catch (error) {
      console.error('获取标签列表失败', error);
    }
  };

  const fetchBrands = async () => {
    try {
      const response = await api.get('/api/prod-brand');
      setBrands(response.data || []);
    } catch (error) {
      console.error('获取品牌列表失败', error);
      setBrands([]);
    }
  };

  const handleAdd = () => {
    setEditingProduct(null);
    form.resetFields();
    setImageList([]);
    setOuterImageList([]);
    setInnerImageList([]);
    setIsModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingProduct(record);
    form.setFieldsValue(record);
    setImageList(record.imageUrl ? [{ url: record.imageUrl, uid: '-1', status: 'done', name: 'image' }] : []);
    setOuterImageList(record.outerImageUrl ? [{ url: record.outerImageUrl, uid: '-1', status: 'done', name: 'outerImage' }] : []);
    setInnerImageList(record.innerImageUrl ? [{ url: record.innerImageUrl, uid: '-1', status: 'done', name: 'innerImage' }] : []);
    setIsModalVisible(true);
  };

  const handleDelete = (record) => {
    Modal.confirm({
      title: '确认删除',
      content: '您确定要删除此产品吗？',
      onOk: async () => {
        try {
          await api.get(`/api/prodSku/delete/${record.id}`);
          message.success('删除成功');
          fetchProducts();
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
        imageUrl: imageList.length > 0 ? imageList[0].url : null,
        outerImageUrl: outerImageList.length > 0 ? outerImageList[0].url : null,
        innerImageUrl: innerImageList.length > 0 ? innerImageList[0].url : null
      };
      if (editingProduct) {
        await api.post('/api/prodSku/update', { ...formattedValues, id: editingProduct.id });
        message.success('更新成功');
      } else {
        await api.post('/api/prodSku/add', formattedValues);
        message.success('创建成功');
      }
      setIsModalVisible(false);
      fetchProducts();
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleCancel = () => {
    setIsModalVisible(false);
  };

  const handleScan = () => {
    scanForm.resetFields();
    setIsScanModalVisible(true);
  };

  const handleScanSubmit = async () => {
    try {
      const values = await scanForm.validateFields();
      const response = await api.get(`/api/prodSku/getBySkuCode/${values.skuCode}`);
      if (response.data) {
        message.success('产品扫码成功');
        handleEdit(response.data);
        setIsScanModalVisible(false);
      } else {
        message.error('未找到该产品');
      }
    } catch (error) {
      message.error('扫码失败，请检查SKU编码');
    }
  };

  const handleImageChange = (info, type) => {
    if (info.file.status === 'done') {
      const fileList = [...info.fileList];
      const url = info.file.response?.url || URL.createObjectURL(info.file.originFileObj);
      fileList[fileList.length - 1].url = url;
      if (type === 'main') setImageList(fileList);
      else if (type === 'outer') setOuterImageList(fileList);
      else if (type === 'inner') setInnerImageList(fileList);
    }
  };

  const toBool = (v) => v === true || v === 1 || v === '1' || v === 'true';

  const openPreview = (record) => {
    const imgs = [record.imageUrl, record.outerImageUrl, record.innerImageUrl].filter(Boolean);
    setPreviewImages(imgs);
    setIsPreviewVisible(true);
  };

  const filteredProducts = products.filter(product => {
    const matchesSearch = !searchText ||
      (product.skuCode?.toLowerCase().includes(searchText.toLowerCase()) ||
        product.prodNameEng?.toLowerCase().includes(searchText.toLowerCase()) ||
        product.prodNameChn?.toLowerCase().includes(searchText.toLowerCase()));

    const matchesCategory = !categoryFilter || product.categoryId === categoryFilter;
    const matchesStorageType = !storageTypeFilter || product.storageTypeId === storageTypeFilter;
    const matchesProductType = !productTypeFilter || product.prodType === productTypeFilter;
    const matchesStatus = statusFilter === null ? true : toBool(product.isEnabled) === toBool(statusFilter);

    const matchesWeight = !weightRange.length ||
      (product.weight >= weightRange[0] && product.weight <= weightRange[1]);

    const matchesVolume = !volumeRange.length ||
      (product.volume >= volumeRange[0] && product.volume <= volumeRange[1]);

    const matchesCost = !costRange.length ||
      (product.cost >= costRange[0] && product.cost <= costRange[1]);

    const matchesCreateTime = !createTimeRange.length ||
      (new Date(product.createdAt) >= createTimeRange[0] && new Date(product.createdAt) <= createTimeRange[1]);

    return matchesSearch && matchesCategory && matchesStorageType && matchesProductType &&
      matchesStatus && matchesWeight && matchesVolume && matchesCost && matchesCreateTime;
  });

  const columns = [
    {
      title: 'Sku',
      dataIndex: 'skuCode',
      key: 'skuCode',
    },
    {
      title: '产品名称（英）',
      dataIndex: 'prodNameEng',
      key: 'prodNameEng',
    },
    {
      title: '产品名称（中）',
      dataIndex: 'prodNameChn',
      key: 'prodNameChn',
    },
    {
      title: '单位',
      dataIndex: 'storageUnit',
      key: 'storageUnit',
      render: (v) => v || '-',
    },
    {
      title: '存放类型',
      dataIndex: 'storageTypeId',
      key: 'storageTypeId',
      render: (id) => {
        const st = storageTypes.find(x => x.id === id);
        return st ? st.storageTypeName : '-';
      }
    },
    {
      title: '产品分类',
      dataIndex: 'categoryId',
      key: 'categoryId',
      render: (categoryId) => {
        const category = categories.find(c => c.id === categoryId);
        return category ? category.categoryName : '-';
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
          <Button type="link" size="small" onClick={() => message.info('销售记录：暂未实现')}>
            销售记录
          </Button>
          <Button type="link" size="small" onClick={() => message.info('查看库存：暂未实现')}>
            查看库存
          </Button>
          <Button type="link" size="small" danger icon={<DeleteOutlined />} onClick={() => handleDelete(record)}>
            删除
          </Button>
          {(record.imageUrl || record.outerImageUrl || record.innerImageUrl) && (
            <Button type="link" size="small" onClick={() => openPreview(record)}>
              预览图片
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
          <div style={{ display: 'flex', gap: 8 }}>
            <Input
              placeholder="搜索SKU编码或产品名称"
              prefix={<SearchOutlined />}
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              style={{ width: 300 }}
            />
            <Button type="primary" icon={<ScanOutlined />} onClick={handleScan}>
              扫码
            </Button>
          </div>
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
            新建产品
          </Button>
        </div>

        {/* 高级筛选 */}
        <div style={{ padding: 16, backgroundColor: '#f5f5f5', borderRadius: 8 }}>
          <Row gutter={[16, 16]}>
            <Col span={6}>
              <Select
                placeholder="按分类筛选"
                value={categoryFilter}
                onChange={setCategoryFilter}
                allowClear
                style={{ width: '100%' }}
              >
                {categories.map(category => (
                  <Option key={category.id} value={category.id}>{category.categoryName}</Option>
                ))}
              </Select>
            </Col>
            <Col span={6}>
              <Select
                placeholder="按存储类型筛选"
                value={storageTypeFilter}
                onChange={setStorageTypeFilter}
                allowClear
                style={{ width: '100%' }}
              >
                {storageTypes.map(type => (
                  <Option key={type.id} value={type.id}>{type.storageTypeName}</Option>
                ))}
              </Select>
            </Col>
            <Col span={6}>
              <Select
                placeholder="按产品类型筛选"
                value={productTypeFilter}
                onChange={setProductTypeFilter}
                allowClear
                style={{ width: '100%' }}
              >
                <Option value="NORMAL">普通产品</Option>
                <Option value="DANGEROUS">危险品</Option>
                <Option value="PERISHABLE">易腐品</Option>
                <Option value="FRAGILE">易碎品</Option>
              </Select>
            </Col>
            <Col span={6}>
              <Select
                placeholder="按状态筛选"
                value={statusFilter}
                onChange={setStatusFilter}
                allowClear
                style={{ width: '100%' }}
              >
                <Option value={true}>启用</Option>
                <Option value={false}>禁用</Option>
              </Select>
            </Col>

            <Col span={6}>
              <RangePicker
                placeholder={['创建开始时间', '创建结束时间']}
                onChange={setCreateTimeRange}
                style={{ width: '100%' }}
              />
            </Col>
            <Col span={6}>
              <div style={{ display: 'flex', gap: 8 }}>
                <InputNumber
                  placeholder="最小重量"
                  min={0}
                  step={0.1}
                  value={weightRange[0]}
                  onChange={(value) => setWeightRange([value, weightRange[1]])}
                  style={{ width: '50%' }}
                />
                <InputNumber
                  placeholder="最大重量"
                  min={0}
                  step={0.1}
                  value={weightRange[1]}
                  onChange={(value) => setWeightRange([weightRange[0], value])}
                  style={{ width: '50%' }}
                />
              </div>
            </Col>
            <Col span={6}>
              <div style={{ display: 'flex', gap: 8 }}>
                <InputNumber
                  placeholder="最小体积"
                  min={0}
                  step={0.001}
                  value={volumeRange[0]}
                  onChange={(value) => setVolumeRange([value, volumeRange[1]])}
                  style={{ width: '50%' }}
                />
                <InputNumber
                  placeholder="最大体积"
                  min={0}
                  step={0.001}
                  value={volumeRange[1]}
                  onChange={(value) => setVolumeRange([volumeRange[0], value])}
                  style={{ width: '50%' }}
                />
              </div>
            </Col>
            <Col span={6}>
              <div style={{ display: 'flex', gap: 8 }}>
                <InputNumber
                  placeholder="最低成本"
                  min={0}
                  step={0.01}
                  value={costRange[0]}
                  onChange={(value) => setCostRange([value, costRange[1]])}
                  prefix="¥"
                  style={{ width: '50%' }}
                />
                <InputNumber
                  placeholder="最高成本"
                  min={0}
                  step={0.01}
                  value={costRange[1]}
                  onChange={(value) => setCostRange([costRange[0], value])}
                  prefix="¥"
                  style={{ width: '50%' }}
                />
              </div>
            </Col>

            <Col span={24} style={{ textAlign: 'right' }}>
              <Button onClick={() => {
                setSearchText('');
                setCategoryFilter(null);
                setStorageTypeFilter(null);
                setProductTypeFilter(null);
                setStatusFilter(null);
                setCreateTimeRange([]);
                setWeightRange([]);
                setVolumeRange([]);
                setCostRange([]);
              }}>
                重置筛选
              </Button>
            </Col>
          </Row>
        </div>
      </div>

      <Table
        columns={columns}
        dataSource={filteredProducts}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 10,
          showSizeChanger: true,
          showTotal: (total) => `共 ${total} 条记录`
        }}
      />

      <Modal
        title={editingProduct ? '编辑产品' : '新建产品'}
        open={isModalVisible}
        onOk={handleOk}
        onCancel={handleCancel}
        width={1000}
        okText="保存"
        cancelText="取消"
      >
        <Form
          form={form}
          layout="vertical"
          initialValues={{
            isEnabled: true,
            allowWholePalletPicking: true,
            isStandardProduct: true,
            allowSelling: true,
            enableWeightHeight: false,
            conversionStorageToSaleUnit: 1,
            palletStorageCapacity: 0,
            cost: 0,
            weight: 0,
            volume: 0,
            price: 0,
            lv1: 0,
            lv2: 0,
            lv3: 0,
            lv4: 0,
            lv5: 0,
            lv6: 0
          }}
        >
          {/* 基本信息 - 左右分栏 */}
          <Row gutter={16}>
            {/* 左侧区域字段 */}
            <Col span={12}>
              <h3 style={{ marginBottom: 16 }}>基本信息（左侧）</h3>
              <Form.Item name="prodNameEng" label="产品名称(英文)" rules={[{ required: true, message: '请输入产品名称(英文)' }]}>
                <Input placeholder="请输入产品名称(英文)" />
              </Form.Item>

              <Form.Item name="brandCollection" label="品牌集合">
                <Select
                  placeholder="品牌集合"
                  mode="multiple"
                  style={{ width: '100%' }}
                >
                  {brands.map(brand => (
                    <Option key={brand.id} value={brand.id}>{brand.brandName}</Option>
                  ))}
                </Select>
              </Form.Item>

              <Form.Item name="skuCode" label="SKU编码" rules={[{ required: true, message: '请输入SKU编码' }]}>
                <Input placeholder="请输入SKU编码" />
              </Form.Item>

              <Form.Item label="产品图片">
                <Upload
                  listType="picture-card"
                  fileList={imageList}
                  onChange={(info) => handleImageChange(info, 'main')}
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

              <Form.Item label="产品外包装图片">
                <Upload
                  listType="picture-card"
                  fileList={outerImageList}
                  onChange={(info) => handleImageChange(info, 'outer')}
                  maxCount={1}
                >
                  {outerImageList.length === 0 && (
                    <div>
                      <UploadOutlined />
                      <div style={{ marginTop: 8 }}>上传</div>
                    </div>
                  )}
                </Upload>
              </Form.Item>
            </Col>

            {/* 右侧区域字段 */}
            <Col span={12}>
              <h3 style={{ marginBottom: 16 }}>基本信息（右侧）</h3>
              <Form.Item name="prodNameChn" label="产品名称(中文)" rules={[{ required: true, message: '请输入产品名称(中文)' }]}>
                <Input placeholder="请输入产品名称(中文)" />
              </Form.Item>

              <Form.Item name="categoryId" label="分类" rules={[{ required: true, message: '请选择分类' }]}>
                <Select placeholder="请选择分类">
                  {categories.map(category => (
                    <Option key={category.id} value={category.id}>{category.categoryName}</Option>
                  ))}
                </Select>
              </Form.Item>

              <Form.Item name="cost" label="成本价" rules={[{ required: true, message: '请输入成本价' }]}>
                <InputNumber min={0} step={0.01} prefix="¥" style={{ width: '100%' }} />
              </Form.Item>

              <Form.Item name="productTags" label="产品标签">
                <Select
                  placeholder="请选择产品标签"
                  mode="multiple"
                  style={{ width: '100%' }}
                >
                  {tags.map(tag => (
                    <Option key={tag.id} value={tag.id}>{tag.tagName}</Option>
                  ))}
                </Select>
              </Form.Item>

              <Form.Item name="allowWholePalletPicking" label="启用整托拣货" valuePropName="checked">
                <Switch checkedChildren="是" unCheckedChildren="否" />
              </Form.Item>

              <Form.Item name="isEnabled" label="是否可用" valuePropName="checked">
                <Switch checkedChildren="是" unCheckedChildren="否" />
              </Form.Item>

              <Form.Item name="isStandardProduct" label="标准产品" valuePropName="checked">
                <Switch checkedChildren="是" unCheckedChildren="否" />
              </Form.Item>

              <Form.Item name="allowSelling" label="允许售卖" valuePropName="checked">
                <Switch checkedChildren="是" unCheckedChildren="否" />
              </Form.Item>

              <Form.Item name="limitedQuantity" label="限售数量">
                <InputNumber min={0} style={{ width: '100%' }} />
              </Form.Item>
            </Col>
          </Row>

          {/* 价格与库存单位 */}
          <div style={{ marginTop: 24, paddingTop: 16, borderTop: '1px solid #f0f0f0' }}>
            <h3 style={{ marginBottom: 16 }}>价格与库存单位</h3>
            <Row gutter={16}>
              <Col span={8}>
                <Form.Item name="priceUnit" label="价格单位" rules={[{ required: true, message: '请选择价格单位' }]}>
                  <Select placeholder="请选择价格单位">
                    {units.map(unit => (
                      <Option key={unit.id} value={unit.unitName}>{unit.unitName}</Option>
                    ))}
                  </Select>
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item name="storageUnit" label="库存单位" rules={[{ required: true, message: '请选择库存单位' }]}>
                  <Select placeholder="请选择库存单位">
                    {units.map(unit => (
                      <Option key={unit.id} value={unit.unitName}>{unit.unitName}</Option>
                    ))}
                  </Select>
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item name="price" label="销售单价" rules={[{ required: true, message: '请输入销售单价' }]}>
                  <div style={{ display: 'flex', gap: 8 }}>
                    <InputNumber min={0} step={0.01} prefix="¥" style={{ flex: 1 }} />
                    <Button type="default" size="small">快速填充</Button>
                  </div>
                </Form.Item>
              </Col>
            </Row>

            {/* 价格等级 */}
            <Row gutter={16}>
              <Col span={4}>
                <Form.Item name="lv1" label="Lv1" rules={[{ required: true, message: '请输入Lv1价格' }]}>
                  <InputNumber min={0} step={0.01} prefix="¥" style={{ width: '100%' }} />
                </Form.Item>
              </Col>
              <Col span={4}>
                <Form.Item name="lv2" label="Lv2" rules={[{ required: true, message: '请输入Lv2价格' }]}>
                  <InputNumber min={0} step={0.01} prefix="¥" style={{ width: '100%' }} />
                </Form.Item>
              </Col>
              <Col span={4}>
                <Form.Item name="lv3" label="Lv3" rules={[{ required: true, message: '请输入Lv3价格' }]}>
                  <InputNumber min={0} step={0.01} prefix="¥" style={{ width: '100%' }} />
                </Form.Item>
              </Col>
              <Col span={4}>
                <Form.Item name="lv4" label="Lv4" rules={[{ required: true, message: '请输入Lv4价格' }]}>
                  <InputNumber min={0} step={0.01} prefix="¥" style={{ width: '100%' }} />
                </Form.Item>
              </Col>
              <Col span={4}>
                <Form.Item name="lv5" label="Lv5" rules={[{ required: true, message: '请输入Lv5价格' }]}>
                  <InputNumber min={0} step={0.01} prefix="¥" style={{ width: '100%' }} />
                </Form.Item>
              </Col>
              <Col span={4}>
                <Form.Item name="lv6" label="Lv6" rules={[{ required: true, message: '请输入Lv6价格' }]}>
                  <InputNumber min={0} step={0.01} prefix="¥" style={{ width: '100%' }} />
                </Form.Item>
              </Col>
            </Row>
          </div>

          {/* 其他信息 */}
          <div style={{ marginTop: 24, paddingTop: 16, borderTop: '1px solid #f0f0f0' }}>
            <h3 style={{ marginBottom: 16 }}>其他信息</h3>
            <Row gutter={16}>
              <Col span={8}>
                <Form.Item name="weight" label="重量(lb)" rules={[{ required: true, message: '请输入重量' }]}>
                  <InputNumber min={0} step={0.1} style={{ width: '100%' }} />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item name="enableWeightHeight" label="启用长宽高" valuePropName="checked">
                  <Switch checkedChildren="是" unCheckedChildren="否" />
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item name="volume" label="体积(ft³)" rules={[{ required: true, message: '请输入体积' }]}>
                  <InputNumber min={0} step={0.001} style={{ width: '100%' }} />
                </Form.Item>
              </Col>
            </Row>

            <Row gutter={16}>
              <Col span={8}>
                <Form.Item name="prodType" label="产品类型" rules={[{ required: true, message: '请选择产品类型' }]}>
                  <Select placeholder="请选择产品类型">
                    <Option value="NORMAL">普通产品</Option>
                    <Option value="DANGEROUS">危险品</Option>
                    <Option value="PERISHABLE">易腐品</Option>
                    <Option value="FRAGILE">易碎品</Option>
                  </Select>
                </Form.Item>
              </Col>
              <Col span={8}>
                <Form.Item name="storageTypeId" label="存放类型" rules={[{ required: true, message: '请选择存放类型' }]}>
                  <Select placeholder="请选择存放类型">
                    {storageTypes.map(type => (
                      <Option key={type.id} value={type.id}>{type.storageTypeName}</Option>
                    ))}
                  </Select>
                </Form.Item>
              </Col>
            </Row>

            <Form.Item name="remark" label="备注">
              <TextArea rows={3} placeholder="请输入备注" />
            </Form.Item>
          </div>
        </Form>
      </Modal>

      <Modal
        title="扫码查询产品"
        open={isScanModalVisible}
        onOk={handleScanSubmit}
        onCancel={() => setIsScanModalVisible(false)}
        okText="查询"
        cancelText="取消"
      >
        <Form form={scanForm} layout="vertical">
          <Form.Item name="skuCode" label="SKU编码" rules={[{ required: true, message: '请输入SKU编码' }]}>
            <Input placeholder="请输入或扫描SKU编码" autoFocus />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="图片预览"
        open={isPreviewVisible}
        onCancel={() => setIsPreviewVisible(false)}
        footer={null}
        width={900}
      >
        <Image.PreviewGroup items={previewImages}>
          <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap' }}>
            {previewImages.map((src) => (
              <Image key={src} src={src} width={260} />
            ))}
          </div>
        </Image.PreviewGroup>
      </Modal>
    </div>
  );
};

export default Product;
