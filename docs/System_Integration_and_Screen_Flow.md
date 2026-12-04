# ERP Sales System
## Registry-to-Sales Integration and Screen-by-Screen Data Flow

**System:** Employee ERP — Sales Module  
**Prepared for:** System Integration checking  
**Date:** December 4, 2026

---

## 1. Purpose of this Document

This document explains how the **registry modules** and the **sales modules** of the ERP system are connected.

It answers four questions:

1. What are the registry tables, and what data do they own?
2. How is registry data used inside sales transactions?
3. How does data move from one sales module to the next?
4. Is the data flow consistent across Sales Orders, Sales Invoices, Payments, and Sales Reports?

The document also explains each screen: what the user does, what the system does behind it, which tables are involved, and how that screen connects to the other modules.

---

## 2. System Architecture

Every screen follows the same layered pattern:

```
Sales Invoice Screen (UI)
        ↓
SalesInvoice (Controller)
        ↓
SalesInvoiceService (business rules)
        ↓
SalesInvoiceDao (SQL / database)
        ↓
MySQL database (dbemployee)
```

| Layer | Responsibility |
|---|---|
| **Screen** | Displays data, reads form fields, raises button events. No SQL. |
| **Controller** | Connects screen events to the service, refreshes the screen, shows messages. |
| **Service** | Validation and business rules (VAT, status rules, stock, dates, terms). |
| **DAO** | SQL only: SELECT, INSERT, UPDATE, transactions. Returns model objects. |
| **Model** | Holds one record and its computed values (balance, overdue, status text). |
| **Database** | Stores registry and transaction data with primary keys, unique keys, and foreign keys. |

This separation is what makes the integration consistent: all screens use the same services and the same database rules.

---

## 3. The Registry Layer

The registries are the **source of truth**. Sales transactions do not retype names, codes, prices, or employees; they pick from these registries.

### 3.1 Employee Registry — `tblemployee`

| Column | Purpose |
|---|---|
| `id` | Primary key |
| `EmployeeName` | Display name |
| `Username` | Login username (unique) |
| `Password` | Login password |

**Used by:**
- Login screen — validates the user.
- Sales Order — `employee_id` = who processed the order.
- Payment — `employee_id` = who received the payment.
- Reports — employee names can be displayed for audit.

### 3.2 Customer Registry — `tblcustomer`

| Column | Purpose |
|---|---|
| `id` | Primary key |
| `customer_code` | Unique business code (`C-0001`, `C-0002`, …) |
| `customer_name` | Shop / customer name (unique, case-insensitive) |

Child tables:

| Table | Purpose |
|---|---|
| `tblcustomer_contact` | Mobile, office, home, other contacts |
| `tblcustomer_address` | Home, office, billing, delivery addresses |

**Used by:**
- Sales Order — `customer_code`.
- Sales Invoice — through the order (`order.customer_code`).
- Payment — through the invoice → order.
- Sales Reports — customer sales and balances.

> Contacts and addresses support the customer record. They are not copied into sales transactions; the sales modules use the customer code, and the customer details are joined when needed.

### 3.3 Product Registry — `tblproduct`

| Column | Purpose |
|---|---|
| `id` | Primary key |
| `product_code` | Unique code (`P-0001`, `P-0002`, …) |
| `product_name` | Product name (unique, case-insensitive) |
| `unit` | pc, box, pack, ream, set, unit, kg, liter |
| `unit_price` | Selling price, VAT-exclusive |
| `stock_qty` | Current stock |

**Used by:**
- Sales Order — picked as line items; `unit_price` is copied into the order line as a **price snapshot**.
- Sales Invoice — stock is deducted when the order is billed.
- Sales Reports — quantity sold and sales value by product.

> A product used in an order cannot be deleted, so old sales documents keep a valid product reference.

---

## 4. Sales Modules

### 4.1 Sales Orders — the starting transaction

Tables:
- `tblsales_order`
- `tblsales_order_item`

A sales order records **what the customer wants to buy**:

```
tblsales_order (1) ──< tblsales_order_item (many)
```

The order stores:
- generated `order_no`
- `customer_code` from the customer registry
- `employee_id` from the employee registry
- `payment_mode` (Cash, Credit, Bank Transfer)
- order date and required date
- status: `Confirmed`, `Invoiced`, `Cancelled`
- `total_amount` (VAT-exclusive)

Each line stores:
- `product_code` from the product registry
- quantity
- **unit price copied from the product registry**
- discount percent
- line total

**Important integration rule:** changing a product’s price later does **not** change existing orders, because the order line already stored the price used at that time.

### 4.2 Sales Invoices — billing the order

Tables:
- `tblsales_invoice`
- `tblsales_invoice_track` — document track (who did what and when)

An invoice is created from a **Confirmed** sales order.

It stores:
- generated `invoice_no` (SIN)
- `order_id` — the source order
- invoice date, terms, due date
- subtotal (order total, VAT-exclusive)
- VAT (12%)
- total amount
- status: `Draft`, `Unpaid`, `Partially Paid`, `Paid`, `Void`
- remarks
- `employee_id` — the logged-in user who processed it
- the document track records `Draft saved`, `Finalized`, and `Voided` actions

An invoice can be saved as **Draft** first:
- stock is not deducted
- the order stays `Confirmed`
- it cannot receive payments yet

**Finalize Draft** does the real transaction:
1. change the order from `Confirmed` to `Invoiced`
2. deduct each order item from product stock
3. set the invoice from `Draft` to `Unpaid`

If anything fails, the transaction rolls back.

Voiding an invoice:
- is allowed only when it has no Posted payments
- returns the items to stock
- sets the order back to `Confirmed`
- a Draft can be cancelled without touching stock or the order

### 4.3 Payments — collecting against an invoice

Table:
- `tblsales_payment`

A payment is recorded against an **Unpaid** or **Partially Paid** invoice.

It stores:
- generated `payment_no` (OR number)
- `invoice_id`
- payment date
- mode: taken from the sales order — **Cash** or **Bank Transfer** are locked to the order mode; a **Credit** order can be paid by Cash or Bank Transfer, chosen per payment
- reference number (required for Bank Transfer)
- amount applied to the invoice
- `employee_id` — who received it
- status: `Posted`, `Void`
- remarks

Business rules:
- the amount cannot be zero or negative
- the payment mode must match the sales order: Cash and Bank Transfer orders are locked to that mode; Credit orders allow Cash or Bank Transfer per payment
- Cash and Bank Transfer orders must be paid in full; **partial payments are only allowed for Credit orders**
- Bank Transfer payments require a reference
- an overpayment is **not stored as excess**: only the invoice balance is applied, and the difference is shown to the user as **change**
- the invoice status becomes `Paid` or `Partially Paid` in the same transaction
- voiding a payment restores the invoice balance

There is **no advance balance** and **no credit limit** in the current design.

### 4.4 Sales Reports — read-only integration

The report module writes nothing. It reads what the other modules recorded.

| Report | Source tables |
|---|---|
| Daily Sales | invoices |
| Monthly Sales | invoices |
| Sales by Customer | invoices → orders → customers |
| Sales by Product | invoices → order items → products |
| Collections by Mode of Payment | payments |
| Summary | invoices + payments |

Rules:
- a sale is a **non-Void invoice** dated inside the selected period
- a collection is a **Posted payment** dated inside the period
- Void invoices and Void payments are excluded
- the report period is validated (maximum about two years)

---

## 5. Database Integration

### 5.1 Tables

| Table | Role |
|---|---|
| `tblemployee` | Registry |
| `tblcustomer` | Registry |
| `tblcustomer_contact` | Customer child |
| `tblcustomer_address` | Customer child |
| `tblproduct` | Registry |
| `tblsales_order` | Sales transaction |
| `tblsales_order_item` | Sales transaction child |
| `tblsales_invoice` | Sales transaction |
| `tblsales_invoice_track` | Invoice document track / audit |
| `tblsales_payment` | Sales transaction |

### 5.2 Relationships

```
tblemployee (1) ───────────────< tblsales_order
tblcustomer (1) ───────────────< tblsales_order
tblcustomer (1) ───────────────< tblcustomer_contact
tblcustomer (1) ───────────────< tblcustomer_address

tblsales_order (1) ────────────< tblsales_order_item >──── tblproduct
tblsales_order (1) ────────────< tblsales_invoice
tblsales_invoice (1) ──────────< tblsales_payment >──────── tblemployee
```

### 5.3 Foreign keys and uniqueness

| Constraint | Meaning |
|---|---|
| `unique(customer_code)` | one code per customer |
| `unique(product_code)` | one code per product |
| `unique(customer_name)` | no duplicate shop names |
| `unique(product_name)` | no duplicate product names |
| `unique(order_no)` | one order number per order |
| `unique(invoice_no)` | one invoice number per invoice |
| `unique(payment_no)` | one OR number per payment |
| `order.customer_code → customer` | cannot order for a nonexistent customer |
| `order.employee_id → employee` | order must have a valid employee |
| `order_item.order_id → order` | items belong to one order; cascade delete |
| `order_item.product_code → product` | items must use a registered product |
| `invoice.order_id → order` | invoice must come from an order |
| `invoice.employee_id → employee` | invoice records who processed it |
| `track.invoice_id → invoice` | document track belongs to one invoice |
| `track.employee_id → employee` | track records who performed the action |
| `payment.invoice_id → invoice` | payment must belong to an invoice |
| `payment.employee_id → employee` | receiver must be a valid employee |

These keys are the database-level guarantee that the modules stay connected.

---

## 6. End-to-End Data Flow

```
REGISTRIES                    SALES TRANSACTIONS                 OUTPUT
─────────────────────────────────────────────────────────────────────────────
tblcustomer  ──┐
tblemployee  ──┼──▶  Sales Order  ──▶  Sales Invoice  ──▶  Payment  ──▶  Sales Reports
tblproduct   ──┘        │                  │                 │
                        └── order items    └── stock         └── invoice status
                            (price snapshot)    deduction         update
```

### Step 1 — Registry data enters the Sales Order

The user picks:
- customer from `tblcustomer`
- employee from `tblemployee`
- product from `tblproduct`

The order stores the **customer code**, the **employee id**, and each **product code + price snapshot**.

### Step 2 — Order becomes an Invoice

The invoice reads:
- the order
- its items
- the customer (through the order)
- the payment mode

It does not retype the items; it copies them from the order and computes VAT.

### Step 3 — Invoice becomes a Payment target

The payment reads:
- the invoice
- its balance
- the customer (through the invoice → order)
- the **mode of payment of the order** (Cash and Bank Transfer lock the payment mode; Credit allows Cash or Bank Transfer)

It records who received the money from the employee registry.

### Step 4 — Payment updates the Invoice

A payment changes the invoice status:

```
Unpaid → Partially Paid → Paid
```

Voiding a payment reverses that status.

### Step 5 — Reports read everything

Sales Reports joins the same tables:

```
invoice → order → customer
invoice → order → order_item → product
payment → invoice → order
```

No separate “report table” is maintained, so the report cannot disagree with the transactions.

---

## 7. Screen-by-Screen Flow

### 7.1 Login Screen

![Login screen](screenshots/login.png)

**What the user does:** enters username and password.

**What the system does:**

```
frmLogin
   ↓
Employee controller
   ↓
EmployeeDao.validateLogin()
   ↓
SELECT COUNT(*) FROM tblemployee
WHERE Username = ? AND Password = ?
```

**Integration:** the login reads the **employee registry**. On success, it opens Customer Management and the sidebar gives access to all sales modules.

---

### 7.2 Customer Management Screen

![Customer Management screen](screenshots/customers.png)

**What the user does:** searches, adds, updates, or deletes customers; manages contacts and addresses.

**What the system does:**

```
CustomerManagementScreen
   ↓
Customer controller
   ↓
CustomerService
   ↓
CustomerDao
   ↓
tblcustomer / tblcustomer_contact / tblcustomer_address
```

**Integration points:**
- generates the next customer code (`C-0001`, `C-0002`, …)
- rejects duplicate customer names (case-insensitive)
- contact and address records are children of the customer and are deleted with it
- every customer created here becomes selectable in Sales Orders

---

### 7.3 Product Registry Screen

![Product screen](screenshots/products.png)

**What the user does:** adds, updates, or deletes products; sets unit, unit price, and stock.

**What the system does:**

```
ProductManagementScreen
   ↓
Product controller
   ↓
ProductService
   ↓
ProductDao
   ↓
tblproduct
```

**Integration points:**
- generates the next product code (`P-0001`, `P-0002`, …)
- rejects duplicate product names
- a product used in an order cannot be deleted
- price and stock here are used by Sales Orders and Sales Invoices
- changing the price does not change old orders because the order line keeps its own price

---

### 7.4 Sales Order Screen

![Sales Order screen](screenshots/sales_orders.png)

**What the user does:** selects a customer, mode of payment, employee, dates, and products with quantities and discounts.

**What the system does:**

```
SalesOrderScreen
   ↓
SalesOrder controller
   ↓
SalesOrderService
   ↓
SalesOrderDao
   ↓
tblsales_order + tblsales_order_item
```

**Integration points:**
- customer and products come from the registries; **Processed By is the logged-in employee automatically**
- the product’s current unit price is copied into the order line
- stock is checked when the order is created
- the order is saved with status `Confirmed`
- the order becomes the input of the Sales Invoice module

**Status flow:**

```
Confirmed  ──▶ Invoiced
     │
     └──────▶ Cancelled
```

---

### 7.5 Sales Invoice Screen

![Sales Invoice screen](screenshots/sales_invoices.png)

**What the user does:** selects a Confirmed order, sets invoice date and payment terms, enters remarks, then clicks **Create Invoice** or **Save as Draft**.

**What the system does:**

```
SalesInvoiceScreen
   ↓
SalesInvoice controller
   ↓
SalesInvoiceService
   ↓
SalesInvoiceDao
   ↓
tblsales_invoice (+ update order, deduct stock)
```

**Integration points:**
- reads the Confirmed order and its items
- reads customer and payment mode through the order
- computes 12% VAT
- **Processed By is automatic** — it is the employee who logged in, not a user input
- **Remarks** are saved with the invoice
- **Save as Draft** only saves the invoice; stock and order are untouched
- **Finalize Draft** performs one transaction:
  1. order `Confirmed → Invoiced`
  2. stock deducted for each item
  3. invoice status `Draft → Unpaid`
- **Document Track** shows every Draft saved / Finalized / Voided action, with employee and timestamp
- the invoice becomes the input of the Payment module
- voiding:
  - only if no Posted payments
  - returns stock
  - reopens the order as `Confirmed`
  - cancels a Draft without changing stock

**Status flow:**

```
Draft ──▶ Unpaid ──▶ Partially Paid ──▶ Paid
  │          │
  └──────────┴───────────────────────▶ Void
```

---

### 7.6 Payment Screen

![Payment screen](screenshots/payments.png)

**What the user does:** selects an Unpaid/Partially Paid invoice, enters date, reference, amount, and receiver. The mode of payment is **auto-filled from the sales order**: Cash and Bank Transfer orders are locked to that mode; a Credit order lets the user choose Cash or Bank Transfer for each payment.

**What the system does:**

```
PaymentScreen
   ↓
Payment controller
   ↓
PaymentService
   ↓
PaymentDao
   ↓
tblsales_payment (+ update invoice)
```

**Integration points:**
- invoice list comes from `tblsales_invoice`
- customer and invoice details come through invoice → order
- **Received By is the logged-in employee automatically** (from `tblemployee`)
- one transaction:
  1. lock the invoice and compute its balance
  2. check the mode against the sales order (Cash/Bank Transfer locked; Credit allows Cash or Bank Transfer)
  3. save the payment
  4. set the invoice to `Paid` or `Partially Paid`
- Cash and Bank Transfer orders must be paid in full; only Credit orders accept partial payments
- if the amount is more than the balance, only the balance is applied and the rest is **change**
- voiding a payment restores the invoice balance

**Status flow:**

```
Posted ──▶ Void
```

---

### 7.7 Sales Reports Screen

![Sales Reports screen](screenshots/sales_reports.png)

**What the user does:** chooses a report type and date range, then generates or prints.

**What the system does:**

```
SalesReportScreen
   ↓
SalesReport controller
   ↓
SalesReportService
   ↓
SalesReportDao
   ↓
read-only queries on invoices, order items, payments, customers, products
```

**Integration points:**
- Sales reports read the same invoice and payment rows recorded by the other screens
- no report data is stored separately
- Void invoices and Void payments are excluded
- totals and summaries are calculated from the same source data

**Report types:**
- Daily Sales
- Monthly Sales
- Sales by Customer
- Sales by Product
- Collections by Mode of Payment

---

## 8. Consistency Rules

These rules keep the data consistent across modules.

| Rule | Where enforced |
|---|---|
| Customer/product codes are generated, not typed | Customer and Product services |
| Duplicate customer/product names are rejected | Service + unique database index |
| Orders can only use registered customers, employees, and products | Foreign keys |
| Order lines keep the price at the time of ordering | `tblsales_order_item.unit_price` |
| Only Confirmed orders can be invoiced | Invoice service + conditional UPDATE |
| Draft invoice does not deduct stock yet | Invoice DAO transaction |
| Finalize Draft deducts stock and marks order Invoiced | Invoice DAO transaction |
| Invoice creation deducts stock | Invoice DAO transaction |
| Invoice void returns stock and reopens the order | Invoice DAO transaction |
| Processed By comes from the logged-in user | `Session` + login |
| Draft / Finalized / Voided actions are tracked | `tblsales_invoice_track` |
| Only Unpaid/Partially Paid invoices can receive payments | Payment service + invoice lock |
| Payment amount above balance becomes change | Payment DAO |
| Invoice status always reflects posted payments | Payment transaction |
| Void payments are excluded from balances and reports | Queries filter `status = 'Posted'` |
| Reports read the same transaction tables | Report DAO |
| Document numbers are unique | Unique keys + `DocNumbers` |

---

## 9. Worked Example

Using the seeded records:

### Sales Order SO-0001

```
Customer : C-0001 — Aling Nena Sari-Sari Store
Employee : Juan Dela Cruz
Mode     : Credit
Items    : 2 × P-0001 (Rice 25kg)  @ 1,350.00 = 2,700.00
           5 × P-0006 (Coffee)     @   210.00 = 1,050.00
Total    : 3,750.00 (VAT-exclusive)
Status   : Confirmed
```

### Sales Invoice SI-0001

```
Order      : SO-0001
Date       : 2026-11-03
Terms      : 15 days
Due date   : 2026-11-18
Subtotal   : 3,750.00
VAT (12%)  :   450.00
Total      : 4,200.00
Status     : Unpaid
```

Stock for P-0001 and P-0006 is deducted at this point.

### Payments

```
PY-0001 : 2,000.00  Bank Transfer   Posted
PY-0002 : 2,200.00  Cash            Posted
Total   : 4,200.00
```

After the second payment, SI-0001 becomes **Paid** with balance **0.00**.

### Report result

For 2026-11-01 to 2026-11-30:

```
Daily Sales 2026-11-03 : 1 invoice, Subtotal 3,750.00, VAT 450.00, Total 4,200.00
Collections           : Bank Transfer 2,000.00, Cash 2,200.00
Sales by Customer     : C-0001 paid 4,200.00, balance 0.00
Sales by Product      : P-0001 qty 2, P-0006 qty 5
```

The same numbers appear in every module because they all refer to the same rows.

### Other examples

| Invoice | Total | Paid | Balance | Status |
|---|---:|---:|---:|---|
| SI-0001 | 4,200.00 | 4,200.00 | 0.00 | Paid |
| SI-0002 | 6,750.24 | 3,000.00 | 3,750.24 | Partially Paid |
| SI-0003 | 5,768.00 | 0.00 | 5,768.00 | Unpaid (overdue) |

---

## 10. Defense Talking Points

**1. Why use registries?**
> So names, codes, prices, and employees are entered once and reused. Sales transactions store only the codes and the price snapshot, which prevents inconsistent spelling and duplicate records.

**2. How is registry data used in sales?**
> Customer → order.customer_code. Employee → order.employee_id and payment.employee_id. Product → order item product_code and unit_price. The invoice and payment reach the customer through the order.

**3. How do you know the flow is consistent?**
> Foreign keys prevent orphan records. Status rules prevent invalid actions. Transactions make stock, order status, and invoice creation succeed or fail together. Reports read the same invoice and payment rows, so totals match.

**4. What happens if a product price changes?**
> Existing order lines keep their saved unit price. Only new orders use the new price.

**5. Where is stock deducted?**
> Not when the order is created. Stock is deducted when the invoice is created, because that is when the goods leave the store. Voiding the invoice returns the stock.

**6. What happens if an invoice is voided?**
> Only allowed if it has no Posted payments. The stock returns and the order becomes Confirmed again so it can be re-invoiced.

**7. How are overpayments handled?**
> The payment is capped at the invoice balance. The extra amount is shown as change; it is not stored as excess and there is no advance balance.

**8. How do reports stay correct?**
> They are read-only queries over invoices, order items, and payments. A sale is a non-Void invoice; a collection is a Posted payment. No duplicate report tables exist.

---

## 11. File Map

| Area | Main classes |
|---|---|
| Login | `frmLogin`, `Employee`, `EmployeeDao` |
| Customers | `CustomerManagementScreen`, `Customer`, `CustomerService`, `CustomerDao`, `CustomerModel` |
| Products | `ProductManagementScreen`, `Product`, `ProductService`, `ProductDao`, `ProductModel` |
| Sales Orders | `SalesOrderScreen`, `SalesOrder`, `SalesOrderService`, `SalesOrderDao`, `SalesOrderModel` |
| Sales Invoices | `SalesInvoiceScreen`, `SalesInvoice`, `SalesInvoiceService`, `SalesInvoiceDao`, `SalesInvoiceModel` |
| Payments | `PaymentScreen`, `Payment`, `PaymentService`, `PaymentDao`, `PaymentModel`, `PaymentResult` |
| Sales Reports | `SalesReportScreen`, `SalesReport`, `SalesReportService`, `SalesReportDao`, `SalesReportModel` |
| Shared | `SalesUi`, `SalesNavigator`, `Session`, `Fmt`, `DocNumbers`, `Option`, `RegistryLookup`, `LineItemsPanel` |

---

## 12. Conclusion

The system is integrated in one direction:

```
Registry → Sales Order → Sales Invoice → Payment → Sales Report
```

Each module uses the previous module’s output, keeps the same keys, and enforces the same status rules. Registry data is never duplicated by typing; it is selected and referenced. Transactions are protected by foreign keys and database transactions. Reports are derived from the same transaction tables, so the sales figures, collections, and balances stay consistent across the whole system.

---

## Appendix A — Table Interconnection and Screen Usage

### A.1 Full database map

```
                         tblemployee
                              |
        +---------------------+----------------------+
        |                     |                      |
        v                     v                      v
tblsales_order        tblsales_invoice       tblsales_payment
  customer_code          order_id               invoice_id
  employee_id            employee_id            employee_id
        |                     |                      |
        v                     v                      |
tblsales_order_item   tblsales_invoice_track         |
  order_id               invoice_id                  |
  product_code           employee_id                 |
        |                                            |
        v                                            |
   tblproduct <--------------------------------------+

tblcustomer ---< tblsales_order
     |
     +---< tblcustomer_contact
     |
     +---< tblcustomer_address
```

### A.2 Actual join paths

| From | To | Key |
|---|---|---|
| `tblsales_order` | `tblcustomer` | `customer_code` |
| `tblsales_order` | `tblemployee` | `employee_id` |
| `tblsales_order_item` | `tblsales_order` | `order_id` |
| `tblsales_order_item` | `tblproduct` | `product_code` |
| `tblsales_invoice` | `tblsales_order` | `order_id` |
| `tblsales_invoice` | `tblemployee` | `employee_id` |
| `tblsales_invoice_track` | `tblsales_invoice` | `invoice_id` |
| `tblsales_invoice_track` | `tblemployee` | `employee_id` |
| `tblsales_payment` | `tblsales_invoice` | `invoice_id` |
| `tblsales_payment` | `tblemployee` | `employee_id` |
| `tblcustomer_contact` | `tblcustomer` | `customer_code` |
| `tblcustomer_address` | `tblcustomer` | `customer_code` |

**Indirect paths**

```
payment → invoice → order → customer
payment → invoice → order → order_item → product
invoice → order → order_item → product
```

Payment does not store customer or product directly. It reaches them through the invoice and order.

### A.3 Screen-to-table usage

| Screen | Reads | Writes / Updates |
|---|---|---|
| Login | `tblemployee` | — |
| Customer Management | `tblcustomer`, `tblcustomer_contact`, `tblcustomer_address` | same tables |
| Product Registry | `tblproduct` | `tblproduct` |
| Sales Orders | `tblcustomer`, `tblemployee`, `tblproduct`, `tblsales_order`, `tblsales_order_item` | `tblsales_order`, `tblsales_order_item` |
| Sales Invoices | `tblsales_order`, `tblsales_order_item`, `tblproduct`, `tblcustomer`, `tblemployee`, `tblsales_invoice_track` | `tblsales_invoice`, `tblsales_invoice_track`, order status, product stock |
| Payments | `tblsales_invoice`, `tblsales_order`, `tblcustomer`, `tblemployee`, `tblsales_payment` | `tblsales_payment`, invoice status |
| Sales Reports | invoices, orders, order items, payments, customers, products | none (read-only) |
| Print Invoice | invoice, order, order items, product, customer, employee | none |
| Document Track | `tblsales_invoice_track`, `tblemployee` | none |

### A.4 Complete data flow

```
tblemployee ------------------+
                              |
tblcustomer ------------------+--> SALES ORDER
                              |        |
tblproduct -------------------+        v
                              |  tblsales_order_item
                              |        |
                              |        v
                              |  SALES INVOICE
                              |        |
                              |   +----+------------------+
                              |   |                       |
                              |   v                       v
                              | tblsales_invoice_track  tblsales_payment
                              |   (who/what/when)            |
                              |                              v
                              +----------------------> SALES REPORTS
                                                    (read-only queries)
```

### A.5 Status flow

```
Sales Order:
Confirmed → Invoiced
     |
     +-----> Cancelled

Sales Invoice:
Draft → Unpaid → Partially Paid → Paid
  |        |
  +--------+------------------------> Void

Payment:
Posted → Void
```

### A.6 Stock flow

| Action | Stock effect |
|---|---|
| Create Sales Order | Checked, not deducted |
| Save Draft Invoice | Not deducted |
| Finalize Draft | Deducted |
| Create Invoice directly | Deducted |
| Void Invoice | Returned |
| Cancel Draft | Unchanged |

### A.7 Integration rules

- Registry data is selected by code, never typed again into sales transactions.
- Order lines keep the product price at the time of ordering.
- Invoice creation and Draft finalization are all-or-nothing transactions.
- Payments only accept `Unpaid` or `Partially Paid` invoices.
- Overpayment becomes change; it is not stored as excess or advance.
- Processed By / Received By come from the logged-in employee.
- Draft / Finalized / Voided actions are recorded in `tblsales_invoice_track`.
- Reports read the same transaction rows, so their totals match the modules.

---

| Prepared by | Checked by |
|---|---|
| ______________________________ | ______________________________ |
| Date: ________________________ | Date: ________________________ |
