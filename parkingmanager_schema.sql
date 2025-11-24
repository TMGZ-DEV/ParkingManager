CREATE DATABASE  IF NOT EXISTS `parkingmanager` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `parkingmanager`;
-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: localhost    Database: parkingmanager
-- ------------------------------------------------------
-- Server version	9.5.0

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
SET @MYSQLDUMP_TEMP_LOG_BIN = @@SESSION.SQL_LOG_BIN;
SET @@SESSION.SQL_LOG_BIN= 0;

--
-- GTID state at the beginning of the backup 
--

SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ 'e531dd98-bb35-11f0-815d-0a002700000f:1-16285';

--
-- Table structure for table `abonnement`
--

DROP TABLE IF EXISTS `abonnement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `abonnement` (
  `IdAbonnement` int NOT NULL AUTO_INCREMENT,
  `DateDebut` date NOT NULL,
  `DateFin` date NOT NULL,
  `IdTypeA` int NOT NULL,
  `IdContact` int NOT NULL,
  PRIMARY KEY (`IdAbonnement`),
  KEY `IdTypeA` (`IdTypeA`),
  KEY `IdContact` (`IdContact`),
  CONSTRAINT `abonnement_ibfk_1` FOREIGN KEY (`IdTypeA`) REFERENCES `typeabonnement` (`IdTypeA`),
  CONSTRAINT `abonnement_ibfk_2` FOREIGN KEY (`IdContact`) REFERENCES `contact` (`IdContact`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `abonnement`
--

LOCK TABLES `abonnement` WRITE;
/*!40000 ALTER TABLE `abonnement` DISABLE KEYS */;
/*!40000 ALTER TABLE `abonnement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cartepaiement`
--

DROP TABLE IF EXISTS `cartepaiement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cartepaiement` (
  `IdCartePaiement` int NOT NULL AUTO_INCREMENT,
  `Marque` varchar(30) NOT NULL,
  `QuatreDerniers` char(4) NOT NULL,
  `MoisExpiration` tinyint NOT NULL,
  `AnneeExpiration` smallint NOT NULL,
  `NomProprietaire` varchar(160) NOT NULL,
  `Token` varchar(200) NOT NULL,
  `Status` varchar(10) NOT NULL,
  `IdContact` int NOT NULL,
  PRIMARY KEY (`IdCartePaiement`),
  UNIQUE KEY `Token` (`Token`),
  KEY `IdContact` (`IdContact`),
  CONSTRAINT `cartepaiement_ibfk_1` FOREIGN KEY (`IdContact`) REFERENCES `contact` (`IdContact`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cartepaiement`
--

LOCK TABLES `cartepaiement` WRITE;
/*!40000 ALTER TABLE `cartepaiement` DISABLE KEYS */;
INSERT INTO `cartepaiement` VALUES (2,'VISA','4321',12,2025,'Tom Minguez','tok_65416e34c9db423687ed44c074c4e24d','ACTIVE',4);
/*!40000 ALTER TABLE `cartepaiement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contact`
--

DROP TABLE IF EXISTS `contact`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contact` (
  `IdContact` int NOT NULL AUTO_INCREMENT,
  `Prénom` varchar(50) NOT NULL,
  `Nom` varchar(50) NOT NULL,
  `Téléphone` varchar(15) NOT NULL,
  `Mail` varchar(50) NOT NULL,
  `MDPHash` varchar(65) NOT NULL,
  `Adresse` varchar(50) DEFAULT NULL,
  `CodePostal` char(5) DEFAULT NULL,
  `Ville` varchar(50) DEFAULT NULL,
  `Pays` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`IdContact`),
  UNIQUE KEY `Téléphone` (`Téléphone`),
  UNIQUE KEY `Mail` (`Mail`),
  UNIQUE KEY `MDPHash` (`MDPHash`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contact`
--

LOCK TABLES `contact` WRITE;
/*!40000 ALTER TABLE `contact` DISABLE KEYS */;
INSERT INTO `contact` VALUES (2,'Tom','Minguez','0102030102','tom@minguez.fr','$2a$12$tiowkRsTfyNrgXtc1clk.eKDsM9LBD3jDZ7Wt6kgmGRPB6wYXerlO','','','','--- SELECT ---'),(4,'admin','admin','admin','admin','$2a$12$E3V2CEqwnYR/mjlNI25RNOEDfMADZf5KtSAQZDaV3Uje0hxKDIvMm',NULL,NULL,NULL,NULL);
/*!40000 ALTER TABLE `contact` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lieu`
--

DROP TABLE IF EXISTS `lieu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lieu` (
  `IdLieu` int NOT NULL AUTO_INCREMENT,
  `Label` varchar(50) DEFAULT NULL,
  `Adresse` varchar(50) DEFAULT NULL,
  `Ville` varchar(50) NOT NULL,
  `CodePostal` char(5) NOT NULL,
  `Couleur` varchar(50) DEFAULT NULL,
  `Hauteur` decimal(4,2) DEFAULT NULL,
  `TypeStationnement` tinyint NOT NULL,
  `Longitude` decimal(18,15) DEFAULT NULL,
  `Latitude` decimal(18,15) DEFAULT NULL,
  PRIMARY KEY (`IdLieu`)
) ENGINE=InnoDB AUTO_INCREMENT=40 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lieu`
--

LOCK TABLES `lieu` WRITE;
/*!40000 ALTER TABLE `lieu` DISABLE KEYS */;
INSERT INTO `lieu` VALUES (2,'Parking Arnaud Bernard','Rue de la paix','Toulouse','31000',NULL,2.00,1,43.610483177881640,1.439235470824071),(3,'Parking Du Barry','4 rue du docteur Suzanne Noël','Toulouse','31300',NULL,2.70,1,NULL,NULL),(4,'Parking Capitole','Place du Capitole','Toulouse','31000',NULL,1.80,1,NULL,NULL),(5,'Parking Carnot','Boulevard Lazare Carnot','Toulouse','31000',NULL,1.90,1,NULL,NULL),(6,'Parking Compans-Caffarelli','9 Esplanade Compans Caffarelli','Toulouse','31000',NULL,1.80,1,NULL,NULL),(7,'Parking des Carmes','Place des Carmes','Toulouse','31000',NULL,1.80,1,NULL,NULL),(8,'Parking Esquirol','Place Esquirol','Toulouse','31000',NULL,1.80,1,NULL,NULL),(9,'Parking Europe','Place de l\'Europe','Toulouse','31000',NULL,1.90,1,NULL,NULL),(10,'Parking Gare-Marengo','Boulevard de Marengo','Toulouse','31500',NULL,1.80,1,NULL,NULL),(11,'Parking Grande Bretagne','1 rue Luce Boyals','Toulouse','31300',NULL,2.00,1,NULL,NULL),(12,'Parking Jean-Jaurès','Allées Jean-Jaurès','Toulouse','31000',NULL,1.90,1,NULL,NULL),(13,'Parking Jeanne d\'Arc','Place Jeanne d\'Arc','Toulouse','31000',NULL,1.80,1,NULL,NULL),(14,'Parking Matabiau','Boulevard Pierre Sémard','Toulouse','31500',NULL,1.85,1,NULL,NULL),(15,'Parking Matabiau-Ramblas','Allées Jean-Jaurès','Toulouse','31000',NULL,1.80,1,NULL,NULL),(16,'Parking Raymond Badiou','Rue André Savès','Toulouse','31300',NULL,3.00,1,NULL,NULL),(17,'Parking relais Arènes','Rue du 11 novembre 1918','Toulouse','31100',NULL,1.90,1,NULL,NULL),(18,'Parking relais Argoulets','Route d\'Agde','Toulouse','31500',NULL,1.90,1,NULL,NULL),(19,'Parking relais Balma-Gramont','Balma-Gramont','Toulouse','31130',NULL,1.90,1,NULL,NULL),(20,'Parking relais Basso Cambo','Avenue du Mirail','Toulouse','31100',NULL,2.00,1,NULL,NULL),(21,'Parking relais Borderouge','Borderouge','Toulouse','31200',NULL,1.90,1,NULL,NULL),(22,'Parking relais Jolimont','Avenue Léon Blum','Toulouse','31500',NULL,1.90,1,NULL,NULL),(23,'Parking relais Oncopole - Lise Enjalbert','Avenue Irène Joliot Curie','Toulouse','31100',NULL,2.00,1,NULL,NULL),(24,'Parking relais Ramonville','4 Avenue Flora Tristan','Ramonville-Saint-Agne','31520',NULL,1.90,1,NULL,NULL),(25,'Parking relais La Vache','La Vache','Toulouse','31200',NULL,1.90,1,NULL,NULL),(26,'Parking Saint-Aubin','Place Saint-Aubin','Toulouse','31000',NULL,1.80,1,NULL,NULL),(27,'Parking Saint-Cyprien','Place intérieure Saint-Cyprien','Toulouse','31300',NULL,2.00,1,NULL,NULL),(28,'Parking Saint-Etienne','Place Saint-Etienne','Toulouse','31000',NULL,1.90,1,NULL,NULL),(29,'Parking Saint-Georges','Place Saint-Georges','Toulouse','31000',NULL,1.80,1,NULL,NULL),(30,'Parking Saint-Michel','Allées Paul Feuga','Toulouse','31000',NULL,1.90,1,NULL,NULL),(31,'Parking Victor-Hugo','Place Victor-Hugo','Toulouse','31000',NULL,1.80,1,NULL,NULL),(32,'Parking Viguerie','Quai de la Viguerie','Toulouse','31300',NULL,2.00,1,NULL,NULL),(33,'Parking Boule','Rue de la Boule','Toulouse','31000',NULL,2.00,1,NULL,NULL),(34,'Parking Vélodrome','Allée du Vélodrome','Toulouse','31300',NULL,2.00,1,NULL,NULL),(35,'Zone Centre Ville',NULL,'Toulouse','31000','Jaune',NULL,0,NULL,NULL),(36,'Zone Faubourgs',NULL,'Toulouse','31000','Orange',NULL,0,NULL,NULL),(37,'Zone Faubourgs Commercant',NULL,'Toulouse','31000','Rouge',NULL,0,NULL,NULL),(38,'Zone Moyenne Durée',NULL,'Toulouse','31000','Verte',NULL,0,NULL,NULL),(39,'Zone Gratuite',NULL,'Toulouse','31000','Blueue',NULL,0,NULL,NULL);
/*!40000 ALTER TABLE `lieu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stationnement`
--

DROP TABLE IF EXISTS `stationnement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stationnement` (
  `IdStationnement` int NOT NULL AUTO_INCREMENT,
  `DebutStationnement` datetime DEFAULT NULL,
  `FinStationnement` datetime DEFAULT NULL,
  `Statut` varchar(50) DEFAULT NULL,
  `DuréeEstimée` int DEFAULT NULL,
  `TypeStationnement` tinyint NOT NULL,
  `IdLieu` int NOT NULL,
  `Immat` char(9) NOT NULL,
  PRIMARY KEY (`IdStationnement`),
  KEY `IdLieu` (`IdLieu`),
  KEY `Immat` (`Immat`),
  CONSTRAINT `stationnement_ibfk_1` FOREIGN KEY (`IdLieu`) REFERENCES `lieu` (`IdLieu`),
  CONSTRAINT `stationnement_ibfk_2` FOREIGN KEY (`Immat`) REFERENCES `vehicule` (`Immat`)
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stationnement`
--

LOCK TABLES `stationnement` WRITE;
/*!40000 ALTER TABLE `stationnement` DISABLE KEYS */;
INSERT INTO `stationnement` VALUES (1,'2025-11-18 09:00:00','2025-11-18 10:30:00','TERMINE',90,1,2,'AB-123-CD'),(2,'2025-11-18 08:45:00',NULL,'EN_COURS',NULL,0,35,'CD-456-EF'),(4,'2025-11-17 18:30:00','2025-11-17 20:00:00','TERMINE',90,1,31,'CD-456-EF'),(21,'2025-11-23 17:15:48','2025-11-23 18:15:00','TERMINE',60,1,2,'AB-123-CD'),(22,'2025-11-23 22:44:09',NULL,'EN_COURS',60,1,2,'AB-123-CD');
/*!40000 ALTER TABLE `stationnement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transaction`
--

DROP TABLE IF EXISTS `transaction`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transaction` (
  `IdTransaction` int NOT NULL AUTO_INCREMENT,
  `TypeTransaction` varchar(15) NOT NULL,
  `MontantCentimes` int NOT NULL,
  `Reference` varchar(120) NOT NULL,
  `DateTransaction` datetime NOT NULL,
  `IdCartePaiement` int NOT NULL,
  PRIMARY KEY (`IdTransaction`),
  UNIQUE KEY `Reference` (`Reference`),
  KEY `IdMethodeCP` (`IdCartePaiement`),
  CONSTRAINT `transaction_ibfk_1` FOREIGN KEY (`IdCartePaiement`) REFERENCES `cartepaiement` (`IdCartePaiement`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transaction`
--

LOCK TABLES `transaction` WRITE;
/*!40000 ALTER TABLE `transaction` DISABLE KEYS */;
INSERT INTO `transaction` VALUES (5,'PONCTUEL',300,'TRV-20251123-42-860','2025-11-23 22:43:43',2);
/*!40000 ALTER TABLE `transaction` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `typeabonnement`
--

DROP TABLE IF EXISTS `typeabonnement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `typeabonnement` (
  `IdTypeA` int NOT NULL AUTO_INCREMENT,
  `Label` varchar(50) NOT NULL,
  `Prix` decimal(19,4) NOT NULL,
  PRIMARY KEY (`IdTypeA`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `typeabonnement`
--

LOCK TABLES `typeabonnement` WRITE;
/*!40000 ALTER TABLE `typeabonnement` DISABLE KEYS */;
INSERT INTO `typeabonnement` VALUES (1,'Résident annuel',135.0000),(2,'Résident annuel + transport',100.0000),(3,'Résident véhicule électrique',0.0000),(4,'Résident hebdomadaire',4.0000),(5,'Résident quinzaine',7.5000);
/*!40000 ALTER TABLE `typeabonnement` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `vehicule`
--

DROP TABLE IF EXISTS `vehicule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `vehicule` (
  `Immat` char(9) NOT NULL,
  `Hauteur` decimal(4,2) DEFAULT NULL,
  `TypeLabel` varchar(50) NOT NULL,
  `IdContact` int NOT NULL,
  `Defaut` tinyint NOT NULL,
  PRIMARY KEY (`Immat`),
  KEY `IdContact` (`IdContact`),
  CONSTRAINT `vehicule_ibfk_1` FOREIGN KEY (`IdContact`) REFERENCES `contact` (`IdContact`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `vehicule`
--

LOCK TABLES `vehicule` WRITE;
/*!40000 ALTER TABLE `vehicule` DISABLE KEYS */;
INSERT INTO `vehicule` VALUES ('AB-123-CD',1.80,'Voiture',4,1),('AZ-123-BX',1.75,'Voiture',4,0),('CD-456-EF',1.75,'Voiture',2,0);
/*!40000 ALTER TABLE `vehicule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `zoneparking`
--

DROP TABLE IF EXISTS `zoneparking`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `zoneparking` (
  `IdZoneParking` int NOT NULL AUTO_INCREMENT,
  `TypeZone` varchar(50) DEFAULT NULL,
  `NbPlace` int DEFAULT NULL,
  `IdLieu` int NOT NULL,
  PRIMARY KEY (`IdZoneParking`),
  KEY `IdLieu` (`IdLieu`),
  CONSTRAINT `zoneparking_ibfk_1` FOREIGN KEY (`IdLieu`) REFERENCES `lieu` (`IdLieu`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `zoneparking`
--

LOCK TABLES `zoneparking` WRITE;
/*!40000 ALTER TABLE `zoneparking` DISABLE KEYS */;
INSERT INTO `zoneparking` VALUES (3,'Voiture',251,2),(4,'Voiture',466,3),(5,'Voiture',840,4),(6,'Voiture',349,5),(7,'Voiture',990,6),(8,'Voiture',496,7),(9,'Voiture',NULL,8),(10,'Voiture',345,9),(11,'Voiture',400,10),(12,'Voiture',442,11),(13,'Voiture',1172,12),(14,'Voiture',390,13),(15,'Voiture',400,14),(16,'Voiture',400,15),(17,'Voiture',555,16),(18,'Voiture',518,17),(19,'Voiture',1038,18),(20,'Voiture',1492,19),(21,'Voiture',780,20),(22,'Voiture',1165,21),(23,'Voiture',285,22),(24,'Voiture',500,23),(25,'Voiture',346,24),(26,'Voiture',500,25),(27,'Voiture',260,26),(28,'Voiture',390,27),(29,'Voiture',434,28),(30,'Voiture',1482,29),(31,'Voiture',439,30),(32,'Voiture',419,31),(33,'Voiture',90,32),(34,'Voiture',34,33),(35,'Voiture',40,34);
/*!40000 ALTER TABLE `zoneparking` ENABLE KEYS */;
UNLOCK TABLES;
SET @@SESSION.SQL_LOG_BIN = @MYSQLDUMP_TEMP_LOG_BIN;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-11-24  9:05:49
