import { NavLink, Outlet, useNavigate } from 'react-router-dom'

const navigationItems = [
  { to: '/', label: 'Dashboard' },
  { to: '/customers', label: 'Customers' },
  { to: '/accounts', label: 'Accounts' },
  { to: '/users', label: 'Users' },
]

export default function Layout() {
  const navigate = useNavigate()

  const handleLogout = () => {
    localStorage.removeItem('token')
    navigate('/login', { replace: true })
  }

  return (
      <div className="app-shell">
        <header className="topbar">
          <div className="brand">
            Bank<span>Pro</span>
          </div>

          <button
              type="button"
              className="logout"
              onClick={handleLogout}
          >
            Logout
          </button>
        </header>

        <div className="body-layout">
          <aside className="sidebar">
            <div className="nav-title">MAIN MENU</div>

            <nav aria-label="Main navigation">
              {navigationItems.map(({ to, label }) => (
                  <NavLink
                      key={to}
                      to={to}
                      end={to === '/'}
                      className={({ isActive }) =>
                          `nav-link${isActive ? ' active' : ''}`
                      }
                  >
                    {label}
                  </NavLink>
              ))}
            </nav>
          </aside>

          <main className="main-content">
            <Outlet />
          </main>
        </div>
      </div>
  )
}
