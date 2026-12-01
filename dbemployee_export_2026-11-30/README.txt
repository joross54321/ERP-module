dbemployee - full database export
Exported: 2026-11-30
Source   : MySQL/MariaDB 10.4.32 (XAMPP) at localhost:3306, user root
Database : dbemployee

CONTENTS
--------
dbemployee_FULL.sql          <- USE THIS. Complete database: CREATE DATABASE,
                                all 9 tables, all data, indexes, foreign keys,
                                AUTO_INCREMENT values.

dbemployee_schema_only.sql   <- Structure only (no rows). For creating an empty DB.

dbemployee_data_only.sql     <- Data only (INSERT statements, no CREATE TABLE).
                                Assumes the tables already exist.

older_sql_scripts\           <- The setup/backup scripts that were already in the
                                project folder (dbemployee_full.sql, sales_module.sql,
                                customer_module.sql, dbemployee.sql and the two
                                backup_*.sql files).

TABLES AND ROW COUNTS
---------------------
tblemployee            3
tblcustomer            3
tblcustomer_contact    4
tblcustomer_address    4
tblproduct             6
tblsales_order         5
tblsales_order_item    8
tblsales_invoice       3
tblsales_payment       4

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
dbemployee_FULL.sql contains "CREATE DATABASE IF NOT EXISTS dbemployee" and
"USE dbemployee", so importing it recreates the dbemployee database and replaces
its tables with the exported versions. Back up anything you need first.

The database login used by the Java app (DatabaseConfig.java) is:
  URL      jdbc:mysql://localhost:3306/dbemployee
  Username root
  Password (empty)
