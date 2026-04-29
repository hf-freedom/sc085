import React, { useState } from 'react';
import { Layout, Menu, theme } from 'antd';
import {
  HomeOutlined,
  TeamOutlined,
  UserOutlined,
  CalendarOutlined,
  PayCircleOutlined,
  FileTextOutlined,
  MoneyCollectOutlined,
  BarChartOutlined,
} from '@ant-design/icons';
import { Routes, Route, Link, useNavigate, useLocation } from 'react-router-dom';
import Houses from './pages/Houses';
import Customers from './pages/Customers';
import Agents from './pages/Agents';
import Showings from './pages/Showings';
import IntentMoney from './pages/IntentMoney';
import Contracts from './pages/Contracts';
import Commissions from './pages/Commissions';
import Reports from './pages/Reports';

const { Header, Sider, Content } = Layout;

function App() {
  const [collapsed, setCollapsed] = useState(false);
  const {
    token: { colorBgContainer, borderRadiusLG },
  } = theme.useToken();

  const location = useLocation();

  const menuItems = [
    {
      key: '/',
      icon: <HomeOutlined />,
      label: <Link to="/">首页</Link>,
    },
    {
      key: '/houses',
      icon: <FileTextOutlined />,
      label: <Link to="/houses">房源管理</Link>,
    },
    {
      key: '/customers',
      icon: <TeamOutlined />,
      label: <Link to="/customers">客户管理</Link>,
    },
    {
      key: '/agents',
      icon: <UserOutlined />,
      label: <Link to="/agents">经纪人管理</Link>,
    },
    {
      key: '/showings',
      icon: <CalendarOutlined />,
      label: <Link to="/showings">带看管理</Link>,
    },
    {
      key: '/intent-money',
      icon: <PayCircleOutlined />,
      label: <Link to="/intent-money">意向金管理</Link>,
    },
    {
      key: '/contracts',
      icon: <FileTextOutlined />,
      label: <Link to="/contracts">签约管理</Link>,
    },
    {
      key: '/commissions',
      icon: <MoneyCollectOutlined />,
      label: <Link to="/commissions">佣金管理</Link>,
    },
    {
      key: '/reports',
      icon: <BarChartOutlined />,
      label: <Link to="/reports">报表管理</Link>,
    },
  ];

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider collapsible collapsed={collapsed} onCollapse={(value) => setCollapsed(value)}>
        <div style={{ height: 32, margin: 16, background: 'rgba(255, 255, 255, 0.2)' }}>
          <span style={{ color: '#fff', fontSize: 16, fontWeight: 'bold' }}>
            {collapsed ? '二手房' : '二手房经纪系统'}
          </span>
        </div>
        <Menu
          theme="dark"
          selectedKeys={[location.pathname]}
          mode="inline"
          items={menuItems}
        />
      </Sider>
      <Layout>
        <Header style={{ padding: 0, background: colorBgContainer }}>
          <div style={{ padding: '0 24px', fontSize: 18, fontWeight: 'bold' }}>
            二手房经纪系统
          </div>
        </Header>
        <Content
          style={{
            margin: '24px 16px',
            padding: 24,
            minHeight: 280,
            background: colorBgContainer,
            borderRadius: borderRadiusLG,
          }}
        >
          <Routes>
            <Route path="/" element={<div style={{ fontSize: 18 }}>
              <h2>欢迎使用二手房经纪系统</h2>
              <p>系统功能概览：</p>
              <ul>
                <li><b>房源管理</b> - 管理房源信息，包括挂牌价、状态、独家协议等</li>
                <li><b>客户管理</b> - 管理客户信息，包括购房需求、预算、跟进经纪人等</li>
                <li><b>经纪人管理</b> - 管理经纪人信息</li>
                <li><b>带看管理</b> - 预约带看，校验房源状态和业主可看时间</li>
                <li><b>意向金管理</b> - 支付意向金，房源锁定，违约处理</li>
                <li><b>签约管理</b> - 签约，意向金转房款，违约处理</li>
                <li><b>佣金管理</b> - 佣金计算，分佣管理</li>
                <li><b>报表管理</b> - 月度门店成交、佣金、带看转化率报表</li>
              </ul>
            </div>} />
            <Route path="/houses" element={<Houses />} />
            <Route path="/customers" element={<Customers />} />
            <Route path="/agents" element={<Agents />} />
            <Route path="/showings" element={<Showings />} />
            <Route path="/intent-money" element={<IntentMoney />} />
            <Route path="/contracts" element={<Contracts />} />
            <Route path="/commissions" element={<Commissions />} />
            <Route path="/reports" element={<Reports />} />
          </Routes>
        </Content>
      </Layout>
    </Layout>
  );
}

export default App;
