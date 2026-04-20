import { apiClient } from './client';

export type RiskProfile = 'CONSERVATIVE' | 'BALANCED' | 'GROWTH' | 'AGGRESSIVE';
export type AssetType = 'STOCK' | 'ETF' | 'CRYPTO' | 'BOND' | 'CASH' | 'MUTUAL_FUND';
export type TransactionType = 'BUY' | 'SELL' | 'DEPOSIT' | 'WITHDRAWAL';

export type Portfolio = {
  id: string;
  name: string;
  baseCurrency: string;
  riskProfile: RiskProfile;
  totalInvestedAmount: number;
  currentMarketValue: number;
  unrealizedGainLoss: number;
  percentageReturn: number;
  createdAt: string;
  updatedAt: string;
};

export type Holding = {
  id: string;
  portfolioId: string;
  assetSymbol: string;
  assetName: string;
  assetType: AssetType;
  quantity: number;
  averageBuyPrice: number;
  currentPrice: number;
  currency: string;
  sector: string;
  region: string;
  investedAmount: number;
  marketValue: number;
  gainLoss: number;
  returnPercent: number;
  createdAt: string;
  updatedAt: string;
};

export type PortfolioTransaction = {
  id: string;
  portfolioId: string;
  assetSymbol: string;
  type: TransactionType;
  quantity: number;
  unitPrice: number;
  fees: number;
  transactionDate: string;
  createdAt: string;
};

export type PortfolioPayload = {
  name: string;
  baseCurrency: string;
  riskProfile: RiskProfile;
};

export type HoldingPayload = {
  assetSymbol: string;
  assetName: string;
  assetType: AssetType;
  quantity: number;
  averageBuyPrice: number;
  currentPrice: number;
  currency: string;
  sector: string;
  region: string;
};

export type TransactionPayload = {
  assetSymbol: string;
  type: TransactionType;
  quantity: number;
  unitPrice: number;
  fees: number;
  transactionDate: string;
};

export type PortfolioSummary = {
  portfolioId: string;
  portfolioName: string;
  baseCurrency: string;
  totalInvestedAmount: number;
  currentMarketValue: number;
  unrealizedGainLoss: number;
  percentageReturn: number;
  holdingCount: number;
  topHoldingSymbol: string;
  lastUpdated: string;
};

export type AllocationSlice = {
  label: string;
  value: number;
  percentage: number;
};

export type AllocationResponse = {
  portfolioId: string;
  byAssetType: AllocationSlice[];
  bySector: AllocationSlice[];
  byRegion: AllocationSlice[];
};

export type PerformancePoint = {
  date: string;
  value: number;
};

export type LiveMarketTick = {
  symbol: string;
  name: string;
  price: number;
  changePercent: number;
  marketValue: number;
};

export type LiveDashboard = {
  summary: PortfolioSummary;
  allocation: AllocationResponse;
  performance: PerformancePoint[];
  marketTicks: LiveMarketTick[];
  insights: string[];
  generatedAt: string;
};

export async function fetchPortfolios() {
  const { data } = await apiClient.get<Portfolio[]>('/portfolios');
  return data;
}

export async function createPortfolio(payload: PortfolioPayload) {
  const { data } = await apiClient.post<Portfolio>('/portfolios', payload);
  return data;
}

export async function fetchHoldings(portfolioId: string) {
  const { data } = await apiClient.get<Holding[]>(`/portfolios/${portfolioId}/holdings`);
  return data;
}

export async function createHolding(portfolioId: string, payload: HoldingPayload) {
  const { data } = await apiClient.post<Holding>(`/portfolios/${portfolioId}/holdings`, payload);
  return data;
}

export async function fetchTransactions(portfolioId: string) {
  const { data } = await apiClient.get<PortfolioTransaction[]>(`/portfolios/${portfolioId}/transactions`);
  return data;
}

export async function createTransaction(portfolioId: string, payload: TransactionPayload) {
  const { data } = await apiClient.post<PortfolioTransaction>(`/portfolios/${portfolioId}/transactions`, payload);
  return data;
}

export async function fetchLiveDashboard(portfolioId: string) {
  const { data } = await apiClient.get<LiveDashboard>(`/analytics/live-dashboard/${portfolioId}`);
  return data;
}
