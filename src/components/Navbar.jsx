import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';

export default function Navbar() {
  const [role, setRole] = useState('');
  const token = typeof window !== 'undefined' ? localStorage.getItem('token') : null;

  useEffect(() => {
    const loadMe = async () => {
      try {
        if (!token) return;
        const res = await fetch('/users/me', { headers: { Authorization: `Bearer ${token}` } });
        if (!res.ok) return;
        const user = await res.json();
        setRole(user.role);
      } catch {}
    };
    loadMe();
  }, [token]);

  const isAdmin = role === 'ADMIN';

  return (
    <nav style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', padding: '12px 20px', borderBottom: '1px solid #e5e7eb', background: '#fff' }}>
      <Link to="/" style={{ textDecoration: 'none' }}>
        <div style={{ fontWeight: 700 }}>Toy's Escolar</div>
      </Link>
      <div style={{ display: 'flex', gap: 12 }}>
        {isAdmin ? (
          <Link to="/admin/dashboard" style={{ textDecoration: 'none' }}>
            <button style={{ padding: '8px 12px', background: '#f59e0b', color: '#111827', border: 0, borderRadius: 8 }}>⚡ Panel Admin</button>
          </Link>
        ) : (
          <>
            <Link to="/products" style={{ textDecoration: 'none' }}>
              <button style={{ padding: '8px 12px', background: '#2563eb', color: '#fff', border: 0, borderRadius: 8 }}>Productos</button>
            </Link>
            <Link to="/contact" style={{ textDecoration: 'none' }}>
              <button style={{ padding: '8px 12px', background: '#10b981', color: '#fff', border: 0, borderRadius: 8 }}>Contacto</button>
            </Link>
            <Link to="/cart" style={{ textDecoration: 'none' }}>
              <button style={{ padding: '8px 12px', background: '#6b7280', color: '#fff', border: 0, borderRadius: 8 }}>Carrito</button>
            </Link>
          </>
        )}
      </div>
    </nav>
  );
}