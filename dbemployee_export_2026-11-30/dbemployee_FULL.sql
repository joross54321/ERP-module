-- MariaDB dump 10.19  Distrib 10.4.32-MariaDB, for Win64 (AMD64)
--
-- Host: localhost    Database: dbemployee
-- ------------------------------------------------------
-- Server version	10.4.32-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `dbemployee`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `dbemployee` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */;

USE `dbemployee`;

--
-- Table structure for table `tblcustomer`
--

DROP TABLE IF EXISTS `tblcustomer`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tblcustomer` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `customer_code` varchar(50) NOT NULL,
  `customer_name` varchar(150) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `customer_code` (`customer_code`),
  UNIQUE KEY `uq_customer_name` (`customer_name`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tblcustomer`
--

LOCK TABLES `tblcustomer` WRITE;
/*!40000 ALTER TABLE `tblcustomer` DISABLE KEYS */;
INSERT INTO `tblcustomer` VALUES (1,'C-0001','Aling Nena Sari-Sari Store'),(2,'C-0002','Mang Tonyo Grocery'),(3,'C-0003','Kainan ni Juan'),(5,'C-0004','jabe');
/*!40000 ALTER TABLE `tblcustomer` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tblcustomer_address`
--

DROP TABLE IF EXISTS `tblcustomer_address`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tblcustomer_address` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `customer_code` varchar(50) NOT NULL,
  `address_type` varchar(20) NOT NULL,
  `street` varchar(150) NOT NULL,
  `city` varchar(80) NOT NULL DEFAULT '',
  `province` varchar(80) DEFAULT NULL,
  `is_default` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_customer_address_type` (`customer_code`,`address_type`),
  CONSTRAINT `fk_address_customer` FOREIGN KEY (`customer_code`) REFERENCES `tblcustomer` (`customer_code`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tblcustomer_address`
--

LOCK TABLES `tblcustomer_address` WRITE;
/*!40000 ALTER TABLE `tblcustomer_address` DISABLE KEYS */;
INSERT INTO `tblcustomer_address` VALUES (1,'C-0001','Home','12 Rizal St., Brgy. San Jose','Iloilo City','Iloilo',1),(2,'C-0002','Office','45 Delgado St.','Iloilo City','Iloilo',1),(3,'C-0002','Delivery','Warehouse 3, Diversion Road','Mandurriao','Iloilo',0),(4,'C-0003','Office','8 Quezon St.','Jaro','Iloilo',1),(5,'C-0004','Home','burgos st.','iloilo','iloilo',1);
/*!40000 ALTER TABLE `tblcustomer_address` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tblcustomer_contact`
--

DROP TABLE IF EXISTS `tblcustomer_contact`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tblcustomer_contact` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `customer_code` varchar(50) NOT NULL,
  `contact_type` varchar(20) NOT NULL,
  `phone` varchar(50) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `is_default` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_customer_contact_type` (`customer_code`,`contact_type`),
  CONSTRAINT `fk_contact_customer` FOREIGN KEY (`customer_code`) REFERENCES `tblcustomer` (`customer_code`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tblcustomer_contact`
--

LOCK TABLES `tblcustomer_contact` WRITE;
/*!40000 ALTER TABLE `tblcustomer_contact` DISABLE KEYS */;
INSERT INTO `tblcustomer_contact` VALUES (1,'C-0001','Mobile','09171234567','nena.store@gmail.com',1),(2,'C-0002','Mobile','09181112233','tonyo.grocery@gmail.com',1),(3,'C-0002','Office','0332345678','orders@tonyogrocery.ph',0),(4,'C-0003','Mobile','09209876543','kainannijuan@gmail.com',1),(5,'C-0004','Mobile','09677812832','jabe@gmail.com',1);
/*!40000 ALTER TABLE `tblcustomer_contact` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tblemployee`
--

DROP TABLE IF EXISTS `tblemployee`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tblemployee` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `EmployeeName` varchar(120) DEFAULT NULL,
  `Username` varchar(255) NOT NULL,
  `Password` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `Username` (`Username`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tblemployee`
--

LOCK TABLES `tblemployee` WRITE;
/*!40000 ALTER TABLE `tblemployee` DISABLE KEYS */;
INSERT INTO `tblemployee` VALUES (1,'Administrator','admin','1234'),(2,'Maria Santos','maria','1234'),(3,'Juan Dela Cruz','juan','1234');
/*!40000 ALTER TABLE `tblemployee` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tblproduct`
--

DROP TABLE IF EXISTS `tblproduct`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tblproduct` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `product_code` varchar(50) NOT NULL,
  `product_name` varchar(150) NOT NULL,
  `unit` varchar(20) NOT NULL DEFAULT 'pc',
  `unit_price` decimal(10,2) NOT NULL DEFAULT 0.00,
  `stock_qty` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `product_code` (`product_code`),
  UNIQUE KEY `uq_product_name` (`product_name`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tblproduct`
--

LOCK TABLES `tblproduct` WRITE;
/*!40000 ALTER TABLE `tblproduct` DISABLE KEYS */;
INSERT INTO `tblproduct` VALUES (1,'P-0001','Rice 25kg','pack',1350.00,48),(2,'P-0002','Canned Sardines (box of 50)','box',950.00,35),(3,'P-0003','Cooking Oil 1L (case of 12)','box',1020.00,27),(4,'P-0004','Instant Noodles (box of 72)','box',780.00,56),(5,'P-0005','White Sugar 50kg','pack',3250.00,19),(6,'P-0006','Coffee 3-in-1 (pack of 30)','pack',210.00,95),(9,'P-0007','noodles','pack',50.00,27);
/*!40000 ALTER TABLE `tblproduct` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tblsales_invoice`
--

DROP TABLE IF EXISTS `tblsales_invoice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tblsales_invoice` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `invoice_no` varchar(20) NOT NULL,
  `order_id` int(11) NOT NULL,
  `invoice_date` date NOT NULL,
  `terms_days` int(11) NOT NULL DEFAULT 30,
  `due_date` date NOT NULL,
  `subtotal` decimal(12,2) NOT NULL,
  `vat_amount` decimal(12,2) NOT NULL,
  `total_amount` decimal(12,2) NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'Unpaid',
  `remarks` varchar(255) DEFAULT NULL,
  `employee_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `invoice_no` (`invoice_no`),
  KEY `ix_invoice_order` (`order_id`),
  KEY `fk_invoice_employee` (`employee_id`),
  CONSTRAINT `fk_invoice_employee` FOREIGN KEY (`employee_id`) REFERENCES `tblemployee` (`id`),
  CONSTRAINT `fk_invoice_order` FOREIGN KEY (`order_id`) REFERENCES `tblsales_order` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tblsales_invoice`
--

LOCK TABLES `tblsales_invoice` WRITE;
/*!40000 ALTER TABLE `tblsales_invoice` DISABLE KEYS */;
INSERT INTO `tblsales_invoice` VALUES (1,'SI-0001',1,'2026-11-03',15,'2026-11-18',3750.00,450.00,4200.00,'Paid',NULL,NULL),(2,'SI-0002',2,'2026-11-06',30,'2026-12-06',6027.00,723.24,6750.24,'Partially Paid',NULL,NULL),(3,'SI-0003',3,'2026-11-11',0,'2026-11-11',5150.00,618.00,5768.00,'Unpaid',NULL,NULL);
/*!40000 ALTER TABLE `tblsales_invoice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tblsales_invoice_track`
--

DROP TABLE IF EXISTS `tblsales_invoice_track`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tblsales_invoice_track` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `invoice_id` int(11) NOT NULL,
  `action` varchar(30) NOT NULL,
  `employee_id` int(11) DEFAULT NULL,
  `action_at` datetime NOT NULL DEFAULT current_timestamp(),
  `remarks` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `ix_track_invoice` (`invoice_id`),
  KEY `fk_track_employee` (`employee_id`),
  CONSTRAINT `fk_track_employee` FOREIGN KEY (`employee_id`) REFERENCES `tblemployee` (`id`),
  CONSTRAINT `fk_track_invoice` FOREIGN KEY (`invoice_id`) REFERENCES `tblsales_invoice` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tblsales_invoice_track`
--

LOCK TABLES `tblsales_invoice_track` WRITE;
/*!40000 ALTER TABLE `tblsales_invoice_track` DISABLE KEYS */;
/*!40000 ALTER TABLE `tblsales_invoice_track` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tblsales_order`
--

DROP TABLE IF EXISTS `tblsales_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tblsales_order` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `order_no` varchar(20) NOT NULL,
  `customer_code` varchar(50) NOT NULL,
  `payment_mode` varchar(20) NOT NULL DEFAULT 'Credit',
  `employee_id` int(11) NOT NULL,
  `order_date` date NOT NULL,
  `required_date` date NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'Confirmed',
  `total_amount` decimal(12,2) NOT NULL DEFAULT 0.00,
  PRIMARY KEY (`id`),
  UNIQUE KEY `order_no` (`order_no`),
  KEY `fk_order_customer` (`customer_code`),
  KEY `fk_order_employee` (`employee_id`),
  CONSTRAINT `fk_order_customer` FOREIGN KEY (`customer_code`) REFERENCES `tblcustomer` (`customer_code`) ON UPDATE CASCADE,
  CONSTRAINT `fk_order_employee` FOREIGN KEY (`employee_id`) REFERENCES `tblemployee` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tblsales_order`
--

LOCK TABLES `tblsales_order` WRITE;
/*!40000 ALTER TABLE `tblsales_order` DISABLE KEYS */;
INSERT INTO `tblsales_order` VALUES (1,'SO-0001','C-0001','Credit',3,'2026-11-02','2026-11-04','Invoiced',3750.00),(2,'SO-0002','C-0002','Credit',3,'2026-11-05','2026-11-08','Invoiced',6027.00),(3,'SO-0003','C-0003','Credit',2,'2026-11-10','2026-11-11','Invoiced',5150.00),(4,'SO-0004','C-0001','Credit',3,'2026-11-20','2026-11-23','Confirmed',1560.00),(5,'SO-0005','C-0002','Credit',2,'2026-11-21','2026-11-24','Cancelled',2100.00);
/*!40000 ALTER TABLE `tblsales_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tblsales_order_item`
--

DROP TABLE IF EXISTS `tblsales_order_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tblsales_order_item` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `order_id` int(11) NOT NULL,
  `product_code` varchar(50) NOT NULL,
  `quantity` int(11) NOT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  `discount_pct` decimal(5,2) NOT NULL DEFAULT 0.00,
  `line_total` decimal(12,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_oitem_order` (`order_id`),
  KEY `fk_oitem_product` (`product_code`),
  CONSTRAINT `fk_oitem_order` FOREIGN KEY (`order_id`) REFERENCES `tblsales_order` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_oitem_product` FOREIGN KEY (`product_code`) REFERENCES `tblproduct` (`product_code`) ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tblsales_order_item`
--

LOCK TABLES `tblsales_order_item` WRITE;
/*!40000 ALTER TABLE `tblsales_order_item` DISABLE KEYS */;
INSERT INTO `tblsales_order_item` VALUES (1,1,'P-0001',2,1350.00,0.00,2700.00),(2,1,'P-0006',5,210.00,0.00,1050.00),(3,2,'P-0003',3,1020.00,5.00,2907.00),(4,2,'P-0004',4,780.00,0.00,3120.00),(5,3,'P-0002',2,950.00,0.00,1900.00),(6,3,'P-0005',1,3250.00,0.00,3250.00),(7,4,'P-0004',2,780.00,0.00,1560.00),(8,5,'P-0006',10,210.00,0.00,2100.00);
/*!40000 ALTER TABLE `tblsales_order_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tblsales_payment`
--

DROP TABLE IF EXISTS `tblsales_payment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tblsales_payment` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `payment_no` varchar(20) NOT NULL,
  `invoice_id` int(11) NOT NULL,
  `payment_date` date NOT NULL,
  `payment_mode` varchar(30) NOT NULL,
  `reference_no` varchar(50) DEFAULT NULL,
  `amount` decimal(12,2) NOT NULL,
  `employee_id` int(11) NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'Posted',
  `remarks` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `payment_no` (`payment_no`),
  KEY `ix_payment_invoice` (`invoice_id`),
  KEY `fk_payment_employee` (`employee_id`),
  CONSTRAINT `fk_payment_employee` FOREIGN KEY (`employee_id`) REFERENCES `tblemployee` (`id`),
  CONSTRAINT `fk_payment_invoice` FOREIGN KEY (`invoice_id`) REFERENCES `tblsales_invoice` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tblsales_payment`
--

LOCK TABLES `tblsales_payment` WRITE;
/*!40000 ALTER TABLE `tblsales_payment` DISABLE KEYS */;
INSERT INTO `tblsales_payment` VALUES (1,'PY-0001',1,'2026-11-08','GCash','GC-1020345678',2000.00,2,'Posted','Partial payment'),(2,'PY-0002',1,'2026-11-15','Cash',NULL,2200.00,2,'Posted','Full settlement'),(3,'PY-0003',2,'2026-11-20','Bank Transfer','BDO-778812',3000.00,2,'Posted',NULL),(4,'PY-0004',3,'2026-11-12','Check','CHK-004512',5768.00,2,'Void','Check bounced');
/*!40000 ALTER TABLE `tblsales_payment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'dbemployee'
--

--
-- Dumping routines for database 'dbemployee'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-04  6:50:16
