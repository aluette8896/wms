import { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, Tree, message, Space, Row, Col, Select, InputNumber, Switch } from 'antd';
import { SearchOutlined, PlusOutlined, EditOutlined, DeleteOutlined, KeyOutlined } from '@ant-design/icons';
import api from '../services/api';

const { Option } = Select;
const { TreeNode } = Tree;

const RoleManagement = () => {
  const [roles, setRoles] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [form] = Form.useForm();
  const [currentRole, setCurrentRole] = useState(null);
  const [searchText, setSearchText] = useState('');
  const [permissions, setPermissions] = useState([]);
  const [selectedPermissions, setSelectedPermissions] = useState([]);
  const [statusFilter, setStatusFilter] = useState(null);

  useEffect(() => {
    fetchRoles();
    fetchPermissions();
  }, []);

  const fetchRoles = async () => {
    setLoading(true);
    try {
      const response = await api.get('/api/sys/role');
      const list = (response.data || []).map(item => ({
        id: item.roleId,
        roleName: item.roleName,
        roleKey: item.roleKey,
        roleSort: item.roleSort,
        status: item.status,
        roleDesc: item.remark
      }));
      setRoles(list);
    } catch (error) {
      message.error('获取角色列表失败');
      setRoles([]);
    } finally {
      setLoading(false);
    }
  };

  const fetchPermissions = async () => {
    try {
      const response = await api.get('/api/sys/menu/tree');
      setPermissions(response.data || []);
    } catch (error) {
      console.error('获取权限列表失败', error);
      setPermissions([]);
    }
  };

  const handleAdd = () => {
    setCurrentRole(null);
    form.resetFields();
    setSelectedPermissions([]);
    setIsModalVisible(true);
  };

  const handleEdit = (role) => {
    setCurrentRole(role);
    form.setFieldsValue({
      roleName: role.roleName,
      roleKey: role.roleKey,
      roleSort: role.roleSort ?? 0,
      roleDesc: role.roleDesc,
      status: role.status === '0'
    });
    (async () => {
      try {
        const res = await api.get(`/api/sys/role/menuIds/${role.id}`);
        setSelectedPermissions(res.data || []);
      } catch (e) {
        setSelectedPermissions([]);
      }
    })();
    setIsModalVisible(true);
  };

  const handleDelete = (role) => {
    Modal.confirm({
      title: '确认删除',
      content: `您确定要删除角色 ${role.roleName} 吗？`,
      onOk: async () => {
        try {
          await api.delete(`/api/sys/role/${role.id}`);
          message.success('角色删除成功');
          fetchRoles();
        } catch (error) {
          message.error('角色删除失败');
        }
      }
    });
  };

  const handleSubmit = async (values) => {
    try {
      const roleData = {
        roleId: currentRole?.id,
        roleName: values.roleName,
        roleKey: values.roleKey,
        roleSort: values.roleSort,
        status: values.status ? '0' : '1',
        remark: values.roleDesc,
        delFlag: '0'
      };
      
      if (currentRole) {
        await api.put('/api/sys/role', roleData);
        await api.post(`/api/sys/role/assignMenus?roleId=${currentRole.id}`, selectedPermissions);
        message.success('角色编辑成功');
      } else {
        await api.post('/api/sys/role', roleData);
        const refreshed = await api.get('/api/sys/role');
        const list = refreshed.data || [];
        const created = list.find(r => r.roleKey === values.roleKey) || list.find(r => r.roleName === values.roleName);
        if (created?.roleId) {
          await api.post(`/api/sys/role/assignMenus?roleId=${created.roleId}`, selectedPermissions);
        }
        message.success('角色创建成功');
      }
      
      setIsModalVisible(false);
      fetchRoles();
    } catch (error) {
      message.error(currentRole ? '角色编辑失败' : '角色创建失败');
    }
  };

  const onPermissionSelect = (checkedKeys, info) => {
    setSelectedPermissions(checkedKeys);
  };

  const filteredRoles = roles.filter(role => {
    const matchesSearch = !searchText ||
      (role.roleName?.toLowerCase().includes(searchText.toLowerCase()) ||
        role.roleDesc?.toLowerCase().includes(searchText.toLowerCase()) ||
        role.roleKey?.toLowerCase().includes(searchText.toLowerCase()));
    const matchesStatus = statusFilter === null ? true : role.status === statusFilter;
    return matchesSearch && matchesStatus;
  });

  const buildMenuTree = (menus = []) => {
    return menus.map(menu => (
      <TreeNode key={menu.menuId} title={menu.menuName}>
        {menu.children && menu.children.length ? buildMenuTree(menu.children) : null}
      </TreeNode>
    ));
  };

  const columns = [
    {
      title: '角色ID',
      dataIndex: 'id',
      key: 'id',
    },
    {
      title: '角色名称',
      dataIndex: 'roleName',
      key: 'roleName',
    },
    {
      title: '角色描述',
      dataIndex: 'roleDesc',
      key: 'roleDesc',
    },
    {
      title: '角色标识',
      dataIndex: 'roleKey',
      key: 'roleKey',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (s) => (s === '0' ? '启用' : '禁用')
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" danger size="small" icon={<DeleteOutlined />} onClick={() => handleDelete(record)}>
            删除
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div style={{ padding: 24 }}>
      <div style={{ marginBottom: 16 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
          <h2>角色管理</h2>
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
            新建角色
          </Button>
        </div>
        
        {/* 筛选条件 */}
        <div style={{ padding: 16, backgroundColor: '#f5f5f5', borderRadius: 8 }}>
          <Row gutter={[16, 16]}>
            <Col span={12}>
              <Input
                placeholder="搜索角色名称/描述/标识"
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
                <Option value="0">启用</Option>
                <Option value="1">禁用</Option>
              </Select>
            </Col>
            <Col span={6}>
              <Button type="primary" onClick={fetchRoles} style={{ width: '100%' }}>
                查询
              </Button>
            </Col>
          </Row>
        </div>
      </div>

      <Table
        columns={columns}
        dataSource={filteredRoles}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 10,
          showSizeChanger: true,
          showTotal: (total) => `共 ${total} 条记录`
        }}
      />

      <Modal
        title={currentRole ? '编辑角色' : '新建角色'}
        open={isModalVisible}
        onOk={() => form.submit()}
        onCancel={() => setIsModalVisible(false)}
        okText="保存"
        cancelText="取消"
        width={1000}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="roleName" label="角色名称" rules={[{ required: true, message: '请输入角色名称' }]}>
                <Input placeholder="请输入角色名称" />
              </Form.Item>
              <Form.Item name="roleKey" label="角色标识" rules={[{ required: true, message: '请输入角色标识' }]}>
                <Input placeholder="例如：admin" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="roleSort" label="排序" rules={[{ required: true, message: '请输入排序' }]}>
                <InputNumber min={0} precision={0} style={{ width: '100%' }} />
              </Form.Item>
              <Form.Item name="status" label="状态" valuePropName="checked" initialValue={true}>
                <Switch checkedChildren="启用" unCheckedChildren="禁用" defaultChecked />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="roleDesc" label="角色描述" rules={[{ required: true, message: '请输入角色描述' }]}>
                <Input.TextArea rows={3} placeholder="请输入角色描述" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item label="权限分配" rules={[{ required: true, message: '请选择权限' }]}>
                <div style={{ border: '1px solid #d9d9d9', borderRadius: 4, padding: 16, maxHeight: 400, overflowY: 'auto' }}>
                  <Tree
                    checkable
                    defaultExpandAll
                    checkedKeys={selectedPermissions}
                    onCheck={onPermissionSelect}
                  >
                    {buildMenuTree(permissions)}
                  </Tree>
                </div>
              </Form.Item>
            </Col>
          </Row>
        </Form>
      </Modal>
    </div>
  );
};

export default RoleManagement;
