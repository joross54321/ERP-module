-- ERP Sales Module - full database with sample data (dbemployee)
-- WARNING: drops and recreates every table below, replacing what is in them.
--
--   Registries : tblemployee, tblcustomer (+ tblcustomer_contact, tblcustomer_address), tblproduct
--   Sales flow : tblsales_order (+ tblsales_order_item) -> tblsales_invoice -> tblsales_payment
--   Reports    : read tblsales_invoice, tblsales_order_item, tblsales_payment (no table of their own)
--
-- Business rules on money:
--   * Mode of payment per order: Cash, Credit or Bank Transfer. Only Credit goes on the customer's
--     account and must fit their credit limit; Cash / Bank Transfer invoices are due on the invoice date.
--   * Paying more than an invoice balance keeps the excess as the customer's advance
--     (tblcustomer.advance_balance), deducted automatically from their next invoice (advance_applied).

CREATE DATABASE IF NOT EXISTS dbemployee CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE dbemployee;

-- phpMyAdmin: untick "Enable foreign key checks" under the SQL box before clicking Go.
-- Children are dropped before their parents.
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS tblsales_payment;
DROP TABLE IF EXISTS tblsales_invoice;
DROP TABLE IF EXISTS tblsales_delivery;
DROP TABLE IF EXISTS tblsales_order_item;
DROP TABLE IF EXISTS tblsales_order;
DROP TABLE IF EXISTS tblsales_quotation_items;
DROP TABLE IF EXISTS tblsales_quotation_item;
DROP TABLE IF EXISTS tblsales_quotation;
DROP TABLE IF EXISTS tblproduct;
DROP TABLE IF EXISTS tblcustomer_address;
DROP TABLE IF EXISTS tblcustomer_contact;
DROP TABLE IF EXISTS tblcustomer;
DROP TABLE IF EXISTS tblemployee;
SET FOREIGN_KEY_CHECKS = 1;

-- ================= Registries =================

CREATE TABLE tblemployee (
  id int(11) NOT NULL AUTO_INCREMENT,
  EmployeeName varchar(120) DEFAULT NULL,
  Username varchar(255) NOT NULL,
  Password varchar(255) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY Username (Username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO tblemployee (id, EmployeeName, Username, Password) VALUES
(1, 'Administrator',  'admin',   '1234'),
(2, 'Maria Santos',   'maria',   '1234'),
(3, 'Juan Dela Cruz', 'juan',    '1234');

CREATE TABLE tblcustomer (
  id int(11) NOT NULL AUTO_INCREMENT,
  customer_code varchar(50) NOT NULL,
  customer_name varchar(150) NOT NULL,
  credit_limit decimal(10,2) DEFAULT 0.00,
  advance_balance decimal(12,2) NOT NULL DEFAULT 0.00, -- excess payments kept on account
  PRIMARY KEY (id),
  UNIQUE KEY customer_code (customer_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- C-0001 overpaid SI-0001 by 300.00 (see OR-0002): it is kept as advance and will be
-- deducted automatically when her Confirmed order SO-0004 is invoiced
INSERT INTO tblcustomer (id, customer_code, customer_name, credit_limit, advance_balance) VALUES
(1, 'C-0001', 'Aling Nena Sari-Sari Store', 20000.00, 300.00),
(2, 'C-0002', 'Mang Tonyo Grocery',         30000.00,   0.00),
(3, 'C-0003', 'Kainan ni Juan',             15000.00,   0.00);

CREATE TABLE tblcustomer_contact (
  id int(11) NOT NULL AUTO_INCREMENT,
  customer_code varchar(50) NOT NULL,
  contact_type varchar(20) NOT NULL,              -- Mobile, Office, Home, Other
  phone varchar(50) DEFAULT NULL,
  email varchar(100) DEFAULT NULL,
  is_default tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uq_customer_contact_type (customer_code, contact_type),
  CONSTRAINT fk_contact_customer FOREIGN KEY (customer_code)
    REFERENCES tblcustomer (customer_code) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO tblcustomer_contact (customer_code, contact_type, phone, email, is_default) VALUES
('C-0001', 'Mobile', '09171234567', 'nena.store@gmail.com',  1),
('C-0002', 'Mobile', '09181112233', 'tonyo.grocery@gmail.com', 1),
('C-0002', 'Office', '0332345678',  'orders@tonyogrocery.ph', 0),
('C-0003', 'Mobile', '09209876543', 'kainannijuan@gmail.com', 1);

CREATE TABLE tblcustomer_address (
  id int(11) NOT NULL AUTO_INCREMENT,
  customer_code varchar(50) NOT NULL,
  address_type varchar(20) NOT NULL,              -- Home, Billing, Delivery, Office
  street varchar(150) NOT NULL,
  city varchar(80) NOT NULL DEFAULT '',
  province varchar(80) DEFAULT NULL,
  is_default tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uq_customer_address_type (customer_code, address_type),
  CONSTRAINT fk_address_customer FOREIGN KEY (customer_code)
    REFERENCES tblcustomer (customer_code) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO tblcustomer_address (customer_code, address_type, street, city, province, is_default) VALUES
('C-0001', 'Home',     '12 Rizal St., Brgy. San Jose', 'Iloilo City', 'Iloilo', 1),
('C-0002', 'Office',   '45 Delgado St.',               'Iloilo City', 'Iloilo', 1),
('C-0002', 'Delivery', 'Warehouse 3, Diversion Road',  'Mandurriao',  'Iloilo', 0),
('C-0003', 'Office',   '8 Quezon St.',                 'Jaro',        'Iloilo', 1);

CREATE TABLE tblproduct (
  id int(11) NOT NULL AUTO_INCREMENT,
  product_code varchar(50) NOT NULL,
  product_name varchar(150) NOT NULL,
  unit varchar(20) NOT NULL DEFAULT 'pc',
  unit_price decimal(10,2) NOT NULL DEFAULT 0.00,   -- VAT-exclusive
  stock_qty int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY product_code (product_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- stock_qty is what is left after the invoiced sample orders below
INSERT INTO tblproduct (id, product_code, product_name, unit, unit_price, stock_qty) VALUES
(1, 'P-0001', 'Rice 25kg',                      'pack',  1350.00, 48),
(2, 'P-0002', 'Canned Sardines (box of 50)',    'box',    950.00, 38),
(3, 'P-0003', 'Cooking Oil 1L (case of 12)',    'box',   1020.00, 27),
(4, 'P-0004', 'Instant Noodles (box of 72)',    'box',    780.00, 56),
(5, 'P-0005', 'White Sugar 50kg',               'pack',  3250.00, 19),
(6, 'P-0006', 'Coffee 3-in-1 (pack of 30)',     'pack',   210.00, 95);

-- ================= 1. Sales Order (1) --< items (many) =================

CREATE TABLE tblsales_order (
  id int(11) NOT NULL AUTO_INCREMENT,
  order_no varchar(20) NOT NULL,
  customer_code varchar(50) NOT NULL,
  payment_mode varchar(20) NOT NULL DEFAULT 'Credit', -- Cash, Credit, Bank Transfer
  employee_id int(11) NOT NULL,                     -- processed by
  order_date date NOT NULL,
  required_date date NOT NULL,
  status varchar(20) NOT NULL DEFAULT 'Confirmed',  -- Confirmed, Invoiced, Cancelled
  total_amount decimal(12,2) NOT NULL DEFAULT 0.00, -- VAT-exclusive
  PRIMARY KEY (id),
  UNIQUE KEY order_no (order_no),
  CONSTRAINT fk_order_customer FOREIGN KEY (customer_code) REFERENCES tblcustomer (customer_code) ON UPDATE CASCADE,
  CONSTRAINT fk_order_employee FOREIGN KEY (employee_id) REFERENCES tblemployee (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE tblsales_order_item (
  id int(11) NOT NULL AUTO_INCREMENT,
  order_id int(11) NOT NULL,                        -- parent: tblsales_order.id
  product_code varchar(50) NOT NULL,
  quantity int(11) NOT NULL,
  unit_price decimal(10,2) NOT NULL,
  discount_pct decimal(5,2) NOT NULL DEFAULT 0.00,
  line_total decimal(12,2) NOT NULL,                -- quantity x unit_price less discount
  PRIMARY KEY (id),
  CONSTRAINT fk_oitem_order FOREIGN KEY (order_id) REFERENCES tblsales_order (id) ON DELETE CASCADE,
  CONSTRAINT fk_oitem_product FOREIGN KEY (product_code) REFERENCES tblproduct (product_code) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO tblsales_order (id, order_no, customer_code, payment_mode, employee_id, order_date, required_date, status, total_amount) VALUES
(1, 'SO-0001', 'C-0001', 'Credit',        3, '2026-11-02', '2026-11-04', 'Invoiced',  3750.00),
(2, 'SO-0002', 'C-0002', 'Credit',        3, '2026-11-05', '2026-11-08', 'Invoiced',  6027.00),
(3, 'SO-0003', 'C-0003', 'Cash',          2, '2026-11-10', '2026-11-11', 'Invoiced',  5150.00),
(4, 'SO-0004', 'C-0001', 'Credit',        3, '2026-11-20', '2026-11-23', 'Confirmed', 1560.00),
(5, 'SO-0005', 'C-0002', 'Bank Transfer', 2, '2026-11-21', '2026-11-24', 'Cancelled', 2100.00);

INSERT INTO tblsales_order_item (order_id, product_code, quantity, unit_price, discount_pct, line_total) VALUES
(1, 'P-0001',  2, 1350.00, 0.00, 2700.00),
(1, 'P-0006',  5,  210.00, 0.00, 1050.00),
(2, 'P-0003',  3, 1020.00, 5.00, 2907.00),
(2, 'P-0004',  4,  780.00, 0.00, 3120.00),
(3, 'P-0002',  2,  950.00, 0.00, 1900.00),
(3, 'P-0005',  1, 3250.00, 0.00, 3250.00),
(4, 'P-0004',  2,  780.00, 0.00, 1560.00),
(5, 'P-0006', 10,  210.00, 0.00, 2100.00);

-- ================= 2. Sales Invoice (from a Confirmed order) =================

CREATE TABLE tblsales_invoice (
  id int(11) NOT NULL AUTO_INCREMENT,
  invoice_no varchar(20) NOT NULL,
  order_id int(11) NOT NULL,
  invoice_date date NOT NULL,
  terms_days int(11) NOT NULL DEFAULT 30,           -- Credit: 15, 30, 60; Cash / Bank Transfer: 0
  due_date date NOT NULL,
  subtotal decimal(12,2) NOT NULL,
  vat_amount decimal(12,2) NOT NULL,                -- 12% of subtotal
  total_amount decimal(12,2) NOT NULL,
  advance_applied decimal(12,2) NOT NULL DEFAULT 0.00, -- customer's advance deducted from this invoice
  status varchar(20) NOT NULL DEFAULT 'Unpaid',     -- Unpaid, Partially Paid, Paid, Void
  PRIMARY KEY (id),
  UNIQUE KEY invoice_no (invoice_no),
  KEY ix_invoice_order (order_id),                  -- a Void invoice may be re-issued
  CONSTRAINT fk_invoice_order FOREIGN KEY (order_id) REFERENCES tblsales_order (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO tblsales_invoice (id, invoice_no, order_id, invoice_date, terms_days, due_date, subtotal, vat_amount, total_amount, status) VALUES
(1, 'SI-0001', 1, '2026-11-03', 15, '2026-11-18', 3750.00, 450.00, 4200.00, 'Paid'),
(2, 'SI-0002', 2, '2026-11-06', 30, '2026-12-06', 6027.00, 723.24, 6750.24, 'Partially Paid'),
(3, 'SI-0003', 3, '2026-11-11',  0, '2026-11-11', 5150.00, 618.00, 5768.00, 'Unpaid');

-- ================= 3. Payment (1 invoice --< many payments) =================

CREATE TABLE tblsales_payment (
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

INSERT INTO tblsales_payment (payment_no, invoice_id, payment_date, payment_mode, reference_no, amount, excess_amount, employee_id, status, remarks) VALUES
('OR-0001', 1, '2026-11-08', 'Online (GCash/Maya)', 'GC-1020345678', 2000.00,   0.00, 2, 'Posted', 'Partial payment'),
('OR-0002', 1, '2026-11-15', 'Cash',                NULL,            2500.00, 300.00, 2, 'Posted', 'Paid 2,500 for a 2,200 balance; 300 kept as advance'),
('OR-0003', 2, '2026-11-20', 'Bank Transfer',       'BDO-778812',    3000.00,   0.00, 2, 'Posted', NULL),
('OR-0004', 3, '2026-11-11', 'Card',                'APPR-004512',   5768.00,   0.00, 2, 'Void',   'Card payment declined');
