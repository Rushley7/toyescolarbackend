import React, { useEffect, useState } from 'react';

function currencyCLP(value) {
  try {
    return new Intl.NumberFormat('es-CL', { style: 'currency', currency: 'CLP' }).format(value);
  } catch {
    return `$${value}`;
  }
}

export default function AdminProductsPage() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ name: '', description: '', price: '', stock: '', category: '', imageUrl: '' });

  const token = typeof window !== 'undefined' ? localStorage.getItem('token') : null;

  const headersAuth = token ? { Authorization: `Bearer ${token}` } : {};

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await fetch('/products');
      if (!res.ok) throw new Error('Error al cargar productos');
      const data = await res.json();
      setProducts(data);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const onCreate = async () => {
    try {
      const body = { name: form.name, description: form.description || 'Producto agregado desde panel', price: Number(form.price), stock: Number(form.stock), category: form.category, imageUrl: form.imageUrl };
      const res = await fetch('/products', { method: 'POST', headers: { 'Content-Type': 'application/json', ...headersAuth }, body: JSON.stringify(body) });
      if (!res.ok) throw new Error('No se pudo crear el producto');
      setShowForm(false);
      setForm({ name: '', description: '', price: '', stock: '', category: '', imageUrl: '' });
      load();
    } catch (e) {
      alert(e.message);
    }
  };

  const onDelete = async (id) => {
    if (!window.confirm('¿Eliminar producto?')) return;
    try {
      const res = await fetch(`/products/${id}`, { method: 'DELETE', headers: { ...headersAuth } });
      if (res.status !== 204 && !res.ok) throw new Error('No se pudo eliminar');
      load();
    } catch (e) {
      alert(e.message);
    }
  };

  return (
    <div style={{ padding: 24 }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <h2 style={{ fontSize: 24 }}>Gestionar Productos</h2>
        <button onClick={() => setShowForm(true)} style={{ padding: '10px 16px', background: '#2563eb', color: '#fff', border: 0, borderRadius: 8 }}>Crear Producto</button>
      </div>
      {loading && <div>Cargando...</div>}
      {error && <div style={{ color: 'red' }}>{error}</div>}
      {!loading && (
        <div style={{ overflowX: 'auto' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #e5e7eb' }}>ID</th>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #e5e7eb' }}>Imagen</th>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #e5e7eb' }}>Nombre</th>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #e5e7eb' }}>Precio</th>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #e5e7eb' }}>Stock</th>
                <th style={{ textAlign: 'left', padding: 8, borderBottom: '1px solid #e5e7eb' }}>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {products.map(p => (
                <tr key={p.id}>
                  <td style={{ padding: 8, borderBottom: '1px solid #f1f5f9' }}>{p.id}</td>
                  <td style={{ padding: 8, borderBottom: '1px solid #f1f5f9' }}>
                    <img src={p.imageUrl || 'https://placehold.co/60x40'} alt={p.name} style={{ width: 60, height: 40, objectFit: 'cover', borderRadius: 4 }} />
                  </td>
                  <td style={{ padding: 8, borderBottom: '1px solid #f1f5f9' }}>{p.name}</td>
                  <td style={{ padding: 8, borderBottom: '1px solid #f1f5f9' }}>{currencyCLP(p.price)}</td>
                  <td style={{ padding: 8, borderBottom: '1px solid #f1f5f9' }}>{p.stock}</td>
                  <td style={{ padding: 8, borderBottom: '1px solid #f1f5f9' }}>
                    <button onClick={() => onDelete(p.id)} style={{ padding: '6px 10px', background: '#ef4444', color: '#fff', border: 0, borderRadius: 6 }}>Eliminar</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {showForm && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.35)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
          <div style={{ background: '#fff', padding: 20, borderRadius: 12, width: 420, maxWidth: '90vw' }}>
            <h3 style={{ marginBottom: 12 }}>Nuevo Producto</h3>
            <div style={{ display: 'grid', gap: 8 }}>
              <input placeholder="Nombre" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} style={{ padding: 8, border: '1px solid #e5e7eb', borderRadius: 8 }} />
              <input placeholder="Descripción" value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} style={{ padding: 8, border: '1px solid #e5e7eb', borderRadius: 8 }} />
              <input placeholder="Precio" type="number" value={form.price} onChange={e => setForm({ ...form, price: e.target.value })} style={{ padding: 8, border: '1px solid #e5e7eb', borderRadius: 8 }} />
              <input placeholder="Stock" type="number" value={form.stock} onChange={e => setForm({ ...form, stock: e.target.value })} style={{ padding: 8, border: '1px solid #e5e7eb', borderRadius: 8 }} />
              <input placeholder="Categoría" value={form.category} onChange={e => setForm({ ...form, category: e.target.value })} style={{ padding: 8, border: '1px solid #e5e7eb', borderRadius: 8 }} />
              <input placeholder="URL Imagen" value={form.imageUrl} onChange={e => setForm({ ...form, imageUrl: e.target.value })} style={{ padding: 8, border: '1px solid #e5e7eb', borderRadius: 8 }} />
            </div>
            <div style={{ display: 'flex', gap: 8, marginTop: 12, justifyContent: 'flex-end' }}>
              <button onClick={() => setShowForm(false)} style={{ padding: '8px 12px', background: '#e5e7eb', border: 0, borderRadius: 8 }}>Cancelar</button>
              <button onClick={onCreate} style={{ padding: '8px 12px', background: '#10b981', color: '#fff', border: 0, borderRadius: 8 }}>Crear</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}