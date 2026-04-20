import { ArrowRight, CircleDollarSign, LineChart, ShieldCheck } from 'lucide-react';
import { Link } from 'react-router-dom';
import { Button } from '../components/ui/Button';

export function LandingPage() {
  return (
    <main className="landing">
      <header className="landing-nav">
        <Link className="brand-lockup landing-brand" to="/">
          <div className="brand-mark">PW</div>
          <div>
            <strong>Personal Wealth</strong>
            <span>Portfolio Planner</span>
          </div>
        </Link>
        <div className="landing-actions">
          <Link to="/login">Log in</Link>
          <Link to="/register">
            <Button type="button">Create account</Button>
          </Link>
        </div>
      </header>

      <section className="hero">
        <div className="hero-copy">
          <span className="eyebrow">Wealth management workspace</span>
          <h1>Personal Wealth Portfolio & Goal Planner</h1>
          <p>
            Securely track investments, model long-term goals, and surface allocation risks from a single financial dashboard.
          </p>
          <div className="hero-actions">
            <Link to="/register">
              <Button type="button">
                Start planning <ArrowRight size={18} />
              </Button>
            </Link>
            <Link to="/login">
              <Button type="button" variant="secondary">
                Log in
              </Button>
            </Link>
          </div>
        </div>

        <div className="product-snapshot" aria-label="Portfolio dashboard preview">
          <div className="snapshot-topline">
            <span>Total value</span>
            <strong>$284,920</strong>
          </div>
          <div className="snapshot-grid">
            <div>
              <span>Allocation</span>
              <div className="allocation-bars">
                <i style={{ width: '58%', backgroundColor: '#14532d' }} />
                <i style={{ width: '22%', backgroundColor: '#2563eb' }} />
                <i style={{ width: '14%', backgroundColor: '#ca8a04' }} />
                <i style={{ width: '6%', backgroundColor: '#64748b' }} />
              </div>
            </div>
            <div>
              <span>Goal progress</span>
              <strong>73%</strong>
            </div>
          </div>
          <div className="snapshot-chart">
            <span style={{ height: '42%' }} />
            <span style={{ height: '58%' }} />
            <span style={{ height: '51%' }} />
            <span style={{ height: '66%' }} />
            <span style={{ height: '75%' }} />
            <span style={{ height: '82%' }} />
            <span style={{ height: '88%' }} />
          </div>
          <div className="snapshot-insights">
            <span><ShieldCheck size={16} /> JWT secured</span>
            <span><LineChart size={16} /> Analytics ready</span>
            <span><CircleDollarSign size={16} /> Goal modeling</span>
          </div>
        </div>
      </section>
    </main>
  );
}
