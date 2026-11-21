CREATE TABLE organizations (
  id UUID PRIMARY KEY, name VARCHAR(160) NOT NULL, slug VARCHAR(180) NOT NULL UNIQUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE branches (
  id UUID PRIMARY KEY, organization_id UUID NOT NULL REFERENCES organizations(id),
  name VARCHAR(120) NOT NULL, currency VARCHAR(3) NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (id, organization_id)
);
CREATE INDEX idx_branches_org ON branches(organization_id);
CREATE TABLE app_users (
  id UUID PRIMARY KEY, organization_id UUID NOT NULL REFERENCES organizations(id), branch_id UUID NOT NULL,
  name VARCHAR(120) NOT NULL, email VARCHAR(254) NOT NULL, password_hash VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL CHECK (role IN ('OWNER','MANAGER','CASHIER')), active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(), UNIQUE (organization_id,email),
  FOREIGN KEY (branch_id,organization_id) REFERENCES branches(id,organization_id)
);
CREATE TABLE menu_categories (
  id UUID PRIMARY KEY, branch_id UUID NOT NULL REFERENCES branches(id), name VARCHAR(100) NOT NULL,
  sort_order INTEGER NOT NULL DEFAULT 0, active BOOLEAN NOT NULL DEFAULT TRUE,
  UNIQUE (branch_id,name)
);
CREATE TABLE menu_items (
  id UUID PRIMARY KEY, category_id UUID NOT NULL REFERENCES menu_categories(id), name VARCHAR(120) NOT NULL,
  description VARCHAR(500), price NUMERIC(12,2) NOT NULL CHECK(price >= 0), available BOOLEAN NOT NULL DEFAULT TRUE,
  UNIQUE (category_id,name)
);
CREATE TABLE orders (
  id UUID PRIMARY KEY, organization_id UUID NOT NULL, branch_id UUID NOT NULL, created_by UUID NOT NULL REFERENCES app_users(id),
  currency VARCHAR(3) NOT NULL, subtotal NUMERIC(12,2) NOT NULL, tax NUMERIC(12,2) NOT NULL, total NUMERIC(12,2) NOT NULL,
  status VARCHAR(20) NOT NULL CHECK(status IN ('OPEN','PAID','CANCELLED')), created_at TIMESTAMPTZ NOT NULL,
  FOREIGN KEY (branch_id,organization_id) REFERENCES branches(id,organization_id),
  UNIQUE (id,branch_id,organization_id)
);
CREATE INDEX idx_orders_branch_created ON orders(branch_id,created_at);
CREATE INDEX idx_orders_org_created ON orders(organization_id,created_at);
CREATE TABLE order_lines (
  id UUID PRIMARY KEY, order_id UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE, menu_item_id UUID NOT NULL REFERENCES menu_items(id),
  item_name VARCHAR(120) NOT NULL, quantity INTEGER NOT NULL CHECK(quantity > 0), unit_price NUMERIC(12,2) NOT NULL,
  line_total NUMERIC(12,2) NOT NULL
);
CREATE TABLE payments (
  id UUID PRIMARY KEY, organization_id UUID NOT NULL, branch_id UUID NOT NULL, order_id UUID NOT NULL,
  amount NUMERIC(12,2) NOT NULL CHECK(amount > 0), method VARCHAR(20) NOT NULL CHECK(method IN ('CASH','CARD','UPI','OTHER')),
  reference VARCHAR(120), paid_at TIMESTAMPTZ NOT NULL,
  FOREIGN KEY (branch_id,organization_id) REFERENCES branches(id,organization_id),
  FOREIGN KEY (order_id,branch_id,organization_id) REFERENCES orders(id,branch_id,organization_id)
);
CREATE INDEX idx_payments_branch_paid ON payments(branch_id,paid_at);
