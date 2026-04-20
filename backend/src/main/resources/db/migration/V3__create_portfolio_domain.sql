CREATE TABLE portfolios (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL,
    base_currency VARCHAR(3) NOT NULL,
    risk_profile VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX ix_portfolios_user_id ON portfolios(user_id);

CREATE TABLE asset_holdings (
    id UUID PRIMARY KEY,
    portfolio_id UUID NOT NULL REFERENCES portfolios(id) ON DELETE CASCADE,
    asset_symbol VARCHAR(32) NOT NULL,
    asset_name VARCHAR(160) NOT NULL,
    asset_type VARCHAR(32) NOT NULL,
    quantity NUMERIC(20, 6) NOT NULL,
    average_buy_price NUMERIC(20, 4) NOT NULL,
    current_price NUMERIC(20, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    sector VARCHAR(80),
    region VARCHAR(80),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX ix_asset_holdings_portfolio_id ON asset_holdings(portfolio_id);
CREATE INDEX ix_asset_holdings_symbol ON asset_holdings(asset_symbol);

CREATE TABLE transactions (
    id UUID PRIMARY KEY,
    portfolio_id UUID NOT NULL REFERENCES portfolios(id) ON DELETE CASCADE,
    asset_symbol VARCHAR(32) NOT NULL,
    type VARCHAR(32) NOT NULL,
    quantity NUMERIC(20, 6) NOT NULL,
    unit_price NUMERIC(20, 4) NOT NULL,
    fees NUMERIC(20, 4) NOT NULL,
    transaction_date DATE NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX ix_transactions_portfolio_id ON transactions(portfolio_id);
CREATE INDEX ix_transactions_date ON transactions(transaction_date);

INSERT INTO portfolios (id, user_id, name, base_currency, risk_profile, created_at, updated_at)
SELECT
    '33333333-3333-3333-3333-333333333333',
    '11111111-1111-1111-1111-111111111111',
    'Global Growth Portfolio',
    'USD',
    'GROWTH',
    NOW(),
    NOW()
WHERE EXISTS (SELECT 1 FROM users WHERE id = '11111111-1111-1111-1111-111111111111')
  AND NOT EXISTS (SELECT 1 FROM portfolios WHERE id = '33333333-3333-3333-3333-333333333333');

INSERT INTO asset_holdings (
    id, portfolio_id, asset_symbol, asset_name, asset_type, quantity,
    average_buy_price, current_price, currency, sector, region, created_at, updated_at
)
VALUES
    ('44444444-4444-4444-4444-444444444441', '33333333-3333-3333-3333-333333333333', 'AAPL', 'Apple Inc.', 'STOCK', 45.000000, 168.4000, 211.5000, 'USD', 'Technology', 'North America', NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444442', '33333333-3333-3333-3333-333333333333', 'GS', 'Goldman Sachs Group Inc.', 'STOCK', 60.000000, 322.0000, 423.1500, 'USD', 'Financials', 'North America', NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444443', '33333333-3333-3333-3333-333333333333', 'VTI', 'Vanguard Total Stock Market ETF', 'ETF', 110.000000, 218.0000, 262.6000, 'USD', 'Diversified Equity', 'North America', NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444444', '33333333-3333-3333-3333-333333333333', 'BND', 'Vanguard Total Bond Market ETF', 'BOND', 190.000000, 72.0000, 71.2000, 'USD', 'Fixed Income', 'North America', NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444445', '33333333-3333-3333-3333-333333333333', 'BTC', 'Bitcoin', 'CRYPTO', 0.650000, 38500.0000, 67000.0000, 'USD', 'Digital Assets', 'Global', NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444446', '33333333-3333-3333-3333-333333333333', 'CASH', 'USD Cash Reserve', 'CASH', 15000.000000, 1.0000, 1.0000, 'USD', 'Liquidity', 'North America', NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

INSERT INTO transactions (
    id, portfolio_id, asset_symbol, type, quantity, unit_price, fees, transaction_date, created_at
)
VALUES
    ('55555555-5555-5555-5555-555555555551', '33333333-3333-3333-3333-333333333333', 'AAPL', 'BUY', 45.000000, 168.4000, 4.9500, CURRENT_DATE - 300, NOW()),
    ('55555555-5555-5555-5555-555555555552', '33333333-3333-3333-3333-333333333333', 'GS', 'BUY', 60.000000, 322.0000, 6.9500, CURRENT_DATE - 240, NOW()),
    ('55555555-5555-5555-5555-555555555553', '33333333-3333-3333-3333-333333333333', 'VTI', 'BUY', 110.000000, 218.0000, 3.9500, CURRENT_DATE - 210, NOW()),
    ('55555555-5555-5555-5555-555555555554', '33333333-3333-3333-3333-333333333333', 'BND', 'BUY', 190.000000, 72.0000, 2.9500, CURRENT_DATE - 190, NOW()),
    ('55555555-5555-5555-5555-555555555555', '33333333-3333-3333-3333-333333333333', 'BTC', 'BUY', 0.650000, 38500.0000, 18.0000, CURRENT_DATE - 120, NOW()),
    ('55555555-5555-5555-5555-555555555556', '33333333-3333-3333-3333-333333333333', 'CASH', 'DEPOSIT', 15000.000000, 1.0000, 0.0000, CURRENT_DATE - 45, NOW())
ON CONFLICT (id) DO NOTHING;
