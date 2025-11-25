import React from 'react';
import { Link } from 'react-router-dom';

export default function AdminDashboard() {
  return (
    <div style={{ padding: 24 }}>
      <h1 style={{ fontSize: 28, marginBottom: 8 }}>Panel de Administración</h1>
      <p style={{ color: '#555', marginBottom: 24 }}>Bienvenido. Administra usuarios, inventario y ventas.</p>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit,minmax(240px,1fr))', gap: 16 }}>
        <Link to="/admin/users" style={{ textDecoration: 'none' }}>
          <div style={{ border: '1px solid #e5e7eb', borderRadius: 12, padding: 20, background: '#f8fafc', display: 'flex', flexDirection: 'column', gap: 8 }}>
            <div style={{ fontSize: 40 }}>👥</div>
            <div style={{ fontSize: 18, fontWeight: 600 }}>Gestionar Usuarios</div>
            <div style={{ color: '#6b7280' }}>Crear, editar roles y bloquear usuarios</div>
          </div>
        </Link>
        <Link to="/admin/products" style={{ textDecoration: 'none' }}>
          <div style={{ border: '1px solid #e5e7eb', borderRadius: 12, padding: 20, background: '#f8fafc', display: 'flex', flexDirection: 'column', gap: 8 }}>
            <div style={{ fontSize: 40 }}>🧸</div>
            <div style={{ fontSize: 18, fontWeight: 600 }}>Gestionar Productos</div>
            <div style={{ color: '#6b7280' }}>Control de inventario y alta/baja</div>
          </div>
        </Link>
        <Link to="/admin/orders" style={{ textDecoration: 'none' }}>
          <div style={{ border: '1px solid #e5e7eb', borderRadius: 12, padding: 20, background: '#f8fafc', display: 'flex', flexDirection: 'column', gap: 8 }}>
            <div style={{ fontSize: 40 }}>📦</div>
            <div style={{ fontSize: 18, fontWeight: 600 }}>Ver Ventas</div>
            <div style={{ color: '#6b7280' }}>Revisa y decide estados de pedidos</div>
          </div>
        </Link>
      </div>
    </div>
  );
}