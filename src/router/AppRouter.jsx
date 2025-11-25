import React, { useEffect, useState } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import AdminDashboard from '../pages/AdminDashboard';
import AdminProductsPage from '../pages/AdminProductsPage';
import AdminOrdersPage from '../pages/AdminOrdersPage';
import Navbar from '../components/Navbar';

function AdminRoute({ children }) {
  const [allowed, setAllowed] = useState(null);
  useEffect(() => {
    const token = localStorage.getItem('token');
    if (!token) { setAllowed(false); return; }
    const check = async () => {
      try {
        const res = await fetch('/users/me', { headers: { Authorization: `Bearer ${token}` } });
        if (!res.ok) { setAllowed(false); return; }
        const user = await res.json();
        setAllowed(user.role === 'ADMIN');
      } catch { setAllowed(false); }
    };
    check();
  }, []);
  if (allowed === null) return <div style={{ padding: 24 }}>Cargando...</div>;
  return allowed ? children : <Navigate to="/" replace />;
}

export default function AppRouter() {
  return (
    <BrowserRouter>
      <Navbar />
      <Routes>
        <Route path="/admin/dashboard" element={<AdminRoute><AdminDashboard /></AdminRoute>} />
        <Route path="/admin/products" element={<AdminRoute><AdminProductsPage /></AdminRoute>} />
        <Route path="/admin/orders" element={<AdminRoute><AdminOrdersPage /></AdminRoute>} />
        <Route path="*" element={<div style={{ padding: 24 }}>Inicio</div>} />
      </Routes>
    </BrowserRouter>
  );
}