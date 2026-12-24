import { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Input, Select, message, Space, Row, Col, InputNumber, Switch } from 'antd';
import { SearchOutlined, PlusOutlined, EditOutlined, DeleteOutlined, LockOutlined, UnlockOutlined } from '@ant-design/icons';
import api from '../services/api';

const { Option } = Select;

const UserManagement = () => {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [form] = Form.useForm();
  const [currentUser, setCurrentUser] = useState(null);
  const [searchText, setSearchText] = useState('');
  const [roleFilter, setRoleFilter] = useState(null);
  const [statusFilter, setStatusFilter] = useState(null);
  const [roles, setRoles] = useState([]);

  useEffect(() => {
    fetchUsers();
    fetchRoles();
  }, []);

  const fetchUsers = async () => {
    setLoading(true);
    try {
      const response = await api.get('/api/sys/user/withRole');
      const list = (response.data || []).map(item => ({
        id: item.userId,
        username: item.nickName,
        name: `${item.familyName || ''}${item.givenName || ''}`,
        email: item.email,
        phone: item.phonenumber,
        roleId: item.roleId,
        roleName: item.roleName,
        status: item.status === '0' ? 'ACTIVE' : 'INACTIVE'
      }));
      setUsers(list);
    } catch (error) {
      message.error('获取用户列表失败');
      setUsers([]);
    } finally {
      setLoading(false);
    }
  };

  const fetchRoles = async () => {
    try {
      const response = await api.get('/api/sys/role');
      const list = (response.data || []).map(item => ({
        id: item.roleId,
        roleName: item.roleName,
        roleKey: item.roleKey,
        roleSort: item.roleSort,
        status: item.status,
        remark: item.remark
      }));
      setRoles(list);
    } catch (error) {
      console.error('获取角色列表失败', error);
      setRoles([]);
    }
  };

  const handleAdd = () => {
    setCurrentUser(null);
    form.resetFields();
    setIsModalVisible(true);
  };

  const handleEdit = (user) => {
    setCurrentUser(user);
    form.setFieldsValue({
      username: user.username,
      name: user.name,
      email: user.email,
      phone: user.phone,
      roleId: user.roleId,
      status: user.status === 'ACTIVE'
    });
    setIsModalVisible(true);
  };

  const handleDelete = (user) => {
    Modal.confirm({
      title: '确认删除',
      content: `您确定要删除用户 ${user.name} 吗？`,
      onOk: async () => {
        try {
          await api.delete(`/api/sys/user/${user.id}`);
          message.success('用户删除成功');
          fetchUsers();
        } catch (error) {
          message.error('用户删除失败');
        }
      }
    });
  };

  const handleStatusChange = async (user, newStatus) => {
    try {
      const status = newStatus ? '0' : '1';
      await api.put(`/api/sys/user/status?userId=${user.id}&status=${status}`);
      message.success(`用户已${newStatus ? '启用' : '禁用'}`);
      fetchUsers();
    } catch (error) {
      message.error('状态更新失败');
    }
  };

  const handleSubmit = async (values) => {
    try {
      const fullName = values.name || '';
      const familyName = fullName.length >= 1 ? fullName.slice(0, 1) : '';
      const givenName = fullName.length >= 2 ? fullName.slice(1) : fullName;
      const userData = {
        userId: currentUser?.id,
        familyName,
        givenName,
        nickName: values.username,
        email: values.email,
        phonenumber: values.phone,
        status: values.status ? '0' : '1',
        password: values.password
      };
      
      if (currentUser) {
        await api.put('/api/sys/user', userData);
        if (values.roleId) {
          await api.post(`/api/sys/user/assignRoles?userId=${currentUser.id}`, [values.roleId]);
        }
        message.success('用户编辑成功');
      } else {
        await api.post('/api/sys/user', userData);
        const created = await api.get(`/api/sys/user/username/${values.username}`);
        const createdId = created?.data?.userId;
        if (createdId && values.roleId) {
          await api.post(`/api/sys/user/assignRoles?userId=${createdId}`, [values.roleId]);
        }
        message.success('用户创建成功');
      }
      
      setIsModalVisible(false);
      fetchUsers();
    } catch (error) {
      message.error(currentUser ? '用户编辑失败' : '用户创建失败');
    }
  };

  const filteredUsers = users.filter(user => {
    const matchesSearch = !searchText || 
      (user.username?.toLowerCase().includes(searchText.toLowerCase()) ||
       user.name?.toLowerCase().includes(searchText.toLowerCase()) ||
       user.email?.toLowerCase().includes(searchText.toLowerCase()) ||
       user.phone?.includes(searchText));
    
    const matchesRole = roleFilter === null ? true : user.roleId === roleFilter;
    const matchesStatus = statusFilter === null ? true : 
      (statusFilter === 'ACTIVE' ? user.status === 'ACTIVE' : user.status === 'INACTIVE');
    
    return matchesSearch && matchesRole && matchesStatus;
  });

  const columns = [
    {
      title: '用户ID',
      dataIndex: 'id',
      key: 'id',
    },
    {
      title: '用户名',
      dataIndex: 'username',
      key: 'username',
    },
    {
      title: '姓名',
      dataIndex: 'name',
      key: 'name',
    },
    {
      title: '邮箱',
      dataIndex: 'email',
      key: 'email',
    },
    {
      title: '电话',
      dataIndex: 'phone',
      key: 'phone',
    },
    {
      title: '角色',
      dataIndex: 'roleName',
      key: 'roleName',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status, record) => (
        <Switch
          checked={status === 'ACTIVE'}
          checkedChildren={<UnlockOutlined />}
          unCheckedChildren={<LockOutlined />}
          onChange={(checked) => handleStatusChange(record, checked)}
        />
      ),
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
          <h2>用户管理</h2>
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
            新建用户
          </Button>
        </div>
        
        {/* 筛选条件 */}
        <div style={{ padding: 16, backgroundColor: '#f5f5f5', borderRadius: 8 }}>
          <Row gutter={[16, 16]}>
            <Col span={6}>
              <Input
                placeholder="搜索用户名/姓名/邮箱/电话"
                prefix={<SearchOutlined />}
                value={searchText}
                onChange={(e) => setSearchText(e.target.value)}
                style={{ width: '100%' }}
              />
            </Col>
            <Col span={6}>
              <Select
                placeholder="按角色筛选"
                value={roleFilter}
                onChange={setRoleFilter}
                allowClear
                style={{ width: '100%' }}
              >
                {roles.map(role => (
                  <Option key={role.id} value={role.id}>{role.roleName}</Option>
                ))}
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
                <Option value="ACTIVE">启用</Option>
                <Option value="INACTIVE">禁用</Option>
              </Select>
            </Col>
            <Col span={6}>
              <Button type="primary" onClick={fetchUsers} style={{ width: '100%' }}>
                查询
              </Button>
            </Col>
          </Row>
        </div>
      </div>

      <Table
        columns={columns}
        dataSource={filteredUsers}
        rowKey="id"
        loading={loading}
        pagination={{
          pageSize: 10,
          showSizeChanger: true,
          showTotal: (total) => `共 ${total} 条记录`
        }}
      />

      <Modal
        title={currentUser ? '编辑用户' : '新建用户'}
        open={isModalVisible}
        onOk={() => form.submit()}
        onCancel={() => setIsModalVisible(false)}
        okText="保存"
        cancelText="取消"
        width={800}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="username" label="用户名" rules={[{ required: true, message: '请输入用户名' }]}>
                <Input placeholder="请输入用户名" />
              </Form.Item>
              <Form.Item name="name" label="姓名" rules={[{ required: true, message: '请输入姓名' }]}>
                <Input placeholder="请输入姓名" />
              </Form.Item>
              <Form.Item name="email" label="邮箱" rules={[{ required: true, message: '请输入邮箱' }]}>
                <Input placeholder="请输入邮箱" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="phone" label="电话" rules={[{ required: true, message: '请输入电话' }]}>
                <Input placeholder="请输入电话" />
              </Form.Item>
              <Form.Item name="roleId" label="角色" rules={[{ required: true, message: '请选择角色' }]}>
                <Select placeholder="请选择角色" style={{ width: '100%' }}>
                  {roles.map(role => (
                    <Option key={role.id} value={role.id}>{role.roleName}</Option>
                  ))}
                </Select>
              </Form.Item>
              <Form.Item name="status" label="状态" valuePropName="checked">
                <Switch checkedChildren="启用" unCheckedChildren="禁用" defaultChecked />
              </Form.Item>
              {!currentUser && (
                <Form.Item name="password" label="密码" rules={[{ required: true, message: '请输入密码' }]}>
                  <Input.Password placeholder="请输入密码" />
                </Form.Item>
              )}
            </Col>
          </Row>
        </Form>
      </Modal>
    </div>
  );
};

export default UserManagement;
