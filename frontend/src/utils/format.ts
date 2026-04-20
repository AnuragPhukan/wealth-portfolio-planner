export function formatCurrency(value: number | undefined, currency = 'USD') {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency,
    maximumFractionDigits: 0
  }).format(value ?? 0);
}

export function formatCurrencyPrecise(value: number | undefined, currency = 'USD') {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency,
    maximumFractionDigits: 2
  }).format(value ?? 0);
}

export function formatPercent(value: number | undefined) {
  return `${(value ?? 0).toFixed(2)}%`;
}

export function formatNumber(value: number | undefined, maximumFractionDigits = 2) {
  return new Intl.NumberFormat('en-US', { maximumFractionDigits }).format(value ?? 0);
}
