-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: localhost    Database: sae-parking
-- ------------------------------------------------------
-- Server version	8.0.44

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `abonnement`
--

LOCK TABLES `abonnement` WRITE;
/*!40000 ALTER TABLE `abonnement` DISABLE KEYS */;
/*!40000 ALTER TABLE `abonnement` ENABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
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
  `Adresse` varchar(50) NOT NULL,
  `Ville` varchar(50) NOT NULL,
  `CodePostal` char(5) NOT NULL,
  `Couleur` varchar(50) DEFAULT NULL,
  `Hauteur` decimal(4,2) DEFAULT NULL,
  `TypeStationnement` tinyint NOT NULL,
  `Longitude` decimal(18,15) DEFAULT NULL,
  `Latitude` decimal(18,15) DEFAULT NULL,
  PRIMARY KEY (`IdLieu`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lieu`
--

LOCK TABLES `lieu` WRITE;
/*!40000 ALTER TABLE `lieu` DISABLE KEYS */;
INSERT INTO `lieu` VALUES (2,'Arnaud Bernard','Rue de la paix','Toulouse','31000',NULL,2.00,1,43.610483177881640,1.439235470824071);
/*!40000 ALTER TABLE `lieu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `methodecartepaiement`
--

DROP TABLE IF EXISTS `methodecartepaiement`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `methodecartepaiement` (
  `IdMethodeCP` int NOT NULL AUTO_INCREMENT,
  `Marque` varchar(30) NOT NULL,
  `QuatreDerniers` char(4) NOT NULL,
  `MoisExpiration` tinyint NOT NULL,
  `AnneeExpiration` smallint NOT NULL,
  `NomProprietaire` varchar(160) NOT NULL,
  `Token` varchar(200) NOT NULL,
  `Status` varchar(10) NOT NULL,
  `IdContact` int NOT NULL,
  PRIMARY KEY (`IdMethodeCP`),
  UNIQUE KEY `Token` (`Token`),
  KEY `IdContact` (`IdContact`),
  CONSTRAINT `methodecartepaiement_ibfk_1` FOREIGN KEY (`IdContact`) REFERENCES `contact` (`IdContact`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `methodecartepaiement`
--

LOCK TABLES `methodecartepaiement` WRITE;
/*!40000 ALTER TABLE `methodecartepaiement` DISABLE KEYS */;
INSERT INTO `methodecartepaiement` VALUES (2,'VISA','4321',12,2025,'Tom Minguez','tok_65416e34c9db423687ed44c074c4e24d','ACTIVE',4);
/*!40000 ALTER TABLE `methodecartepaiement` ENABLE KEYS */;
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
  `PayéLe` date DEFAULT NULL,
  `FinStationnement` datetime DEFAULT NULL,
  `Status` varchar(50) DEFAULT NULL,
  `DuréeEstimée` int DEFAULT NULL,
  `TypeStationnement` tinyint NOT NULL,
  `IdLieu` int NOT NULL,
  `Immat` char(9) NOT NULL,
  PRIMARY KEY (`IdStationnement`),
  KEY `IdLieu` (`IdLieu`),
  KEY `Immat` (`Immat`),
  CONSTRAINT `stationnement_ibfk_1` FOREIGN KEY (`IdLieu`) REFERENCES `lieu` (`IdLieu`),
  CONSTRAINT `stationnement_ibfk_2` FOREIGN KEY (`Immat`) REFERENCES `vehicule` (`Immat`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stationnement`
--

LOCK TABLES `stationnement` WRITE;
/*!40000 ALTER TABLE `stationnement` DISABLE KEYS */;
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
  `Status` varchar(12) NOT NULL,
  `Reference` varchar(120) NOT NULL,
  `DateTransaction` datetime NOT NULL,
  `IdMethodeCP` int NOT NULL,
  PRIMARY KEY (`IdTransaction`),
  UNIQUE KEY `Reference` (`Reference`),
  KEY `IdMethodeCP` (`IdMethodeCP`),
  CONSTRAINT `transaction_ibfk_1` FOREIGN KEY (`IdMethodeCP`) REFERENCES `methodecartepaiement` (`IdMethodeCP`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transaction`
--

LOCK TABLES `transaction` WRITE;
/*!40000 ALTER TABLE `transaction` DISABLE KEYS */;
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `typeabonnement`
--

LOCK TABLES `typeabonnement` WRITE;
/*!40000 ALTER TABLE `typeabonnement` DISABLE KEYS */;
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
  `Hauteur` decimal(2,2) DEFAULT NULL,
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
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `zoneparking`
--

LOCK TABLES `zoneparking` WRITE;
/*!40000 ALTER TABLE `zoneparking` DISABLE KEYS */;
INSERT INTO `zoneparking` VALUES (3,'Voiture',251,2);
/*!40000 ALTER TABLE `zoneparking` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-11-03 16:39:22
