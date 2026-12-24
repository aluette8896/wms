import { Layout, Menu, Button } from 'antd';
import {
  HomeOutlined,
  InboxOutlined,
  ShoppingOutlined,
  StockOutlined,
  UserOutlined,
  LogoutOutlined,
  ContainerOutlined,
  ApartmentOutlined,
  BorderOutlined,
  BlockOutlined,
  GiftOutlined,
  SettingOutlined,
  KeyOutlined,
  FileTextOutlined,
  CheckCircleOutlined
} from '@ant-design/icons';
import { Link, useNavigate } from 'react-router-dom';
import { useMemo, useState } from 'react';

const { Header, Sider, Content } = Layout;

const MainLayout = ({ children }) => {
  const [collapsed, setCollapsed] = useState(false);
  const navigate = useNavigate();
  const currentUserName = useMemo(() => {
    try {
      const userStr = localStorage.getItem('user');
      if (!userStr) return '用户';
      const user = JSON.parse(userStr);
      return user?.nickName || user?.givenName || '用户';
    } catch {
      return '用户';
    }
  }, []);

  const menuItems = [
    {
      key: 'home',
      icon: <HomeOutlined />,
      label: <Link to="/">首页</Link>,
    },
    {
      key: 'warehouse',
      icon: <ContainerOutlined />,
      label: '仓库管理',
      children: [
        {
          key: 'warehouse-list',
          icon: <ApartmentOutlined />,
          label: <Link to="/warehouse">仓库列表</Link>,
        },
        {
          key: 'warehouse-zone',
          icon: <BorderOutlined />,
          label: <Link to="/warehouse/zone">库区管理</Link>,
        },
        {
          key: 'warehouse-rack',
          icon: <BlockOutlined />,
          label: <Link to="/warehouse/rack">货架管理</Link>,
        },
        {
          key: 'warehouse-bin',
          icon: <StockOutlined />,
          label: <Link to="/warehouse/bin">库位管理</Link>,
        },
      ],
    },
    {
      key: 'inbound',
      icon: <InboxOutlined />,
      label: '入库管理',
      children: [
        {
          key: 'inbound-list',
          icon: <FileTextOutlined />,
          label: <Link to="/inbound">入库单管理</Link>,
        },
        {
          key: 'receiving-task',
          icon: <CheckCircleOutlined />,
          label: <Link to="/receiving-task">收货任务</Link>,
        },
      ],
    },
    {
      key: 'outbound',
      icon: <ShoppingOutlined />,
      label: '出库管理',
      children: [
        {
          key: 'outbound-list',
          icon: <FileTextOutlined />,
          label: <Link to="/outbound">出库单管理</Link>,
        },
        {
          key: 'picking-task',
          icon: <CheckCircleOutlined />,
          label: <Link to="/picking-task">拣货任务</Link>,
        },
      ],
    },
    {
      key: 'inventory',
      icon: <StockOutlined />,
      label: <Link to="/inventory">库存管理</Link>,
    },
    {
      key: 'product',
      icon: <GiftOutlined />,
      label: '产品管理',
      children: [
        {
          key: 'product-list',
          icon: <StockOutlined />,
          label: <Link to="/product">产品列表</Link>,
        },
        {
          key: 'product-category',
          icon: <ContainerOutlined />,
          label: <Link to="/product/category">分类管理</Link>,
        },
        {
          key: 'product-unit',
          icon: <BorderOutlined />,
          label: <Link to="/product/unit">单位管理</Link>,
        },
        {
          key: 'product-storage-type',
          icon: <BlockOutlined />,
          label: <Link to="/product/storage-type">存放类型</Link>,
        },
        {
          key: 'product-tag',
          icon: <BorderOutlined />,
          label: <Link to="/product/tag">标签管理</Link>,
        },
      ],
    },
    {
      key: 'supplier',
      icon: <UserOutlined />,
      label: <Link to="/supplier">供应商管理</Link>,
    },
    {
      key: 'system',
      icon: <SettingOutlined />,
      label: '系统管理',
      children: [
        {
          key: 'user-management',
          icon: <UserOutlined />,
          label: <Link to="/user-management">用户管理</Link>,
        },
        {
          key: 'role-management',
          icon: <KeyOutlined />,
          label: <Link to="/role-management">角色管理</Link>,
        },
      ],
    },
    {
      key: 'customer',
      icon: <UserOutlined />,
      label: <Link to="/customer">客户管理</Link>,
    },
  ];

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    navigate('/login');
  };

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider trigger={null} collapsible collapsed={collapsed}>
        <div className="logo" style={{
          height: '32px',
          margin: '16px',
          background: 'rgba(255, 255, 255, 0.2)',
          borderRadius: '4px',
          textAlign: 'center',
          lineHeight: '32px',
          color: '#fff'
        }}>
          {collapsed ? 'WMS' : '仓库管理系统'}
        </div>
        <Menu
          theme="dark"
          mode="inline"
          items={menuItems}
        />
      </Sider>
      <Layout>
        <Header style={{
          padding: '0 24px',
          background: '#fff',
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          borderBottom: '1px solid #f0f0f0',
          height: 80,
          paddingTop: 16
        }}>
          <Button
            type="text"
            icon={collapsed ? <HomeOutlined /> : <InboxOutlined />}
            onClick={() => setCollapsed(!collapsed)}
            style={{
              fontSize: '16px',
              width: 64,
              height: 64
            }}
          />
          <div style={{ display: 'flex', alignItems: 'center' }}>
            <span style={{ marginRight: 8, fontSize: '14px', fontWeight: 500, whiteSpace: 'nowrap' }}>欢迎，{currentUserName}</span>
            <Button
              type="text"
              icon={<LogoutOutlined />}
              onClick={handleLogout}
              style={{ fontSize: '14px' }}
            >
              退出登录
            </Button>
          </div>
        </Header>
        <Content style={{
          margin: '24px 16px',
          padding: 24,
          background: '#fff',
          minHeight: 280,
          borderRadius: '8px',
          width: 'auto',
          flex: 1
        }}>
          {children}
        </Content>
      </Layout>
    </Layout>
  );
};

export default MainLayout;
