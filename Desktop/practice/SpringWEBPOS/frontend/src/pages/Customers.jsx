import { useEffect, useState } from 'react'
import { getAllCustomers, saveCustomer, updateCustomer, deleteCustomer } from '../api/customerApi'
import Toast from '../components/Toast'
import useToast from '../hooks/useToast'

const emptyForm = { id: '', name: '', contact: '' }

export default function Customers() {
  const [customers, setCustomers] = useState([])
  const [loading, setLoading] = useState(true)
  const [form, setForm] = useState(emptyForm)
  const [editing, setEditing] = useState(false)
  const { toast, showToast } = useToast()

  const loadCustomers = async () => {
    setLoading(true)
    try {
      const data = await getAllCustomers()
      setCustomers(data || [])
    } catch (err) {
      showToast('Could not load customers — is the backend running?', 'error')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadCustomers()
  }, [])

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  const resetForm = () => {
    setForm(emptyForm)
    setEditing(false)
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!form.id || !form.name || !form.contact) {
      showToast('Fill in id, name and contact first', 'error')
      return
    }
    try {
      if (editing) {
        await updateCustomer(form)
        showToast('Customer updated')
      } else {
        await saveCustomer(form)
        showToast('Customer saved')
      }
      resetForm()
      loadCustomers()
    } catch (err) {
      showToast('Save failed — check the backend console', 'error')
    }
  }

  const handleEdit = (customer) => {
    setForm(customer)
    setEditing(true)
  }

  const handleDelete = async (id) => {
    if (!confirm(`Delete customer ${id}?`)) return
    try {
      await deleteCustomer(id)
      showToast('Customer deleted')
      loadCustomers()
    } catch (err) {
      showToast('Delete failed — check @DeleteMapping("/{id}") on the backend', 'error')
    }
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <p className="page-eyebrow">Directory</p>
          <h1 className="page-title">Customers</h1>
          <p className="page-sub">Add, edit and remove customer records.</p>
        </div>
      </div>

      <div className="panel" style={{ marginBottom: 24 }}>
        <div className="panel-header">
          <span className="panel-title">{editing ? 'Edit customer' : 'New customer'}</span>
          {editing && (
            <button className="btn btn-ghost btn-sm" onClick={resetForm}>
              Cancel edit
            </button>
          )}
        </div>
        <div className="panel-body">
          <form onSubmit={handleSubmit}>
            <div className="form-grid">
              <div className="field">
                <label>Customer ID</label>
                <input
                  name="id"
                  value={form.id}
                  onChange={handleChange}
                  placeholder="C001"
                  disabled={editing}
                />
              </div>
              <div className="field">
                <label>Name</label>
                <input name="name" value={form.name} onChange={handleChange} placeholder="Kavindu Sasmitha" />
              </div>
              <div className="field">
                <label>Contact</label>
                <input name="contact" value={form.contact} onChange={handleChange} placeholder="077XXXXXXX" />
              </div>
            </div>
            <div className="form-actions">
              <button type="submit" className="btn btn-primary">
                {editing ? 'Update customer' : 'Save customer'}
              </button>
            </div>
          </form>
        </div>
      </div>

      <div className="panel">
        <div className="panel-header">
          <span className="panel-title">All customers ({customers.length})</span>
        </div>
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Contact</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {loading && (
              <tr className="empty-row">
                <td colSpan={4}>Loading customers…</td>
              </tr>
            )}
            {!loading && customers.length === 0 && (
              <tr className="empty-row">
                <td colSpan={4}>No customers yet — add your first one above.</td>
              </tr>
            )}
            {!loading &&
              customers.map((c) => (
                <tr key={c.id}>
                  <td className="mono">{c.id}</td>
                  <td>{c.name}</td>
                  <td>{c.contact}</td>
                  <td>
                    <div className="row-actions">
                      <button className="btn btn-ghost btn-sm" onClick={() => handleEdit(c)}>
                        Edit
                      </button>
                      <button className="btn btn-danger btn-sm" onClick={() => handleDelete(c.id)}>
                        Delete
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
          </tbody>
        </table>
      </div>

      <Toast message={toast.message} type={toast.type} />
    </div>
  )
}
