dbemployee - FINAL database export
Exported : 2026-12-04
Source   : MySQL/MariaDB 10.4.32 (XAMPP) at localhost:3306, user root
Database : dbemployee

CONTENTS
--------
dbemployee_FULL.sql   <- THE FINAL DATABASE. Complete export: CREATE DATABASE,
                         all 10 tables, all data, indexes, foreign keys,
                         AUTO_INCREMENT values, triggers/routines/events.

No other SQL files are needed. This folder contains only this final export.

TABLES AND ROW COUNTS
---------------------
tblemployee                3
tblcustomer                4
tblcustomer_contact        4
tblcustomer_address        4
tblproduct                 7
tblsales_order             5
tblsales_order_item        8
tblsales_invoice           3
tblsales_payment           4
tblsales_invoice_track     0

HOW TO RESTORE (command line)
-----------------------------
C:\xampp\mysql\bin\mysql.exe -u root < "dbemployee_FULL.sql"

HOW TO RESTORE (phpMyAdmin)
---------------------------
1. Open http://localhost/phpmyadmin
2. Import tab
3. Choose dbemployee_FULL.sql
4. Click Go

NOTE
----
Overpayments: if the amount entered is more than the invoice balance, only the
balance is recorded as the payment. The difference is shown to the user as
change to give back to the customer; tblsales_payment has no excess_amount column.

Advance balance was removed. tblcustomer.advance_balance and
tblsales_invoice.advance_applied no longer exist. An invoice balance is simply
total_amount minus its Posted payments.

Credit limit was removed. tblcustomer.credit_limit no longer exists, and Credit
orders are no longer checked against a limit.

Duplicate names are blocked: tblproduct.product_name and tblcustomer.customer_name
have unique indexes, and the app also checks names (ignoring case and extra spaces).

Sales invoices have Draft/Final handling. tblsales_invoice stores remarks and the
employee who processed it (employee_id). tblsales_invoice_track records every
Draft saved / Finalized / Voided action with the employee and timestamp.
The employee recorded is taken automatically from the logged-in account.

dbemployee_FULL.sql contains "CREATE DATABASE IF NOT EXISTS dbemployee" and
"USE dbemployee", so importing it recreates the dbemployee database and replaces
its tables with the exported versions. Back up anything you need first.

The database login used by the Java app (DatabaseConfig.java) is:
  URL      jdbc:mysql://localhost:3306/dbemployee
  Username root
  Password (empty)
