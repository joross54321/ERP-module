-- Sales sub-modules schema (dbemployee) - run on the current database (customers already set up)
--
-- Process flow (the output of one feeds the next):
--
--   Sales Order   ->  Sales Invoice   ->  Payment                          ->  Sales Reports
--   (customer +       (Unpaid; stock     (OR No.; Cash, Card, Online or        (daily / monthly sales,
--    items;            is deducted)       Bank Transfer)                        by customer, by product,
--    Confirmed)                           Unpaid -> Partially Paid -> Paid      collections by mode)
--
-- One-to-many relationships:
--   tblsales_order     (1) ──< tblsales_order_item     (many)
--   tblsales_invoice   (1) ──< tblsales_payment        (many)   an invoice can be paid in parts
--
-- Business rules on money:
--   * Mode of payment per order: Cash, Credit or Bank Transfer. Only Credit goes on the customer's
--     account and must fit their credit limit; Cash / Bank Transfer invoices are due on the invoice date.
--   * Paying more than an invoice balance keeps the excess as the customer's advance
--     (tblcustomer.advance_balance), deducted automatically from their next invoice (advance_applied).
--
-- Registry links (picked from lists, never typed):
--   customer_code -> tblcustomer, product_code -> tblproduct, employee_id -> tblemployee
--
-- Safe to run more than once.

USE dbemployee;

-- ===== Customers: excess payments kept on account =====
ALTER TABLE tblcustomer ADD COLUMN IF NOT EXISTS advance_balance decimal(12,2) NOT NULL DEFAULT 0.00 AFTER credit_limit;

-- ===== Employees: the sales screens show the employee's name =====
ALTER TABLE tblemployee ADD COLUMN IF NOT EXISTS EmployeeName varchar(120) NULL AFTER id;
UPDATE tblemployee SET EmployeeName = Username WHERE EmployeeName IS NULL;

-- ===== Remove the dropped modules' tables (Sales Quotation and Delivery) =====
-- This deletes them and anything in them.
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS tblsales_quotation_items;
DROP TABLE IF EXISTS tblsales_quotation_item;
DROP TABLE IF EXISTS tblsales_quotation;
DROP TABLE IF EXISTS tblsales_delivery;
SET FOREIGN_KEY_CHECKS = 1;

-- ===== Product registry (prerequisite for the line items) =====
CREATE TABLE IF NOT EXISTS tblproduct (
  id int(11) NOT NULL AUTO_INCREMENT,
  product_code varchar(50) NOT NULL,
  product_name varchar(150) NOT NULL,
  unit varchar(20) NOT NULL DEFAULT 'pc',
  unit_price decimal(10,2) NOT NULL DEFAULT 0.00,
  stock_qty int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY product_code (product_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT IGNORE INTO tblproduct (product_code, product_name, unit, unit_price, stock_qty) VALUES
  ('P-0001', 'Bond Paper A4 (500 sheets)', 'ream',  250.00, 200),
  ('P-0002', 'Ballpen Black (box of 12)',  'box',    96.00, 150),
  ('P-0003', 'Printer Ink Cartridge',      'pc',    850.00,  40),
  ('P-0004', 'Stapler Heavy Duty',         'pc',    320.00,  60),
  ('P-0005', 'Office Chair',               'pc',   3500.00,  15),
  ('P-0006', 'Filing Cabinet 4-Drawer',    'unit', 7800.00,   8);

-- ===== 1. Sales Order (customer + items) =====
CREATE TABLE IF NOT EXISTS tblsales_order (
  id int(11) NOT NULL AUTO_INCREMENT,
  order_no varchar(20) NOT NULL,
  customer_code varchar(50) NOT NULL,
  payment_mode varchar(20) NOT NULL DEFAULT 'Credit', -- Cash, Credit, Bank Transfer
  employee_id int(11) NOT NULL,                     -- processed by
  order_date date NOT NULL,
  required_date date NOT NULL,
  status varchar(20) NOT NULL DEFAULT 'Confirmed',  -- Confirmed, Invoiced, Cancelled
  total_amount decimal(12,2) NOT NULL DEFAULT 0.00,
  PRIMARY KEY (id),
  UNIQUE KEY order_no (order_no),
  CONSTRAINT fk_order_customer FOREIGN KEY (customer_code) REFERENCES tblcustomer (customer_code) ON UPDATE CASCADE,
  CONSTRAINT fk_order_employee FOREIGN KEY (employee_id) REFERENCES tblemployee (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS tblsales_order_item (
  id int(11) NOT NULL AUTO_INCREMENT,
  order_id int(11) NOT NULL,                        -- parent: tblsales_order.id
  product_code varchar(50) NOT NULL,
  quantity int(11) NOT NULL,
  unit_price decimal(10,2) NOT NULL,
  discount_pct decimal(5,2) NOT NULL DEFAULT 0.00,
  line_total decimal(12,2) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_oitem_order FOREIGN KEY (order_id) REFERENCES tblsales_order (id) ON DELETE CASCADE,
  CONSTRAINT fk_oitem_product FOREIGN KEY (product_code) REFERENCES tblproduct (product_code) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Orders made by an older version of this script: remove the link to the dropped quotations
ALTER TABLE tblsales_order DROP FOREIGN KEY IF EXISTS fk_order_quotation;
ALTER TABLE tblsales_order DROP INDEX IF EXISTS uq_order_quotation;
ALTER TABLE tblsales_order DROP COLUMN IF EXISTS quotation_id;
ALTER TABLE tblsales_order ADD COLUMN IF NOT EXISTS payment_mode varchar(20) NOT NULL DEFAULT 'Credit' AFTER customer_code;
-- Orders left "Delivered" by the dropped Delivery module are ready to invoice again
UPDATE tblsales_order SET status = 'Confirmed' WHERE status = 'Delivered';

-- ===== 2. Sales Invoice (created from a Confirmed order) =====
CREATE TABLE IF NOT EXISTS tblsales_invoice (
  id int(11) NOT NULL AUTO_INCREMENT,
  invoice_no varchar(20) NOT NULL,
  order_id int(11) NOT NULL,
  invoice_date date NOT NULL,
  terms_days int(11) NOT NULL DEFAULT 30,
  due_date date NOT NULL,
  subtotal decimal(12,2) NOT NULL,
  vat_amount decimal(12,2) NOT NULL,
  total_amount decimal(12,2) NOT NULL,
  advance_applied decimal(12,2) NOT NULL DEFAULT 0.00, -- customer's advance deducted from this invoice
  status varchar(20) NOT NULL DEFAULT 'Unpaid',     -- Unpaid, Partially Paid, Paid, Void
  PRIMARY KEY (id),
  UNIQUE KEY invoice_no (invoice_no),
  KEY ix_invoice_order (order_id),                  -- a Void invoice may be re-issued
  CONSTRAINT fk_invoice_order FOREIGN KEY (order_id) REFERENCES tblsales_order (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

ALTER TABLE tblsales_invoice ADD COLUMN IF NOT EXISTS advance_applied decimal(12,2) NOT NULL DEFAULT 0.00 AFTER total_amount;

-- ===== 3. Payment / Collection (against an Unpaid or Partially Paid invoice) =====
CREATE TABLE IF NOT EXISTS tblsales_payment (
  id int(11) NOT NULL AUTO_INCREMENT,
  payment_no varchar(20) NOT NULL,                  -- OR No. (official receipt)
  invoice_id int(11) NOT NULL,                      -- parent: tblsales_invoice.id
  payment_date date NOT NULL,
  payment_mode varchar(30) NOT NULL,                -- Cash, Card, Online (GCash/Maya), Bank Transfer
  reference_no varchar(50) DEFAULT NULL,            -- required for every type except Cash
  amount decimal(12,2) NOT NULL,
  excess_amount decimal(12,2) NOT NULL DEFAULT 0.00, -- part above the balance, added to the customer's advance
  employee_id int(11) NOT NULL,                     -- received by
  status varchar(20) NOT NULL DEFAULT 'Posted',     -- Posted, Void
  remarks varchar(255) DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY payment_no (payment_no),
  KEY ix_payment_invoice (invoice_id),
  CONSTRAINT fk_payment_invoice FOREIGN KEY (invoice_id) REFERENCES tblsales_invoice (id),
  CONSTRAINT fk_payment_employee FOREIGN KEY (employee_id) REFERENCES tblemployee (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

ALTER TABLE tblsales_payment ADD COLUMN IF NOT EXISTS excess_amount decimal(12,2) NOT NULL DEFAULT 0.00 AFTER amount;

-- ===== 4. Sales Reports: no tables of its own - it reads tblsales_invoice, tblsales_order_item and tblsales_payment =====
