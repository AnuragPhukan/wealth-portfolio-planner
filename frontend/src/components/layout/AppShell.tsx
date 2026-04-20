import { BarChart3, BriefcaseBusiness, LayoutDashboard, LogOut, Settings, ShieldCheck } from 'lucide-react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../../auth/AuthContext';

export function AppShell() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/');
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand-lockup">
          <div className="brand-mark">PW</div>
          <div>
            <strong>Personal Wealth</strong>
            <span>Portfolio Planner</span>
          </div>
        </div>

        <nav className="side-nav" aria-label="Primary">
          <NavLink to="/dashboard">
            <LayoutDashboard size={18} />
            Dashboard
          </NavLink>
          <NavLink to="/portfolios">
            <BriefcaseBusiness size={18} />
            Portfolios
          </NavLink>
          <NavLink to="/settings">
            <Settings size={18} />
            Profile
          </NavLink>
        </nav>

        <div className="sidebar-status">
          <ShieldCheck size={18} />
          <div>
            <span>Signed in as</span>
            <strong>{user?.firstName} {user?.lastName}</strong>
          </div>
        </div>
      </aside>

      <div className="workspace">
        <header className="topbar">
          <div>
            <span className="eyebrow">Wealth workspace</span>
            <h1>Portfolio & Goal Planner</h1>
          </div>
          <button className="icon-text-button" onClick={handleLogout} type="button">
            <LogOut size={18} />
            Sign out
          </button>
        </header>

        <main className="workspace-content">
          <Outlet />
        </main>
      </div>

      <nav className="mobile-nav" aria-label="Mobile primary">
        <NavLink to="/dashboard">
          <BarChart3 size={20} />
          <span>Dashboard</span>
        </NavLink>
        <NavLink to="/portfolios">
          <BriefcaseBusiness size={20} />
          <span>Portfolios</span>
        </NavLink>
        <NavLink to="/settings">
          <Settings size={20} />
          <span>Profile</span>
        </NavLink>
      </nav>
    </div>
  );
}
