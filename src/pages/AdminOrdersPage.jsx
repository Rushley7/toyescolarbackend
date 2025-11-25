import React, { useEffect, useState } from 'react';

function formatDate(value) {
  try {
    return new Date(value).toLocaleString('es-CL');
  } catch {
    return value;
  }
}

function currencyCLP(value) {
  try {
    return new Intl.NumberFormat('es-CL', { style: 'currency', currency: 'CLP' }).format(value);
  } catch {
    return `$${value}`;
  }
}

export default function AdminOrdersPage() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const token = typeof window !== 'undefined' ? localStorage.getItem('token') : null;
  const headersAuth = token ? { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' } : { 'Content-Type': 'application/json' };

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await fetch('/orders', { headers: headersAuth });
      if (!res.ok) throw new Error('Error al cargar órdenes');
      const data = await res.json();
      setOrders(data);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const updateStatus = async (id, status) => {
    try {
      const res = await fetch(`/orders/${id}/status`, { method: 'PUT', headers: headersAuth, body: JSON.stringify({ status }) });
      if (!res.ok) throw new Error('No se pudo actualizar el estado');
      load();
    } catch (e) {
      alert(e.message);
    }
  };

  return (
    <div style={{ padding: 24 }}>
      <h2 style={{ fontSize: 24, marginBottom: 16 }}>Gestión de Ventas</h2>
      {loading && <div>Cargando...</div>}
      {error && <div style={{ color: 'red' }}>{error}</div>}
      {!loading && (
        <div style={{ overflowX: 'auto' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #e5e7eb' }}>ID Pedido</th>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #e5e7eb' }}>Fecha</th>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #e5e7eb' }}>Cliente</th>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #e5e7eb' }}>Total</th>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #e5e7eb' }}>Estado</th>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #e5e7eb' }}>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {orders.map(o => (
                <tr key={o.id}>
                  <td style={{ padding: 8, borderBottom: '1px solid #f1f5f9' }}>{o.id}</td>
                  <td style={{ padding: 8, borderBottom: '1px solid #f1f5f9' }}>{formatDate(o.date)}</td>
                  <td style={{ padding: 8, borderBottom: '1px solid #f1f5f9' }}>{o.user?.email || '-'}</td>
                  <td style={{ padding: 8, borderBottom: '1px solid #f1f5f9' }}>{currencyCLP(o.total)}</td>
                  <td style={{ padding: 8, borderBottom: '1px solid #f1f5f9' }}>{o.status}</td>
                  <td style={{ padding: 8, borderBottom: '1px solid #f1f5f9' }}>
                    {o.status === 'PENDING' ? (
                      <div style={{ display: 'flex', gap: 8 }}>
                        <button onClick={() => updateStatus(o.id, 'ACCEPTED')} style={{ padding: '6px 10px', background: '#10b981', color: '#fff', border: 0, borderRadius: 6 }}>Aceptar</button>
                        <button onClick={() => updateStatus(o.id, 'REJECTED')} style={{ padding: '6px 10px', background: '#ef4444', color: '#fff', border: 0, borderRadius: 6 }}>Rechazar</button>
                      </div>
                    ) : (
                      <span>-</span>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}