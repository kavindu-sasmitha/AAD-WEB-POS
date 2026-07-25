import { useEffect, useMemo, useState } from 'react'
import { getAllCustomers } from '../api/customerApi'
import { getAllItems } from '../api/itemApi'
import { placeOrder } from '../api/orderApi'
import Toast from '../components/Toast'
import useToast from '../hooks/useToast'

const todayStr = () => new Date().toISOString().slice(0, 10)
const genOrderId = () => `ORD-${Date.now().toString().slice(-8)}`

export default function Orders() {
  const [customers, setCustomers] = useState([])
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [customerId, setCustomerId] = useState('')
  const [orderId, setOrderId] = useState(genOrderId())
  const [lines, setLines] = useState([]) // { itemId, itemName, unitePrice, itemQty }
  const [placing, setPlacing] = useState(false)
  const { toast, showToast } = useToast()

  const loadData = async () => {
    setLoading(true)
    try {
      const [customerData, itemData] = await Promise.all([getAllCustomers(), getAllItems()])
      setCustomers(customerData || [])
      setItems(itemData || [])
    } catch (err) {
      showToast('Could not load customers/items — is the backend running?', 'error')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadData()
  }, [])

  const addItemToReceipt = (item) => {
    setLines((prev) => {
      const existing = prev.find((l) => l.itemId === item.itemId)
      if (existing) {
        return prev.map((l) =>
          l.itemId === item.itemId ? { ...l, itemQty: String(Number(l.itemQty) + 1) } : l
        )
      }
      return [...prev, { itemId: item.itemId, itemName: item.itemName, unitePrice: item.itemPrice, itemQty: '1' }]
    })
  }

  const updateQty = (itemId, qty) => {
    if (Number(qty) <= 0) {
      removeLine(itemId)
      return
    }
    setLines((prev) => prev.map((l) => (l.itemId === itemId ? { ...l, itemQty: qty } : l)))
  }

  const removeLine = (itemId) => {
    setLines((prev) => prev.filter((l) => l.itemId !== itemId))
  }

  const total = useMemo(
    () => lines.reduce((sum, l) => sum + Number(l.unitePrice || 0) * Number(l.itemQty || 0), 0),
    [lines]
  )

  const resetSale = () => {
    setLines([])
    setCustomerId('')
    setOrderId(genOrderId())
  }

  const handlePlaceOrder = async () => {
    if (!customerId) {
      showToast('Pick a customer first', 'error')
      return
    }
    if (lines.length === 0) {
      showToast('Add at least one item to the receipt', 'error')
      return
    }
    const orderDto = {
      orderId,
      customerId,
      date: todayStr(),
      orderDetailsDTOOList: lines.map((l) => ({
        itemId: l.itemId,
        itemQty: l.itemQty,
        unitePrice: l.unitePrice
      }))
    }
    setPlacing(true)
    try {
      await placeOrder(orderDto)
      showToast('Order placed successfully')
      resetSale()
    } catch (err) {
      showToast('Order failed — check the backend console', 'error')
    } finally {
      setPlacing(false)
    }
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <p className="page-eyebrow">Register</p>
          <h1 className="page-title">New Sale</h1>
          <p className="page-sub">Pick a customer, tap items to add them, then place the order.</p>
        </div>
      </div>

      <div className="pos-grid">
        {/* Left: customer + item picker */}
        <div>
          <div className="panel customer-select">
            <div className="panel-header">
              <span className="panel-title">Customer</span>
            </div>
            <div className="panel-body">
              <div className="field">
                <label>Bill to</label>
                <select value={customerId} onChange={(e) => setCustomerId(e.target.value)}>
                  <option value="">Select a customer…</option>
                  {customers.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.name} ({c.id})
                    </option>
                  ))}
                </select>
              </div>
            </div>
          </div>

          <div className="panel">
            <div className="panel-header">
              <span className="panel-title">Tap to add ({items.length})</span>
            </div>
            <div className="panel-body">
              {loading && <p className="spinner-text">Loading items…</p>}
              {!loading && items.length === 0 && <p className="spinner-text">No items in stock yet.</p>}
              {!loading && items.length > 0 && (
                <div className="item-picker">
                  {items.map((it) => (
                    <button key={it.itemId} className="item-tile" onClick={() => addItemToReceipt(it)}>
                      <div className="item-tile-name">{it.itemName}</div>
                      <div className="item-tile-meta">
                        <span>{it.itemPrice}</span>
                        <span>x{it.itemQuantity}</span>
                      </div>
                    </button>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>

        {/* Right: running receipt */}
        <div className="receipt">
          <div className="receipt-head">
            <h3>{orderId}</h3>
            <p>{todayStr()}</p>
          </div>

          {lines.length === 0 && <p className="receipt-empty">Receipt is empty — tap an item to begin.</p>}

          {lines.map((l) => (
            <div className="receipt-line" key={l.itemId}>
              <span className="name">{l.itemName}</span>
              <span className="leader" />
              <input
                type="number"
                min="1"
                value={l.itemQty}
                onChange={(e) => updateQty(l.itemId, e.target.value)}
                style={{ width: 40, border: 'none', borderBottom: '1px dashed var(--rule)', fontFamily: 'var(--font-display)', fontSize: 12 }}
              />
              <span className="amt">{(Number(l.unitePrice) * Number(l.itemQty)).toFixed(2)}</span>
              <button onClick={() => removeLine(l.itemId)} title="Remove">
                ×
              </button>
            </div>
          ))}

          {lines.length > 0 && (
            <div className="receipt-total">
              <span>TOTAL</span>
              <span>Rs. {total.toFixed(2)}</span>
            </div>
          )}

          <div className="receipt-teeth" />

          <div className="form-actions" style={{ padding: '16px 0 20px' }}>
            <button className="btn btn-primary" onClick={handlePlaceOrder} disabled={placing}>
              {placing ? 'Placing…' : 'Place order'}
            </button>
            <button className="btn btn-ghost" onClick={resetSale} disabled={placing}>
              Clear
            </button>
          </div>
        </div>
      </div>

      <Toast message={toast.message} type={toast.type} />
    </div>
  )
}
