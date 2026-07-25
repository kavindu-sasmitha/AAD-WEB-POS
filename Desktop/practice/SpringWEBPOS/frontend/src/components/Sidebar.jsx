import { NavLink } from 'react-router-dom'

const links = [
  { to: '/customers', label: 'Customers' },
  { to: '/items', label: 'Items' },
  { to: '/orders', label: 'New Sale' }
]

export default function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        CEYLIX POS
        <span>Register Terminal</span>
      </div>
      <nav className="sidebar-nav">
        {links.map((link) => (
          <NavLink
            key={link.to}
            to={link.to}
            className={({ isActive }) => 'sidebar-link' + (isActive ? ' active' : '')}
          >
            <span className="dot" />
            {link.label}
          </NavLink>
        ))}
      </nav>
      <div className="sidebar-footer">v1.0 · localhost:8080</div>
    </aside>
  )
}
