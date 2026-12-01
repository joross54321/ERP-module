-- Customer Management module schema (dbemployee)
--
--   tblcustomer (1) ──< tblcustomer_contact (many)   phone numbers / emails
--   tblcustomer (1) ──< tblcustomer_address (many)   home / billing / delivery addresses
--
-- The children are linked to their parent by CUSTOMER CODE (e.g. C-0002):
--   tblcustomer_contact.customer_code -> tblcustomer.customer_code
--   tblcustomer_address.customer_code -> tblcustomer.customer_code
-- Deleting a customer deletes its contacts and addresses (ON DELETE CASCADE).

USE dbemployee;

CREATE TABLE IF NOT EXISTS `tblcustomer` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `customer_code` varchar(50) NOT NULL,
  `customer_name` varchar(150) NOT NULL,
  `credit_limit` decimal(10,2) DEFAULT 0.00,
  PRIMARY KEY (`id`),
  UNIQUE KEY `customer_code` (`customer_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `tblcustomer_contact` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `customer_code` varchar(50) NOT NULL,         -- parent: tblcustomer.customer_code
  `contact_type` varchar(20) NOT NULL,          -- Mobile, Office, Home, Other
  `phone` varchar(50) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `is_default` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_customer_contact_type` (`customer_code`, `contact_type`),
  CONSTRAINT `fk_contact_customer` FOREIGN KEY (`customer_code`)
    REFERENCES `tblcustomer` (`customer_code`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `tblcustomer_address` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `customer_code` varchar(50) NOT NULL,         -- parent: tblcustomer.customer_code
  `address_type` varchar(20) NOT NULL,          -- Home, Billing, Delivery, Office
  `street` varchar(150) NOT NULL,
  `city` varchar(80) NOT NULL DEFAULT '',
  `province` varchar(80) DEFAULT NULL,
  `is_default` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_customer_address_type` (`customer_code`, `address_type`),
  CONSTRAINT `fk_address_customer` FOREIGN KEY (`customer_code`)
    REFERENCES `tblcustomer` (`customer_code`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
