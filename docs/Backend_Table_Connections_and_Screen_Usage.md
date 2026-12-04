# ERP Sales System
## Backend Data Flow, Table Connections, and Screen Usage

**System:** Employee ERP — Sales Module  
**Basis:** Actual running system and `dbemployee` database  
**Focus:** System integration — registry ↔ sales modules  
**Date:** December 4, 2026

---

## 1. Purpose of this Document

This document is a backend reference for the system integration checking.

It shows:

1. every table in `dbemployee`
2. which table connects to which table
3. the exact columns used for each connection
4. which tables each screen reads and writes
5. how data moves from the registries into sales transactions
6. why the data stays consistent across Sales Orders, Sales Invoices, Payments, and Sales Reports

It does not discuss class names or source-code structure. It focuses on the **database and the screens**, which is what the checking is based on.

---

## 2. Backend at a Glance

Every screen talks to the database through the same back-end flow:

```
Screen
   ↓
Controller
   ↓
Service (business rules)
   ↓
DAO (SQL)
   ↓
MySQL database: dbemployee
```

For integration checking, the important part is:

```
Screen  →  Tables it reads  →  Tables it writes
```

The registry tables are the source of truth. The sales tables reference them by code or ID.

---

## 3. Tables in `dbemployee`

| Table | Type | Primary key | Purpose |
|---|---|---|---|
| `tblemployee` | Registry | `id` | Login accounts and employee names |
| `tblcustomer` | Registry | `id` | Customer / shop records |
| `tblcustomer_contact` | Registry child | `id` | Customer phone numbers and emails |
| `tblcustomer_address` | Registry child | `id` | Customer addresses |
| `tblproduct` | Registry | `id` | Products, prices, stock |
| `tblsales_order` | Sales transaction | `id` | Customer order header |
| `tblsales_order_item` | Sales transaction child | `id` | Products and quantities per order |
| `tblsales_invoice` | Sales transaction | `id` | Invoice / SIN header |
| `tblsales_invoice_track` | Audit child | `id` | Draft / Finalized / Voided history |
| `tblsales_payment` | Sales transaction | `id` | Payments against an invoice |

---

## 4. Table-to-Table Connections

### 4.1 Relationship diagram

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

### 4.2 Exact column connections

| Parent table | Parent column | Child table | Child column | Meaning |
|---|---|---|---|---|
| `tblcustomer` | `customer_code` | `tblsales_order` | `customer_code` | Which customer placed the order |
| `tblemployee` | `id` | `tblsales_order` | `employee_id` | Who processed the order |
| `tblproduct` | `product_code` | `tblsales_order_item` | `product_code` | Which product was ordered |
| `tblsales_order` | `id` | `tblsales_order_item` | `order_id` | Which order the line belongs to |
| `tblsales_order` | `id` | `tblsales_invoice` | `order_id` | Which order was invoiced |
| `tblemployee` | `id` | `tblsales_invoice` | `employee_id` | Who processed the invoice |
| `tblsales_invoice` | `id` | `tblsales_invoice_track` | `invoice_id` | Which invoice the track entry belongs to |
| `tblemployee` | `id` | `tblsales_invoice_track` | `employee_id` | Who performed the tracked action |
| `tblsales_invoice` | `id` | `tblsales_payment` | `invoice_id` | Which invoice was paid |
| `tblemployee` | `id` | `tblsales_payment` | `employee_id` | Who received the payment |
| `tblcustomer` | `customer_code` | `tblcustomer_contact` | `customer_code` | Contact belongs to customer |
| `tblcustomer` | `customer_code` | `tblcustomer_address` | `customer_code` | Address belongs to customer |

### 4.3 Indirect connections

Payment does **not** store the customer or the product directly.

```
payment → invoice → order → customer
payment → invoice → order → order_item → product
```

To show the customer of a payment:

```
tblsales_payment.invoice_id
    = tblsales_invoice.id
tblsales_invoice.order_id
    = tblsales_order.id
tblsales_order.customer_code
    = tblcustomer.customer_code
```

To show the products of a payment:

```
tblsales_payment.invoice_id
    = tblsales_invoice.id
tblsales_invoice.order_id
    = tblsales_order.id
tblsales_order.id
    = tblsales_order_item.order_id
tblsales_order_item.product_code
    = tblproduct.product_code
```

---

## 5. Registry Data Used in Sales

### 5.1 Customer registry

Source table: `tblcustomer`

| Column | Used by |
|---|---|
| `customer_code` | Sales Order header, invoices through order, payments through invoice |
| `customer_name` | Order list, invoice list, payment list, reports |
| `id` | internal record identity |

`customer_code` is the business key used across modules.

### 5.2 Employee registry

Source table: `tblemployee`

| Column | Used by |
|---|---|
| `id` | Login, order `employee_id`, invoice `employee_id`, payment `employee_id`, track `employee_id` |
| `EmployeeName` | Displayed as Processed By / Received By |
| `Username`, `Password` | Login validation |

On login, the employee is stored in the session. Sales Order, Sales Invoice, and Payment automatically use that employee — the user does not type or choose it again.

### 5.3 Product registry

Source table: `tblproduct`

| Column | Used by |
|---|---|
| `product_code` | Order item, invoice stock deduction, reports |
| `product_name` | Order item display, invoice items, reports |
| `unit` | Order item, invoice items, reports |
| `unit_price` | Copied into `tblsales_order_item.unit_price` when ordering |
| `stock_qty` | Stock check in order; deducted in invoice; returned on void |

**Price snapshot rule:** the price is copied into the order line. Changing the product price later does not change existing orders.

---

## 6. Sales Module Data Flow

### 6.1 Overall flow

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
                                                    (read-only)
```

### 6.2 Sales Order

Tables:
- `tblsales_order`
- `tblsales_order_item`

Reads:
- `tblcustomer.customer_code`
- `tblemployee.id`
- `tblproduct.product_code`, `unit_price`, `stock_qty`

Writes:
- `tblsales_order`: `order_no`, `customer_code`, `payment_mode`, `employee_id`, `order_date`, `required_date`, `status`, `total_amount`
- `tblsales_order_item`: `order_id`, `product_code`, `quantity`, `unit_price`, `discount_pct`, `line_total`

Status: `Confirmed`, `Invoiced`, `Cancelled`

Stock is checked here but **not deducted**.

### 6.3 Sales Invoice

Tables:
- `tblsales_invoice`
- `tblsales_invoice_track`
- updates `tblsales_order`
- updates `tblproduct`

Reads:
- order and order items
- customer through order
- employee from session
- product stock

Writes:
- `tblsales_invoice`: `invoice_no` (SIN), `order_id`, `invoice_date`, `terms_days`, `due_date`, `subtotal`, `vat_amount`, `total_amount`, `status`, `remarks`, `employee_id`
- `tblsales_invoice_track`: `invoice_id`, `action`, `employee_id`, `action_at`, `remarks`
- `tblsales_order.status` → `Invoiced`
- `tblproduct.stock_qty` → deducted

**Draft rule**
- `Draft` invoice does not deduct stock
- order stays `Confirmed`
- no payment allowed yet

**Finalize rule**
- order `Confirmed → Invoiced`
- stock deducted
- invoice `Draft → Unpaid`
- track records `Finalized`

Status flow:

```
Draft → Unpaid → Partially Paid → Paid
  |        |
  +--------+----------------------> Void
```

### 6.4 Payment

Table:
- `tblsales_payment`
- updates `tblsales_invoice`

Reads:
- invoice and its balance
- customer through invoice → order
- employee from session

Writes:
- `tblsales_payment`: `payment_no` (OR), `invoice_id`, `payment_date`, `payment_mode`, `reference_no`, `amount`, `employee_id`, `status`, `remarks`
- `tblsales_invoice.status` → `Partially Paid` or `Paid`

Status: `Posted`, `Void`

Overpayment is not stored as excess. Only the balance is applied; the difference is change.

### 6.5 Sales Reports

Tables (read-only):
- `tblsales_invoice`
- `tblsales_order`
- `tblsales_order_item`
- `tblsales_payment`
- `tblcustomer`
- `tblproduct`

No report table is maintained. Reports derive their totals from the same transaction rows.

Rules:
- a sale is a non-Void, non-Draft invoice in the period
- a collection is a Posted payment in the period

---

## 7. Screen-by-Screen Table Usage

### 7.1 Login

| | |
|---|---|
| Reads | `tblemployee` |
| Columns | `Username`, `Password`, `EmployeeName` |
| Writes | none |
| Integration | Authenticates the employee and stores the logged-in employee in the session |

### 7.2 Customer Management

| | |
|---|---|
| Reads | `tblcustomer`, `tblcustomer_contact`, `tblcustomer_address` |
| Writes | same tables |
| Columns | customer: `customer_code`, `customer_name`; contact: `contact_type`, `phone`, `email`, `is_default`; address: `address_type`, `street`, `city`, `province`, `is_default` |
| Integration | Customers created here become selectable in Sales Orders |

### 7.3 Product Registry

| | |
|---|---|
| Reads | `tblproduct` |
| Writes | `tblproduct` |
| Columns | `product_code`, `product_name`, `unit`, `unit_price`, `stock_qty` |
| Integration | Products, prices, and stock are used by Sales Orders and Sales Invoices |

### 7.4 Sales Orders

| | |
|---|---|
| Reads | `tblcustomer`, `tblemployee`, `tblproduct` |
| Writes | `tblsales_order`, `tblsales_order_item` |
| Columns | order: `order_no`, `customer_code`, `payment_mode`, `employee_id`, `order_date`, `required_date`, `status`, `total_amount`; item: `order_id`, `product_code`, `quantity`, `unit_price`, `discount_pct`, `line_total` |
| Integration | Uses registry customer, logged-in employee, and registry products; output is a Confirmed order |

### 7.5 Sales Invoices

| | |
|---|---|
| Reads | `tblsales_order`, `tblsales_order_item`, `tblproduct`, `tblcustomer`, `tblemployee`, `tblsales_invoice_track` |
| Writes | `tblsales_invoice`, `tblsales_invoice_track`, updates order status and product stock |
| Columns | invoice: `invoice_no`, `order_id`, `invoice_date`, `terms_days`, `due_date`, `subtotal`, `vat_amount`, `total_amount`, `status`, `remarks`, `employee_id`; track: `invoice_id`, `action`, `employee_id`, `action_at` |
| Integration | Uses a Confirmed order; can save Draft or Final; Final deducts stock and creates the receivable |

### 7.6 Payments

| | |
|---|---|
| Reads | `tblsales_invoice`, `tblsales_order`, `tblcustomer`, `tblemployee` |
| Writes | `tblsales_payment`, updates invoice status |
| Columns | payment: `payment_no`, `invoice_id`, `payment_date`, `payment_mode`, `reference_no`, `amount`, `employee_id`, `status`, `remarks` |
| Integration | Uses an Unpaid/Partially Paid invoice; final status of invoice reflects posted payments |

### 7.7 Sales Reports

| | |
|---|---|
| Reads | `tblsales_invoice`, `tblsales_order`, `tblsales_order_item`, `tblsales_payment`, `tblcustomer`, `tblproduct` |
| Writes | none |
| Columns | invoice totals and dates; order items for product sales; payment amounts and modes; customer names; product names |
| Integration | Read-only; totals come from the same rows used by the modules |

### 7.8 Print Invoice

| | |
|---|---|
| Reads | `tblsales_invoice`, `tblsales_order`, `tblsales_order_item`, `tblproduct`, `tblcustomer`, `tblemployee` |
| Writes | none |
| Integration | Prints the saved invoice with items, totals, processed-by, and remarks |

### 7.9 Document Track

| | |
|---|---|
| Reads | `tblsales_invoice_track`, `tblemployee`, `tblsales_invoice` |
| Writes | none |
| Integration | Shows Draft saved / Finalized / Voided with employee and timestamp |

---

## 8. Consistency Rules

| Rule | Database / screen support |
|---|---|
| Customer codes are unique | `tblcustomer.customer_code` unique |
| Product codes are unique | `tblproduct.product_code` unique |
| Customer and product names are not duplicated | unique name indexes + service validation |
| Order cannot use a nonexistent customer | FK `tblsales_order.customer_code` |
| Order cannot use a nonexistent employee | FK `tblsales_order.employee_id` |
| Order items must use a registered product | FK `tblsales_order_item.product_code` |
| Invoice must come from an order | FK `tblsales_invoice.order_id` |
| Payment must belong to an invoice | FK `tblsales_payment.invoice_id` |
| Track entry must belong to an invoice | FK `tblsales_invoice_track.invoice_id` |
| Only Confirmed orders can be invoiced | service rule + conditional update |
| Draft does not deduct stock | invoice DAO transaction |
| Final/Finalize deducts stock | invoice DAO transaction |
| Void returns stock | invoice DAO transaction |
| Only Unpaid/Partially Paid invoices can receive payment | service rule + invoice lock |
| Reports exclude Draft and Void invoices | report queries |
| Reports exclude Void payments | report queries |

---

## 9. Worked Example

### Order SO-0001

```
Customer : C-0001 — Aling Nena Sari-Sari Store
Employee : Juan Dela Cruz
Mode     : Credit
Items    : 2 × P-0001 Rice 25kg  = 2,700.00
           5 × P-0006 Coffee      = 1,050.00
Total    : 3,750.00
```

### Invoice SI-0001

```
Order      : SO-0001
Subtotal   : 3,750.00
VAT (12%)  :   450.00
Total      : 4,200.00
Status     : Unpaid → Paid
```

### Payments

```
PY-0001 : 2,000.00  Bank Transfer  Posted
PY-0002 : 2,200.00  Cash   Posted
```

### Report

```
Daily sales 2026-11-03 : 1 invoice, Total 4,200.00
Collections            : Bank Transfer 2,000.00, Cash 2,200.00
Sales by customer      : C-0001 paid 4,200.00, balance 0.00
Sales by product       : P-0001 qty 2, P-0006 qty 5
```

The same numbers appear in every module because they all read the same invoice, order-item, and payment rows.

---

## 10. Checking Guide

**If Sir asks: “How are the registries connected to sales?”**

> Sales Orders use `customer_code` from `tblcustomer`, `employee_id` from `tblemployee`, and `product_code` from `tblproduct`. The invoice and payment reach the customer through the order.

**If Sir asks: “Where does the product price in the invoice come from?”**

> It comes from the order line (`tblsales_order_item.unit_price`), which copied the product price at the time the order was made. Changing the product price later does not change old orders.

**If Sir asks: “Where is stock deducted?”**

> When the invoice is finalized or created as final. Not when the order is created, and not when it is saved as Draft.

**If Sir asks: “How do you know the data is consistent?”**

> Foreign keys prevent orphan records. Status rules prevent invalid transactions. Operations that change order status, stock, and invoice happen in one database transaction. Reports read the same transaction tables.

**If Sir asks: “Why is there a Draft?”**

> A draft is not official yet. It can still be reviewed or changed. Finalizing it is what deducts stock, marks the order Invoiced, and makes the invoice collectible.

**If Sir asks: “Who processed the transaction?”**

> The logged-in employee. It is stored in the invoice (`employee_id`) and in `tblsales_invoice_track`, with the action and timestamp.

---

## 11. Summary

```
Registry data
   ↓
Sales Order
   ↓
Sales Invoice (Draft → Final)
   ↓
Payment
   ↓
Sales Reports
```

| Connection | Key |
|---|---|
| Order → Customer | `customer_code` |
| Order → Employee | `employee_id` |
| Order item → Product | `product_code` |
| Order item → Order | `order_id` |
| Invoice → Order | `order_id` |
| Invoice → Employee | `employee_id` |
| Track → Invoice | `invoice_id` |
| Track → Employee | `employee_id` |
| Payment → Invoice | `invoice_id` |
| Payment → Employee | `employee_id` |

The registries supply the identities and prices. The sales modules reference those identities. The reports read the same transaction rows. That is the integration.
