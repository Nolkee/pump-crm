-- MySQL dump 10.13  Distrib 9.6.0, for macos15.7 (arm64)
--
-- Host: 127.0.0.1    Database: pump_marketing_2026
-- ------------------------------------------------------
-- Server version	9.6.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
SET @MYSQLDUMP_TEMP_LOG_BIN = @@SESSION.SQL_LOG_BIN;
SET @@SESSION.SQL_LOG_BIN= 0;

--
-- GTID state at the beginning of the backup 
--

SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ '3f3ab37a-f2fe-11f1-9f6f-d25a4a662171:1-180';

--
-- Table structure for table `pms_ai_chat_log`
--

DROP TABLE IF EXISTS `pms_ai_chat_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_ai_chat_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `latency_ms` bigint DEFAULT NULL,
  `mode` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `model_used` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `prompt_summary` text COLLATE utf8mb4_unicode_ci,
  `response_text` text COLLATE utf8mb4_unicode_ci,
  `scene` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_ai_config`
--

DROP TABLE IF EXISTS `pms_ai_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_ai_config` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `api_base_url` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `api_key` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `enabled` bit(1) DEFAULT NULL,
  `model_name` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `provider_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `temperature` double DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_bid_record`
--

DROP TABLE IF EXISTS `pms_bid_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_bid_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `approval_comment` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `approval_status` varchar(25) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `approver_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `archived` bit(1) DEFAULT NULL,
  `bid_code` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `bid_date` date DEFAULT NULL,
  `bid_doc_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `bid_price` decimal(14,2) DEFAULT NULL,
  `bid_result` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `creator_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `opportunity_id` bigint DEFAULT NULL,
  `opportunity_name` varchar(140) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `result_summary` text COLLATE utf8mb4_unicode_ci,
  `target_company` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKkxpu93xwdxmdsjqokd7ug4a3c` (`bid_code`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_company_notice`
--

DROP TABLE IF EXISTS `pms_company_notice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_company_notice` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `attachment_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `category` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `content` text COLLATE utf8mb4_unicode_ci,
  `publish_dept` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `published_at` datetime(6) DEFAULT NULL,
  `publisher_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `summary` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `title` varchar(160) COLLATE utf8mb4_unicode_ci NOT NULL,
  `view_count` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_contract_approval_node`
--

DROP TABLE IF EXISTS `pms_contract_approval_node`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_contract_approval_node` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `approver_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `approver_role` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `comment` varchar(250) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `contract_id` bigint NOT NULL,
  `handled_at` datetime(6) DEFAULT NULL,
  `node_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `step_order` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_customer`
--

DROP TABLE IF EXISTS `pms_customer`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_customer` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `address` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `buyer_type` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `contact_phone` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `credit_analysis` text COLLATE utf8mb4_unicode_ci,
  `credit_rating` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `customer_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `industry` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `invoice_address` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `invoice_phone` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `region_id` bigint DEFAULT NULL,
  `region_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6i003y5e8faojsahjvv5ldrln` (`customer_name`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_customer_contact`
--

DROP TABLE IF EXISTS `pms_customer_contact`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_customer_contact` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `birthday` date DEFAULT NULL,
  `customer_id` bigint NOT NULL,
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `gender` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `remark` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `role_level` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `title` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_customer_visit`
--

DROP TABLE IF EXISTS `pms_customer_visit`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_customer_visit` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `area` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `company_address` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `company_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `customer_id` bigint DEFAULT NULL,
  `industry` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `purpose` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `reception_user` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `region_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `summary` text COLLATE utf8mb4_unicode_ci,
  `visit_date` date DEFAULT NULL,
  `visitor_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `visitor_phone` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_employee_whereabouts`
--

DROP TABLE IF EXISTS `pms_employee_whereabouts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_employee_whereabouts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `actual_location` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `actual_status` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `plan_date` date DEFAULT NULL,
  `planned_location` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `planned_task` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `region_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `remark` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `user_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_equipment_archive`
--

DROP TABLE IF EXISTS `pms_equipment_archive`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_equipment_archive` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `contract_code` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `contract_id` bigint DEFAULT NULL,
  `customer_name` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `equipment_category` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `equipment_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `equipment_no` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `external_model` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `external_vendor` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `fault_history_summary` text COLLATE utf8mb4_unicode_ci,
  `install_location` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `model_code` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `operating_params` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `parts_used` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `production_date` date DEFAULT NULL,
  `status` varchar(25) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `warranty_until` date DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKtkwtyn028dhwl9nad7yltjw33` (`equipment_no`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_file_attachment`
--

DROP TABLE IF EXISTS `pms_file_attachment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_file_attachment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `biz_id` bigint DEFAULT NULL,
  `biz_type` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `content_type` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `file_name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `file_size` bigint DEFAULT NULL,
  `stored_path` varchar(300) COLLATE utf8mb4_unicode_ci NOT NULL,
  `uploaded_by` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_iot_device_config`
--

DROP TABLE IF EXISTS `pms_iot_device_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_iot_device_config` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `alarm_max` double DEFAULT NULL,
  `alarm_min` double DEFAULT NULL,
  `analysis_group` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `customer_name` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `equipment_name` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `equipment_no` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `formula_expr` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `latest_value` double DEFAULT NULL,
  `meter_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `meter_type` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `meter_unit` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `point_code` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `point_mode` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `point_name` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ratio` double DEFAULT NULL,
  `space_path` varchar(180) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK742h52pajp6jcguut6fixdjwt` (`meter_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_iot_telemetry`
--

DROP TABLE IF EXISTS `pms_iot_telemetry`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_iot_telemetry` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `alarm_msg` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `device_config_id` bigint NOT NULL,
  `equipment_no` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `is_alarm` bit(1) DEFAULT NULL,
  `meter_id` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `metric_type` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `metric_value` double DEFAULT NULL,
  `recorded_at` datetime(6) DEFAULT NULL,
  `unit` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=33 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_maintenance_plan`
--

DROP TABLE IF EXISTS `pms_maintenance_plan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_maintenance_plan` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cycle_days` int DEFAULT NULL,
  `maintenance_content` text COLLATE utf8mb4_unicode_ci,
  `next_due_date` date DEFAULT NULL,
  `plan_scope` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `spare_parts_list` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `target_key` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `target_name` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_operation_log`
--

DROP TABLE IF EXISTS `pms_operation_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `action` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `ip` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `module` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `target_info` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_opportunity_track`
--

DROP TABLE IF EXISTS `pms_opportunity_track`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_opportunity_track` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `content` text COLLATE utf8mb4_unicode_ci,
  `next_plan` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `opportunity_id` bigint NOT NULL,
  `stage` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `track_time` datetime(6) DEFAULT NULL,
  `tracker_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_price_book`
--

DROP TABLE IF EXISTS `pms_price_book`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_price_book` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `department` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `effective_date` date DEFAULT NULL,
  `min_discount_price` decimal(14,2) DEFAULT NULL,
  `product_category` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `product_id` bigint NOT NULL,
  `product_model` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `product_name` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `remark` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `unit_price` decimal(14,2) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `updated_by` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK86ssnsvust7khegdft1msomxy` (`product_id`,`department`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_product`
--

DROP TABLE IF EXISTS `pms_product`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_product` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `base_price` decimal(14,2) DEFAULT NULL,
  `caliber` double DEFAULT NULL,
  `category` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `clearance_status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `cleared_by` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `cleared_contract_id` bigint DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `delivery_cycle_days` int DEFAULT NULL,
  `flow_rate` double DEFAULT NULL,
  `head` double DEFAULT NULL,
  `inlet_pressure` double DEFAULT NULL,
  `is_stagnant` bit(1) DEFAULT NULL,
  `material` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `model_code` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `motor_power` double DEFAULT NULL,
  `name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `outlet_pressure` double DEFAULT NULL,
  `sample_doc` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `specs` text COLLATE utf8mb4_unicode_ci,
  `stagnant_price` decimal(14,2) DEFAULT NULL,
  `stock_qty` int DEFAULT NULL,
  `weight` double DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK9ai3hqxtsf5hve52msbr3e1lm` (`model_code`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_receivable_payment`
--

DROP TABLE IF EXISTS `pms_receivable_payment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_receivable_payment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `amount` decimal(14,2) NOT NULL,
  `contract_code` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `contract_id` bigint NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `customer_name` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `offset_detail` varchar(400) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `operator_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `payment_date` date DEFAULT NULL,
  `payment_method` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `voucher_no` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_receivable_plan`
--

DROP TABLE IF EXISTS `pms_receivable_plan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_receivable_plan` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `contract_code` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `contract_id` bigint NOT NULL,
  `customer_name` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `dept_name` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `due_date` date NOT NULL,
  `planned_amount` decimal(14,2) NOT NULL,
  `received_amount` decimal(14,2) NOT NULL,
  `region_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `remark` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `stage_name` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_region_transfer_log`
--

DROP TABLE IF EXISTS `pms_region_transfer_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_region_transfer_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `from_region_id` bigint DEFAULT NULL,
  `from_region_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `operator_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `reason` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `to_region_id` bigint DEFAULT NULL,
  `to_region_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `transfer_time` datetime(6) DEFAULT NULL,
  `user_id` bigint NOT NULL,
  `user_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_return_pump`
--

DROP TABLE IF EXISTS `pms_return_pump`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_return_pump` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `assembly_time` date DEFAULT NULL,
  `contract_code` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `contract_id` bigint DEFAULT NULL,
  `customer_name` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `disassembly_report` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `expected_ship_date` date DEFAULT NULL,
  `install_drawing` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `operation_plan` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `packing_list` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `parts_config` text COLLATE utf8mb4_unicode_ci,
  `payment_status` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `pump_model` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `pump_no` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `quantity` int DEFAULT NULL,
  `repair_status` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `replace_parts_list` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `return_date` date DEFAULT NULL,
  `return_reason` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tech_terms` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKq6f3d6hyc4bsw5xcfktby9cxm` (`pump_no`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_sales_contract`
--

DROP TABLE IF EXISTS `pms_sales_contract`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_sales_contract` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `approval_status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `assembly_progress` int DEFAULT NULL,
  `clearance_product_ids` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `contract_code` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `contract_name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `creator_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `current_step_index` int DEFAULT NULL,
  `customer_id` bigint DEFAULT NULL,
  `customer_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `delivery_date` date DEFAULT NULL,
  `dept_name` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `design_progress` int DEFAULT NULL,
  `execution_note` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `execution_status` varchar(25) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `items_json` text COLLATE utf8mb4_unicode_ci,
  `machining_progress` int DEFAULT NULL,
  `opportunity_id` bigint DEFAULT NULL,
  `procurement_progress` int DEFAULT NULL,
  `region_id` bigint DEFAULT NULL,
  `region_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `signed_date` date DEFAULT NULL,
  `tech_terms` text COLLATE utf8mb4_unicode_ci,
  `total_amount` decimal(14,2) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKn3cipq7i50kl6nufieofl5i52` (`contract_code`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_sales_opportunity`
--

DROP TABLE IF EXISTS `pms_sales_opportunity`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_sales_opportunity` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `assigned_user_names` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `close_reason` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `contact_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `contact_phone` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `creator_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `customer_id` bigint DEFAULT NULL,
  `customer_name` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `demand_desc` text COLLATE utf8mb4_unicode_ci,
  `dept_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `estimated_amount` decimal(14,2) DEFAULT NULL,
  `expected_date` date DEFAULT NULL,
  `opp_code` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `opp_name` varchar(140) COLLATE utf8mb4_unicode_ci NOT NULL,
  `origin_region_id` bigint DEFAULT NULL,
  `origin_region_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `shared_region_names` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `source` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `temporary_customer` bit(1) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKlvxce90bpc9wlj0iugfvgcp9s` (`opp_code`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_sales_quote`
--

DROP TABLE IF EXISTS `pms_sales_quote`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_sales_quote` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `creator_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `customer_name` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `dept_name` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `discount_rate` double DEFAULT NULL,
  `final_amount` decimal(14,2) DEFAULT NULL,
  `items_json` text COLLATE utf8mb4_unicode_ci,
  `opportunity_id` bigint DEFAULT NULL,
  `opportunity_name` varchar(140) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `quote_code` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `total_amount` decimal(14,2) DEFAULT NULL,
  `valid_until` date DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKn0bf9wtyntkd8wny9jvpn47s4` (`quote_code`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_sales_region`
--

DROP TABLE IF EXISTS `pms_sales_region`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_sales_region` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `description` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `manager_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `parent_dept` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `region_code` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `region_name` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK59hbxj06juiwvgeax75ajecln` (`region_code`),
  UNIQUE KEY `UKrswy1yb6r5bifxqmtar1yg0an` (`region_name`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_service_experience`
--

DROP TABLE IF EXISTS `pms_service_experience`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_service_experience` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `author_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `equipment_category` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `equipment_model` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `fault_symptom` text COLLATE utf8mb4_unicode_ci,
  `recommended_parts` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `root_cause` text COLLATE utf8mb4_unicode_ci,
  `solution` text COLLATE utf8mb4_unicode_ci,
  `title` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_service_ticket`
--

DROP TABLE IF EXISTS `pms_service_ticket`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_service_ticket` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `assignee_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `closed_at` datetime(6) DEFAULT NULL,
  `completed_at` datetime(6) DEFAULT NULL,
  `contract_code` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `contract_id` bigint DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `creator_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `customer_id` bigint DEFAULT NULL,
  `customer_name` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `equipment_model` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `equipment_no` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `evaluation_comment` text COLLATE utf8mb4_unicode_ci,
  `evaluation_score` int DEFAULT NULL,
  `fault_desc` text COLLATE utf8mb4_unicode_ci,
  `payment_plan` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `region_leader_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `repair_plan_attachment` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `request_attachment` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `service_type` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(25) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ticket_code` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `visit_assignee_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `warranty_approval_status` varchar(25) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKdgyotr368jg2f9yff2bsft55m` (`ticket_code`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_service_track_log`
--

DROP TABLE IF EXISTS `pms_service_track_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_service_track_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `log_time` datetime(6) DEFAULT NULL,
  `operator_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `progress_note` text COLLATE utf8mb4_unicode_ci,
  `replaced_parts` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ticket_id` bigint NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_sys_user`
--

DROP TABLE IF EXISTS `pms_sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `birthday` date DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `department` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `gender` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `password_hash` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `position` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `real_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `region_id` bigint DEFAULT NULL,
  `region_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `role` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKj1k3uu8cixp903tuqfn5oy14w` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pms_weekly_report`
--

DROP TABLE IF EXISTS `pms_weekly_report`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pms_weekly_report` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `issues` text COLLATE utf8mb4_unicode_ci,
  `leader_comment` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `next_week_plan` text COLLATE utf8mb4_unicode_ci,
  `region_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `reviewed_at` datetime(6) DEFAULT NULL,
  `reviewed_by` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `this_week_summary` text COLLATE utf8mb4_unicode_ci,
  `user_id` bigint DEFAULT NULL,
  `user_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `week_label` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
SET @@SESSION.SQL_LOG_BIN = @MYSQLDUMP_TEMP_LOG_BIN;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-08 19:56:18
