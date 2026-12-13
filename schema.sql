CREATE DATABASE  IF NOT EXISTS `campus_lost_found` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `campus_lost_found`;
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: campus_lost_found
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `category`
--

DROP TABLE IF EXISTS `category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `category` (
  `Category_id` int NOT NULL,
  `Category_name` varchar(50) NOT NULL,
  `Description` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`Category_id`),
  UNIQUE KEY `Category_name` (`Category_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `claim`
--

DROP TABLE IF EXISTS `claim`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `claim` (
  `Claim_id` int NOT NULL AUTO_INCREMENT,
  `Claim_date` date NOT NULL,
  `Ownership_proof` varchar(255) DEFAULT NULL,
  `Claim_status` varchar(30) NOT NULL,
  `User_id` int NOT NULL,
  `Found_id` int NOT NULL,
  PRIMARY KEY (`Claim_id`),
  KEY `User_id` (`User_id`),
  KEY `claim_ibfk_2` (`Found_id`),
  CONSTRAINT `claim_ibfk_1` FOREIGN KEY (`User_id`) REFERENCES `user` (`User_id`),
  CONSTRAINT `claim_ibfk_2` FOREIGN KEY (`Found_id`) REFERENCES `found_item` (`Found_id`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `found_item`
--

DROP TABLE IF EXISTS `found_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `found_item` (
  `Found_id` int NOT NULL AUTO_INCREMENT,
  `Item_name` varchar(100) NOT NULL,
  `Description` varchar(255) DEFAULT NULL,
  `Found_date` date NOT NULL,
  `Color` varchar(50) DEFAULT NULL,
  `Identifying_Mark` varchar(255) DEFAULT NULL,
  `Status` varchar(30) NOT NULL,
  `User_id` int NOT NULL,
  `Category_id` int NOT NULL,
  `Location_id` int NOT NULL,
  PRIMARY KEY (`Found_id`),
  KEY `User_id` (`User_id`),
  KEY `Category_id` (`Category_id`),
  KEY `Location_id` (`Location_id`),
  CONSTRAINT `found_item_ibfk_1` FOREIGN KEY (`User_id`) REFERENCES `user` (`User_id`),
  CONSTRAINT `found_item_ibfk_2` FOREIGN KEY (`Category_id`) REFERENCES `category` (`Category_id`),
  CONSTRAINT `found_item_ibfk_3` FOREIGN KEY (`Location_id`) REFERENCES `location` (`Location_id`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `handover`
--

DROP TABLE IF EXISTS `handover`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `handover` (
  `Handover_id` int NOT NULL AUTO_INCREMENT,
  `Handover_date` date NOT NULL,
  `Handover_location` varchar(30) NOT NULL,
  `Remarks` varchar(255) DEFAULT NULL,
  `Claim_id` int NOT NULL,
  `User_id` int NOT NULL,
  PRIMARY KEY (`Handover_id`),
  UNIQUE KEY `uq_handover_claim` (`Claim_id`),
  KEY `User_id` (`User_id`),
  CONSTRAINT `handover_ibfk_1` FOREIGN KEY (`Claim_id`) REFERENCES `claim` (`Claim_id`),
  CONSTRAINT `handover_ibfk_2` FOREIGN KEY (`User_id`) REFERENCES `user` (`User_id`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `item_match`
--

DROP TABLE IF EXISTS `item_match`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `item_match` (
  `Match_id` int NOT NULL AUTO_INCREMENT,
  `Match_date` date NOT NULL,
  `Match_score` decimal(5,2) DEFAULT NULL,
  `Match_status` varchar(30) NOT NULL,
  `Lost_id` int NOT NULL,
  `Found_id` int NOT NULL,
  PRIMARY KEY (`Match_id`),
  UNIQUE KEY `uq_item_match_pair` (`Lost_id`,`Found_id`),
  KEY `item_match_ibfk_2` (`Found_id`),
  CONSTRAINT `item_match_ibfk_1` FOREIGN KEY (`Lost_id`) REFERENCES `lost_item` (`Lost_id`),
  CONSTRAINT `item_match_ibfk_2` FOREIGN KEY (`Found_id`) REFERENCES `found_item` (`Found_id`)
) ENGINE=InnoDB AUTO_INCREMENT=33 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `location`
--

DROP TABLE IF EXISTS `location`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `location` (
  `Location_id` int NOT NULL,
  `Location_name` varchar(100) NOT NULL,
  `Building` varchar(100) NOT NULL,
  `Description` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`Location_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `lost_item`
--

DROP TABLE IF EXISTS `lost_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lost_item` (
  `Lost_id` int NOT NULL AUTO_INCREMENT,
  `Item_name` varchar(100) NOT NULL,
  `Description` varchar(255) DEFAULT NULL,
  `Lost_date` date NOT NULL,
  `Color` varchar(50) DEFAULT NULL,
  `Identifying_Mark` varchar(255) DEFAULT NULL,
  `Status` varchar(30) NOT NULL,
  `User_id` int NOT NULL,
  `Category_id` int NOT NULL,
  `Location_id` int NOT NULL,
  PRIMARY KEY (`Lost_id`),
  KEY `User_id` (`User_id`),
  KEY `Category_id` (`Category_id`),
  KEY `Location_id` (`Location_id`),
  CONSTRAINT `lost_item_ibfk_1` FOREIGN KEY (`User_id`) REFERENCES `user` (`User_id`),
  CONSTRAINT `lost_item_ibfk_2` FOREIGN KEY (`Category_id`) REFERENCES `category` (`Category_id`),
  CONSTRAINT `lost_item_ibfk_3` FOREIGN KEY (`Location_id`) REFERENCES `location` (`Location_id`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notification`
--

DROP TABLE IF EXISTS `notification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification` (
  `Notification_id` int NOT NULL AUTO_INCREMENT,
  `Notification_type` varchar(50) NOT NULL,
  `Message` varchar(255) NOT NULL,
  `Notification_date` date NOT NULL,
  `Is_read` varchar(20) NOT NULL,
  `User_id` int NOT NULL,
  PRIMARY KEY (`Notification_id`),
  KEY `User_id` (`User_id`),
  CONSTRAINT `notification_ibfk_1` FOREIGN KEY (`User_id`) REFERENCES `user` (`User_id`)
) ENGINE=InnoDB AUTO_INCREMENT=81 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `User_id` int NOT NULL,
  `Name` varchar(100) NOT NULL,
  `Email` varchar(100) NOT NULL,
  `Phone` varchar(15) DEFAULT NULL,
  `User_type` varchar(20) NOT NULL,
  `Department` varchar(100) NOT NULL,
  `Registration_date` date NOT NULL,
  PRIMARY KEY (`User_id`),
  UNIQUE KEY `Email` (`Email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `verification`
--

DROP TABLE IF EXISTS `verification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `verification` (
  `Verification_id` int NOT NULL AUTO_INCREMENT,
  `Verification_date` date NOT NULL,
  `Verification_status` varchar(30) NOT NULL,
  `Remarks` varchar(255) DEFAULT NULL,
  `Claim_id` int NOT NULL,
  `User_id` int NOT NULL,
  PRIMARY KEY (`Verification_id`),
  KEY `User_id` (`User_id`),
  KEY `verification_ibfk_1` (`Claim_id`),
  CONSTRAINT `verification_ibfk_1` FOREIGN KEY (`Claim_id`) REFERENCES `claim` (`Claim_id`),
  CONSTRAINT `verification_ibfk_2` FOREIGN KEY (`User_id`) REFERENCES `user` (`User_id`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-13 23:05:39
