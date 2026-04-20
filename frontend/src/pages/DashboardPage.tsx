import {
  AlertTriangle,
  ArrowUpRight,
  Banknote,
  CircleDollarSign,
  Radar,
  RefreshCw,
  Target
} from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import {
  Area,
  AreaChart,
  CartesianGrid,
  Cell,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis
} from 'recharts';
import { Link } from 'react-router-dom';
import { apiErrorMessage } from '../api/client';
import { fetchLiveDashboard, fetchPortfolios, LiveDashboard, Portfolio } from '../api/portfolio';
import { useAuth } from '../auth/AuthContext';
import { Button } from '../components/ui/Button';
import { formatCurrency, formatCurrencyPrecise, formatPercent } from '../utils/format';

const COLORS = ['#14532d', '#2563eb', '#ca8a04', '#7c3aed', '#0f766e', '#b42318'];

export function DashboardPage() {
  const { user } = useAuth();
  const [portfolios, setPortfolios] = useState<Portfolio[]>([]);
  const [activePortfolioId, setActivePortfolioId] = useState('');
  const [dashboard, setDashboard] = useState<LiveDashboard | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [lastPulse, setLastPulse] = useState<Date | null>(null);

  const activePortfolio = useMemo(
    () => portfolios.find((portfolio) => portfolio.id === activePortfolioId),
    [portfolios, activePortfolioId]
  );

  const loadPortfolios = useCallback(async () => {
    const data = await fetchPortfolios();
    setPortfolios(data);
    setActivePortfolioId((current) => current || data[0]?.id || '');
  }, []);

  const loadLiveDashboard = useCallback(async (portfolioId: string) => {
    if (!portfolioId) {
      setDashboard(null);
      setIsLoading(false);
      return;
    }

    const data = await fetchLiveDashboard(portfolioId);
    setDashboard(data);
    setLastPulse(new Date(data.generatedAt));
  }, []);

  useEffect(() => {
    setIsLoading(true);
    loadPortfolios()
      .catch((err) => setError(apiErrorMessage(err)))
      .finally(() => setIsLoading(false));
  }, [loadPortfolios]);

  useEffect(() => {
    if (!activePortfolioId) {
      return;
    }

    loadLiveDashboard(activePortfolioId).catch((err) => setError(apiErrorMessage(err)));
    const interval = window.setInterval(() => {
      loadLiveDashboard(activePortfolioId).catch((err) => setError(apiErrorMessage(err)));
    }, 4500);

    return () => window.clearInterval(interval);
  }, [activePortfolioId, loadLiveDashboard]);

  const currency = dashboard?.summary.baseCurrency ?? activePortfolio?.baseCurrency ?? 'USD';
  const gainLossClass = (dashboard?.summary.unrealizedGainLoss ?? 0) >= 0 ? 'positive' : 'negative';

  if (isLoading) {
    return <div className="dashboard-section">Loading wealth workspace...</div>;
  }

  if (!portfolios.length) {
    return (
      <section className="welcome-band animated-entry">
        <div>
          <span className="eyebrow">Portfolio setup</span>
          <h2>Create your first portfolio</h2>
          <p>Add a portfolio and holdings to unlock live analytics, allocation charts, and recommendations.</p>
        </div>
        <Link to="/portfolios">
          <Button type="button">Create portfolio</Button>
        </Link>
      </section>
    );
  }

  return (
    <div className="dashboard-grid animated-entry">
      <section className="market-hero">
        <div>
          <span className="eyebrow">Live wealth dashboard</span>
          <h2>{dashboard?.summary.portfolioName ?? activePortfolio?.name}</h2>
          <p>
            Mock market ticks refresh every few seconds through authenticated analytics APIs. The data model is ready
            for a real provider integration.
          </p>
        </div>

        <div className="live-control-panel">
          <label htmlFor="portfolio-select">Portfolio</label>
          <select
            id="portfolio-select"
            value={activePortfolioId}
            onChange={(event) => setActivePortfolioId(event.target.value)}
          >
            {portfolios.map((portfolio) => (
              <option key={portfolio.id} value={portfolio.id}>
                {portfolio.name}
              </option>
            ))}
          </select>
          <div className="live-pulse">
            <span />
            Live refresh {lastPulse ? lastPulse.toLocaleTimeString() : '-'}
          </div>
        </div>
      </section>

      {error ? <div className="form-alert">{error}</div> : null}

      <section className="kpi-grid" aria-label="Portfolio metrics">
        <article className="metric-card lift-card">
          <Banknote size={20} />
          <span>Total value</span>
          <strong>{formatCurrency(dashboard?.summary.currentMarketValue, currency)}</strong>
          <small>{dashboard?.summary.holdingCount ?? 0} holdings</small>
        </article>
        <article className="metric-card lift-card">
          <ArrowUpRight size={20} />
          <span>Unrealized P/L</span>
          <strong className={gainLossClass}>{formatCurrency(dashboard?.summary.unrealizedGainLoss, currency)}</strong>
          <small>{formatPercent(dashboard?.summary.percentageReturn)} total return</small>
        </article>
        <article className="metric-card lift-card">
          <CircleDollarSign size={20} />
          <span>Invested capital</span>
          <strong>{formatCurrency(dashboard?.summary.totalInvestedAmount, currency)}</strong>
          <small>Cost basis</small>
        </article>
        <article className="metric-card lift-card">
          <Target size={20} />
          <span>Top position</span>
          <strong>{dashboard?.summary.topHoldingSymbol ?? '-'}</strong>
          <small>{activePortfolio?.riskProfile.replace('_', ' ')} profile</small>
        </article>
      </section>

      <section className="live-ticker" aria-label="Live market ticker">
        {dashboard?.marketTicks.map((tick) => (
          <article key={tick.symbol} className="ticker-tile">
            <span>{tick.symbol}</span>
            <strong>{formatCurrencyPrecise(tick.price, currency)}</strong>
            <small className={tick.changePercent >= 0 ? 'positive' : 'negative'}>{formatPercent(tick.changePercent)}</small>
          </article>
        ))}
      </section>

      <section className="dashboard-section performance-section">
        <div className="section-heading split-heading">
          <div>
            <span className="eyebrow">Performance</span>
            <h2>12 month trajectory</h2>
          </div>
          <RefreshCw size={20} className="spin-slow" />
        </div>
        <div className="chart-frame">
          <ResponsiveContainer width="100%" height={280}>
            <AreaChart data={dashboard?.performance ?? []}>
              <defs>
                <linearGradient id="valueFill" x1="0" x2="0" y1="0" y2="1">
                  <stop offset="5%" stopColor="#14532d" stopOpacity={0.34} />
                  <stop offset="95%" stopColor="#14532d" stopOpacity={0.04} />
                </linearGradient>
              </defs>
              <CartesianGrid stroke="#e5e7eb" strokeDasharray="3 3" />
              <XAxis dataKey="date" tickFormatter={(value) => new Date(value).toLocaleDateString('en-US', { month: 'short' })} />
              <YAxis tickFormatter={(value) => `$${Math.round(Number(value) / 1000)}k`} width={54} />
              <Tooltip formatter={(value) => formatCurrency(Number(value), currency)} />
              <Area type="monotone" dataKey="value" stroke="#14532d" strokeWidth={3} fill="url(#valueFill)" />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      </section>

      <section className="dashboard-section allocation-section">
        <div className="section-heading">
          <span className="eyebrow">Asset allocation</span>
          <h2>Current mix</h2>
        </div>
        <div className="allocation-dashboard">
          <ResponsiveContainer width="100%" height={260}>
            <PieChart>
              <Pie
                data={dashboard?.allocation.byAssetType ?? []}
                dataKey="value"
                nameKey="label"
                innerRadius={58}
                outerRadius={92}
                paddingAngle={3}
              >
                {(dashboard?.allocation.byAssetType ?? []).map((entry, index) => (
                  <Cell key={entry.label} fill={COLORS[index % COLORS.length]} />
                ))}
              </Pie>
              <Tooltip formatter={(value) => formatCurrency(Number(value), currency)} />
            </PieChart>
          </ResponsiveContainer>

          <div className="allocation-list">
            {dashboard?.allocation.byAssetType.map((row, index) => (
              <div className="allocation-row" key={row.label}>
                <div>
                  <i style={{ backgroundColor: COLORS[index % COLORS.length] }} />
                  <span>{row.label}</span>
                </div>
                <strong>{formatPercent(row.percentage)}</strong>
                <progress value={row.percentage} max={100} />
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="dashboard-section insights-section">
        <div className="section-heading split-heading">
          <div>
            <span className="eyebrow">Decision intelligence</span>
            <h2>Risk and opportunity signals</h2>
          </div>
          <Radar size={22} />
        </div>
        <div className="insight-list">
          {dashboard?.insights.map((insight) => (
            <article className="insight-card" key={insight}>
              <AlertTriangle size={18} />
              <span>{insight}</span>
            </article>
          ))}
        </div>
      </section>
    </div>
  );
}
