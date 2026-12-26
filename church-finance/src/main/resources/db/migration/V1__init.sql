-- V1: Financial Categories, Transactions & Budgets

CREATE TABLE financial_categories (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL
);

CREATE TABLE financial_transactions (
    id UUID PRIMARY KEY,
    scope_type VARCHAR(30) NOT NULL,
    scope_id UUID NOT NULL,
    category_id UUID NOT NULL REFERENCES financial_categories(id),
    transaction_type VARCHAR(20) NOT NULL,
    amount NUMERIC(12, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'EUR',
    transaction_date DATE NOT NULL DEFAULT CURRENT_DATE,
    receipt_url VARCHAR(500) NULL,
    description TEXT NULL,
    recorded_by_user_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE budgets (
    id UUID PRIMARY KEY,
    scope_type VARCHAR(30) NOT NULL,
    scope_id UUID NOT NULL,
    period_label VARCHAR(50) NOT NULL,
    planned_amount NUMERIC(12, 2) NOT NULL
);

INSERT INTO financial_categories (id, name, type) VALUES
    ('22222222-2222-2222-2222-222222222201', 'Offrandes', 'INCOME'),
    ('22222222-2222-2222-2222-222222222202', 'Dîmes & contributions', 'INCOME'),
    ('22222222-2222-2222-2222-222222222203', 'Dons spéciaux', 'INCOME'),
    ('22222222-2222-2222-2222-222222222204', 'Location salle / charges', 'EXPENSE'),
    ('22222222-2222-2222-2222-222222222205', 'Matériel & logistique', 'EXPENSE'),
    ('22222222-2222-2222-2222-222222222206', 'Aide sociale & accueil', 'EXPENSE');
