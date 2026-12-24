import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import MainLayout from './layout/MainLayout';
import Dashboard from './pages/Dashboard';
import Inbound from './pages/Inbound';
import Outbound from './pages/Outbound';
import Supplier from './pages/Supplier';
import Customer from './pages/Customer';
import Warehouse from './pages/Warehouse';
import WarehouseZone from './pages/WarehouseZone';
import WarehouseRack from './pages/WarehouseRack';
import WarehouseBin from './pages/WarehouseBin';
import TrayReceiving from './pages/TrayReceiving';
import Product from './pages/Product';
import ProductCategory from './pages/ProductCategory';
import ProductUnit from './pages/ProductUnit';
import StorageType from './pages/StorageType';
import ProductTag from './pages/ProductTag';
import Inventory from './pages/Storage';
import ReceivingTask from './pages/ReceivingTask';
import PickingTask from './pages/PickingTask';
import UserManagement from './pages/UserManagement';
import RoleManagement from './pages/RoleManagement';
import Login from './pages/Login';

const RequireAuth = ({ children }) => {
  const token = localStorage.getItem('token');
  if (!token) {
    return <Navigate to="/login" replace />;
  }
  return children;
};

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/" element={<RequireAuth><MainLayout><Dashboard /></MainLayout></RequireAuth>} />
        <Route path="/inbound" element={<RequireAuth><MainLayout><Inbound /></MainLayout></RequireAuth>} />
        <Route path="/outbound" element={<RequireAuth><MainLayout><Outbound /></MainLayout></RequireAuth>} />
        <Route path="/inventory" element={<RequireAuth><MainLayout><Inventory /></MainLayout></RequireAuth>} />
        <Route path="/receiving-task" element={<RequireAuth><MainLayout><ReceivingTask /></MainLayout></RequireAuth>} />
        <Route path="/picking-task" element={<RequireAuth><MainLayout><PickingTask /></MainLayout></RequireAuth>} />
        <Route path="/user-management" element={<RequireAuth><MainLayout><UserManagement /></MainLayout></RequireAuth>} />
        <Route path="/role-management" element={<RequireAuth><MainLayout><RoleManagement /></MainLayout></RequireAuth>} />
        <Route path="/supplier" element={<RequireAuth><MainLayout><Supplier /></MainLayout></RequireAuth>} />
        <Route path="/customer" element={<RequireAuth><MainLayout><Customer /></MainLayout></RequireAuth>} />
        <Route path="/warehouse" element={<RequireAuth><MainLayout><Warehouse /></MainLayout></RequireAuth>} />
        <Route path="/warehouse/zone" element={<RequireAuth><MainLayout><WarehouseZone /></MainLayout></RequireAuth>} />
        <Route path="/warehouse/rack" element={<RequireAuth><MainLayout><WarehouseRack /></MainLayout></RequireAuth>} />
        <Route path="/warehouse/bin" element={<RequireAuth><MainLayout><WarehouseBin /></MainLayout></RequireAuth>} />
        <Route path="/tray-receiving" element={<RequireAuth><MainLayout><TrayReceiving /></MainLayout></RequireAuth>} />
        <Route path="/product" element={<RequireAuth><MainLayout><Product /></MainLayout></RequireAuth>} />
        <Route path="/product/category" element={<RequireAuth><MainLayout><ProductCategory /></MainLayout></RequireAuth>} />
        <Route path="/product/unit" element={<RequireAuth><MainLayout><ProductUnit /></MainLayout></RequireAuth>} />
        <Route path="/product/storage-type" element={<RequireAuth><MainLayout><StorageType /></MainLayout></RequireAuth>} />
        <Route path="/product/tag" element={<RequireAuth><MainLayout><ProductTag /></MainLayout></RequireAuth>} />
      </Routes>
    </Router>
  );
}

export default App;
