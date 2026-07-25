import { useEffect, useState } from 'react'
import { getAllItems, saveItem, updateItem, deleteItem } from '../api/itemApi'
import Toast from '../components/Toast'
import useToast from '../hooks/useToast'

const emptyForm = { itemId: '', itemName: '', itemPrice: '', itemQuantity: '' }

export default function Items() {
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [form, setForm] = useState(emptyForm)
  const [editing, setEditing] = useState(false)
  const { toast, showToast } = useToast()

  const loadItems = async () => {
    setLoading(true)
    try {
      const data = await getAllItems()
      setItems(data || [])
    } catch (err) {
      showToast('Could not load items — is the backend running?', 'error')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadItems()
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
    if (!form.itemId || !form.itemName || !form.itemPrice || !form.itemQuantity) {
      showToast('Fill in all fields first', 'error')
      return
    }
    try {
      if (editing) {
        await updateItem(form)
        showToast('Item updated')
      } else {
        await saveItem(form)
        showToast('Item saved')
      }
      resetForm()
      loadItems()
    } catch (err) {
      showToast('Save failed — check the backend console', 'error')
    }
  }

  const handleEdit = (item) => {
    setForm(item)
    setEditing(true)
  }

  const handleDelete = async (itemId) => {
    if (!confirm(`Delete item ${itemId}?`)) return
    try {
      await deleteItem(itemId)
      showToast('Item deleted')
      loadItems()
    } catch (err) {
      showToast('Delete failed — check @DeleteMapping("/{id}") on the backend', 'error')
    }
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <p className="page-eyebrow">Inventory</p>
          <h1 className="page-title">Items</h1>
          <p className="page-sub">Manage stock items sold at the register.</p>
        </div>
      </div>

      <div className="panel" style={{ marginBottom: 24 }}>
        <div className="panel-header">
          <span className="panel-title">{editing ? 'Edit item' : 'New item'}</span>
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
                <label>Item ID</label>
                <input
                  name="itemId"
                  value={form.itemId}
                  onChange={handleChange}
                  placeholder="I001"
                  disabled={editing}
                />
              </div>
              <div className="field">
                <label>Item name</label>
                <input name="itemName" value={form.itemName} onChange={handleChange} placeholder="Milk Powder 400g" />
              </div>
              <div className="field">
                <label>Price</label>
                <input name="itemPrice" value={form.itemPrice} onChange={handleChange} placeholder="850.00" />
              </div>
              <div className="field">
                <label>Quantity</label>
                <input name="itemQuantity" value={form.itemQuantity} onChange={handleChange} placeholder="50" />
              </div>
            </div>
            <div className="form-actions">
              <button type="submit" className="btn btn-primary">
                {editing ? 'Update item' : 'Save item'}
              </button>
            </div>
          </form>
        </div>
      </div>

      <div className="panel">
        <div className="panel-header">
          <span className="panel-title">All items ({items.length})</span>
        </div>
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Price</th>
              <th>Qty</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {loading && (
              <tr className="empty-row">
                <td colSpan={5}>Loading items…</td>
              </tr>
            )}
            {!loading && items.length === 0 && (
              <tr className="empty-row">
                <td colSpan={5}>No items yet — add your first one above.</td>
              </tr>
            )}
            {!loading &&
              items.map((it) => (
                <tr key={it.itemId}>
                  <td className="mono">{it.itemId}</td>
                  <td>{it.itemName}</td>
                  <td className="mono">{it.itemPrice}</td>
                  <td className="mono">{it.itemQuantity}</td>
                  <td>
                    <div className="row-actions">
                      <button className="btn btn-ghost btn-sm" onClick={() => handleEdit(it)}>
                        Edit
                      </button>
                      <button className="btn btn-danger btn-sm" onClick={() => handleDelete(it.itemId)}>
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
