import { BriefcaseBusiness, Plus, ReceiptText, WalletCards } from 'lucide-react';
import { FormEvent, useCallback, useEffect, useMemo, useState } from 'react';
import { apiErrorMessage } from '../api/client';
import {
  AssetType,
  createHolding,
  createPortfolio,
  createTransaction,
  fetchHoldings,
  fetchPortfolios,
  fetchTransactions,
  Holding,
  HoldingPayload,
  Portfolio,
  PortfolioTransaction,
  RiskProfile,
  TransactionType
} from '../api/portfolio';
import { Button } from '../components/ui/Button';
import { TextField } from '../components/ui/TextField';
import { formatCurrency, formatCurrencyPrecise, formatNumber, formatPercent } from '../utils/format';

const assetTypes: AssetType[] = ['STOCK', 'ETF', 'CRYPTO', 'BOND', 'CASH', 'MUTUAL_FUND'];
const riskProfiles: RiskProfile[] = ['CONSERVATIVE', 'BALANCED', 'GROWTH', 'AGGRESSIVE'];
const transactionTypes: TransactionType[] = ['BUY', 'SELL', 'DEPOSIT', 'WITHDRAWAL'];

const initialHolding: HoldingPayload = {
  assetSymbol: 'MSFT',
  assetName: 'Microsoft Corporation',
  assetType: 'STOCK',
  quantity: 25,
  averageBuyPrice: 310,
  currentPrice: 425,
  currency: 'USD',
  sector: 'Technology',
  region: 'North America'
};

export function PortfolioPage() {
  const [portfolios, setPortfolios] = useState<Portfolio[]>([]);
  const [activePortfolioId, setActivePortfolioId] = useState('');
  const [holdings, setHoldings] = useState<Holding[]>([]);
  const [transactions, setTransactions] = useState<PortfolioTransaction[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [status, setStatus] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  const [portfolioName, setPortfolioName] = useState('Retirement Strategy');
  const [baseCurrency, setBaseCurrency] = useState('USD');
  const [riskProfile, setRiskProfile] = useState<RiskProfile>('BALANCED');
  const [holdingDraft, setHoldingDraft] = useState<HoldingPayload>(initialHolding);
  const [transactionType, setTransactionType] = useState<TransactionType>('BUY');
  const [transactionQuantity, setTransactionQuantity] = useState(10);
  const [transactionPrice, setTransactionPrice] = useState(100);
  const [transactionFees, setTransactionFees] = useState(4.95);
  const [transactionDate, setTransactionDate] = useState(new Date().toISOString().slice(0, 10));

  const activePortfolio = useMemo(
    () => portfolios.find((portfolio) => portfolio.id === activePortfolioId),
    [portfolios, activePortfolioId]
  );

  const selectedTransactionSymbol = holdingDraft.assetSymbol || holdings[0]?.assetSymbol || 'AAPL';
  const currency = activePortfolio?.baseCurrency ?? 'USD';

  const loadPortfolios = useCallback(async () => {
    const data = await fetchPortfolios();
    setPortfolios(data);
    setActivePortfolioId((current) => current || data[0]?.id || '');
  }, []);

  const loadPortfolioData = useCallback(async (portfolioId: string) => {
    if (!portfolioId) {
      setHoldings([]);
      setTransactions([]);
      return;
    }

    const [holdingData, transactionData] = await Promise.all([
      fetchHoldings(portfolioId),
      fetchTransactions(portfolioId)
    ]);
    setHoldings(holdingData);
    setTransactions(transactionData);
  }, []);

  async function refreshAll(nextPortfolioId = activePortfolioId) {
    const data = await fetchPortfolios();
    setPortfolios(data);
    const resolvedId = nextPortfolioId || data[0]?.id || '';
    setActivePortfolioId(resolvedId);
    await loadPortfolioData(resolvedId);
  }

  useEffect(() => {
    loadPortfolios()
      .catch((err) => setError(apiErrorMessage(err)))
      .finally(() => setIsLoading(false));
  }, [loadPortfolios]);

  useEffect(() => {
    if (!activePortfolioId) {
      return;
    }
    loadPortfolioData(activePortfolioId).catch((err) => setError(apiErrorMessage(err)));
  }, [activePortfolioId, loadPortfolioData]);

  async function handleCreatePortfolio(event: FormEvent) {
    event.preventDefault();
    setError(null);
    setStatus(null);
    try {
      const created = await createPortfolio({ name: portfolioName, baseCurrency, riskProfile });
      await refreshAll(created.id);
      setStatus('Portfolio created');
    } catch (err) {
      setError(apiErrorMessage(err));
    }
  }

  async function handleCreateHolding(event: FormEvent) {
    event.preventDefault();
    if (!activePortfolioId) {
      return;
    }
    setError(null);
    setStatus(null);
    try {
      await createHolding(activePortfolioId, holdingDraft);
      await refreshAll(activePortfolioId);
      setStatus('Holding added');
    } catch (err) {
      setError(apiErrorMessage(err));
    }
  }

  async function handleCreateTransaction(event: FormEvent) {
    event.preventDefault();
    if (!activePortfolioId) {
      return;
    }
    setError(null);
    setStatus(null);
    try {
      await createTransaction(activePortfolioId, {
        assetSymbol: selectedTransactionSymbol,
        type: transactionType,
        quantity: transactionQuantity,
        unitPrice: transactionPrice,
        fees: transactionFees,
        transactionDate
      });
      await refreshAll(activePortfolioId);
      setStatus('Transaction recorded');
    } catch (err) {
      setError(apiErrorMessage(err));
    }
  }

  function updateHolding<K extends keyof HoldingPayload>(key: K, value: HoldingPayload[K]) {
    setHoldingDraft((current) => ({ ...current, [key]: value }));
  }

  if (isLoading) {
    return <div className="dashboard-section">Loading portfolios...</div>;
  }

  return (
    <div className="portfolio-workspace animated-entry">
      <section className="market-hero compact-hero">
        <div>
          <span className="eyebrow">Portfolio operations</span>
          <h2>Manage investments and events</h2>
          <p>Create portfolios, add real holdings, and capture transactions that feed the analytics dashboard.</p>
        </div>
        <div className="live-control-panel">
          <label htmlFor="active-portfolio">Active portfolio</label>
          <select
            id="active-portfolio"
            value={activePortfolioId}
            onChange={(event) => setActivePortfolioId(event.target.value)}
          >
            {portfolios.map((portfolio) => (
              <option key={portfolio.id} value={portfolio.id}>
                {portfolio.name}
              </option>
            ))}
          </select>
        </div>
      </section>

      {error ? <div className="form-alert">{error}</div> : null}
      {status ? <div className="form-success">{status}</div> : null}

      <section className="kpi-grid">
        <article className="metric-card lift-card">
          <BriefcaseBusiness size={20} />
          <span>Portfolio value</span>
          <strong>{formatCurrency(activePortfolio?.currentMarketValue, currency)}</strong>
          <small>{formatPercent(activePortfolio?.percentageReturn)} total return</small>
        </article>
        <article className="metric-card lift-card">
          <WalletCards size={20} />
          <span>Invested capital</span>
          <strong>{formatCurrency(activePortfolio?.totalInvestedAmount, currency)}</strong>
          <small>{holdings.length} holdings</small>
        </article>
        <article className="metric-card lift-card">
          <ReceiptText size={20} />
          <span>Transactions</span>
          <strong>{transactions.length}</strong>
          <small>Newest first</small>
        </article>
        <article className="metric-card lift-card">
          <Plus size={20} />
          <span>Risk profile</span>
          <strong>{activePortfolio?.riskProfile ?? '-'}</strong>
          <small>{currency} base currency</small>
        </article>
      </section>

      <div className="portfolio-forms-grid">
        <form className="dashboard-section form-stack" onSubmit={handleCreatePortfolio}>
          <div className="section-heading">
            <span className="eyebrow">Create</span>
            <h2>New portfolio</h2>
          </div>
          <TextField label="Name" value={portfolioName} onChange={(event) => setPortfolioName(event.target.value)} required />
          <TextField label="Base currency" value={baseCurrency} onChange={(event) => setBaseCurrency(event.target.value.toUpperCase())} maxLength={3} required />
          <label className="field">
            <span>Risk profile</span>
            <select value={riskProfile} onChange={(event) => setRiskProfile(event.target.value as RiskProfile)}>
              {riskProfiles.map((profile) => <option key={profile}>{profile}</option>)}
            </select>
          </label>
          <Button type="submit">Create portfolio</Button>
        </form>

        <form className="dashboard-section form-stack" onSubmit={handleCreateHolding}>
          <div className="section-heading">
            <span className="eyebrow">Holding</span>
            <h2>Add asset</h2>
          </div>
          <div className="two-column-fields">
            <TextField label="Symbol" value={holdingDraft.assetSymbol} onChange={(event) => updateHolding('assetSymbol', event.target.value.toUpperCase())} required />
            <TextField label="Name" value={holdingDraft.assetName} onChange={(event) => updateHolding('assetName', event.target.value)} required />
          </div>
          <div className="two-column-fields">
            <label className="field">
              <span>Asset type</span>
              <select value={holdingDraft.assetType} onChange={(event) => updateHolding('assetType', event.target.value as AssetType)}>
                {assetTypes.map((type) => <option key={type}>{type}</option>)}
              </select>
            </label>
            <TextField label="Currency" value={holdingDraft.currency} onChange={(event) => updateHolding('currency', event.target.value.toUpperCase())} maxLength={3} required />
          </div>
          <div className="three-column-fields">
            <TextField label="Quantity" type="number" step="0.000001" value={holdingDraft.quantity} onChange={(event) => updateHolding('quantity', Number(event.target.value))} required />
            <TextField label="Average price" type="number" step="0.01" value={holdingDraft.averageBuyPrice} onChange={(event) => updateHolding('averageBuyPrice', Number(event.target.value))} required />
            <TextField label="Current price" type="number" step="0.01" value={holdingDraft.currentPrice} onChange={(event) => updateHolding('currentPrice', Number(event.target.value))} required />
          </div>
          <div className="two-column-fields">
            <TextField label="Sector" value={holdingDraft.sector} onChange={(event) => updateHolding('sector', event.target.value)} />
            <TextField label="Region" value={holdingDraft.region} onChange={(event) => updateHolding('region', event.target.value)} />
          </div>
          <Button type="submit" disabled={!activePortfolioId}>Add holding</Button>
        </form>

        <form className="dashboard-section form-stack" onSubmit={handleCreateTransaction}>
          <div className="section-heading">
            <span className="eyebrow">Events</span>
            <h2>Record transaction</h2>
          </div>
          <TextField label="Symbol" value={selectedTransactionSymbol} onChange={(event) => updateHolding('assetSymbol', event.target.value.toUpperCase())} required />
          <div className="two-column-fields">
            <label className="field">
              <span>Type</span>
              <select value={transactionType} onChange={(event) => setTransactionType(event.target.value as TransactionType)}>
                {transactionTypes.map((type) => <option key={type}>{type}</option>)}
              </select>
            </label>
            <TextField label="Date" type="date" value={transactionDate} onChange={(event) => setTransactionDate(event.target.value)} required />
          </div>
          <div className="three-column-fields">
            <TextField label="Quantity" type="number" step="0.000001" value={transactionQuantity} onChange={(event) => setTransactionQuantity(Number(event.target.value))} required />
            <TextField label="Unit price" type="number" step="0.01" value={transactionPrice} onChange={(event) => setTransactionPrice(Number(event.target.value))} required />
            <TextField label="Fees" type="number" step="0.01" value={transactionFees} onChange={(event) => setTransactionFees(Number(event.target.value))} required />
          </div>
          <Button type="submit" disabled={!activePortfolioId}>Record transaction</Button>
        </form>
      </div>

      <section className="dashboard-section">
        <div className="section-heading split-heading">
          <div>
            <span className="eyebrow">Holdings</span>
            <h2>Position book</h2>
          </div>
          <span className="table-count">{holdings.length} rows</span>
        </div>
        <div className="table-scroll">
          <table className="data-table">
            <thead>
              <tr>
                <th>Symbol</th>
                <th>Name</th>
                <th>Type</th>
                <th>Qty</th>
                <th>Price</th>
                <th>Market value</th>
                <th>P/L</th>
              </tr>
            </thead>
            <tbody>
              {holdings.map((holding) => (
                <tr key={holding.id}>
                  <td><strong>{holding.assetSymbol}</strong></td>
                  <td>{holding.assetName}</td>
                  <td>{holding.assetType}</td>
                  <td>{formatNumber(holding.quantity, 6)}</td>
                  <td>{formatCurrencyPrecise(holding.currentPrice, holding.currency)}</td>
                  <td>{formatCurrency(holding.marketValue, holding.currency)}</td>
                  <td className={holding.gainLoss >= 0 ? 'positive' : 'negative'}>{formatCurrency(holding.gainLoss, holding.currency)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      <section className="dashboard-section">
        <div className="section-heading split-heading">
          <div>
            <span className="eyebrow">Activity</span>
            <h2>Transactions</h2>
          </div>
          <span className="table-count">{transactions.length} rows</span>
        </div>
        <div className="table-scroll">
          <table className="data-table">
            <thead>
              <tr>
                <th>Date</th>
                <th>Symbol</th>
                <th>Type</th>
                <th>Qty</th>
                <th>Unit price</th>
                <th>Fees</th>
              </tr>
            </thead>
            <tbody>
              {transactions.map((transaction) => (
                <tr key={transaction.id}>
                  <td>{new Date(transaction.transactionDate).toLocaleDateString()}</td>
                  <td><strong>{transaction.assetSymbol}</strong></td>
                  <td>{transaction.type}</td>
                  <td>{formatNumber(transaction.quantity, 6)}</td>
                  <td>{formatCurrencyPrecise(transaction.unitPrice, currency)}</td>
                  <td>{formatCurrencyPrecise(transaction.fees, currency)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
