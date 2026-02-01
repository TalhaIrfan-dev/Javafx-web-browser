-- MySQL dump 10.13  Distrib 8.0.41, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: browser_db
-- ------------------------------------------------------
-- Server version	9.2.0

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
-- Table structure for table `bookmarks`
--

DROP TABLE IF EXISTS `bookmarks`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bookmarks` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `name` varchar(255) NOT NULL,
  `url` text NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique_user_bookmark` (`user_id`,`url`(500)),
  CONSTRAINT `bookmarks_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bookmarks`
--

LOCK TABLES `bookmarks` WRITE;
/*!40000 ALTER TABLE `bookmarks` DISABLE KEYS */;
INSERT INTO `bookmarks` VALUES (2,1,'YouTube','https://www.youtube.com/','2025-11-26 12:59:14'),(3,1,'YouTube - Apps on Google Play','https://play.google.com/store/apps/details?id=com.google.android.youtube&hl=en','2025-11-26 12:59:41'),(5,7,'Facebook – log in or sign up','https://www.facebook.com/','2025-12-02 04:42:11');
/*!40000 ALTER TABLE `bookmarks` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `history`
--

DROP TABLE IF EXISTS `history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `history` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `url` text NOT NULL,
  `title` varchar(500) NOT NULL,
  `visited_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `history_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=632 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `history`
--

LOCK TABLES `history` WRITE;
/*!40000 ALTER TABLE `history` DISABLE KEYS */;
INSERT INTO `history` VALUES (317,3,'https://youtube.com/','Untitled Page','2025-11-29 13:03:50'),(318,3,'https://www.youtube.com/','Untitled Page','2025-11-29 13:03:52'),(319,3,'https://tiktok.com/','YouTube','2025-11-29 13:04:04'),(320,3,'https://www.tiktok.com/','Untitled Page','2025-11-29 13:04:04'),(321,3,'https://www.tiktok.com/explore','Untitled Page','2025-11-29 13:04:05'),(322,3,'https://www.tiktok.com/','Untitled Page','2025-11-29 13:04:19'),(323,3,'https://www.tiktok.com/','Untitled Page','2025-11-29 13:04:20'),(324,3,'https://www.tiktok.com/','Untitled Page','2025-11-29 13:04:22'),(325,3,'https://www.youtube.com/','Untitled Page','2025-11-29 13:04:24'),(326,3,'https://www.youtube.com/','Untitled Page','2025-11-29 13:04:25'),(327,3,'https://www.youtube.com/','youtube - Google Search','2025-11-29 13:04:36'),(328,3,'https://www.google.com/search?q=tiktok','Untitled Page','2025-11-29 13:04:58'),(329,3,'https://www.google.com/search?q=youtube&sca_esv=9c4703de7f2ab640&ei=fu8qaau2JZTd1sQPsLPhyAY&ved=0ahUKEwir7ZantpeRAxWUrpUCHbBZGGkQ4dUDCBE&uact=5&oq=youtube&gs_lp=Egxnd3Mtd2l6LXNlcnAiB3lvdXR1YmUyERAuGIAEGJECGLEDGIMBGIoFMhEQABiABBiRAhixAxiDARiKBTILEAAYgAQYkQIYigUyCxAAGIAEGJECGIoFMg4QABiABBiRAhixAxiKBTILEAAYgAQYsQMYgwEyCxAAGIAEGLEDGIMBMggQABiABBixAzILEAAYgAQYsQMYgwEyCxAAGIAEGLEDGIMBMiAQLhiABBiRAhixAxiDARiKBRiXBRjcBBjeBBjgBNgBAki4GlAtWPAVcAF4ApABBJgB8ASgAfcjqgEJMi0zLjUuMy4xuAEDyAEA-AEBmAIKoAKFF6gCFMICBBAAGEfCAhAQABiABBixAxhDGIMBGIoFwgINEAAYgAQYsQMYQxiKBcICChAAGIAEGEMYigXCAgUQABiABMICFhAAGIAEGEMYtAIY5wYYigUY6gLYAQHCAhwQLhiABBjRAxhDGLQCGOcGGMcBGIoFGOoC2AEBwgIWEC4YgAQYQxi0AhjnBhiKBRjqAtgBAcICIBAuGIAEGLQCGNQDGOUCGOcGGLcDGIoFGOoCGIoD2AEBwgIgEAAYgAQYtAIY1AMY5QIY5wYYtwMYigUY6gIYigPYAQHCAhAQABgDGLQCGOoCGI8B2AECwgIQEC4YAxi0AhjqAhiPAdgBAsICEBAuGIAEGLEDGEMYgwEYigXCAhEQLhiABBixAxjRAxiDARjHAcICHxAuGIAEGLEDGEMYgwEYigUYlwUY3AQY3gQY4ATYAQKYAyPxBSaWIMmGjR5riAYBkAYIugYECAEYB7oGBggCEAEYCpIHCTIuMC4xLjUuMqAH5VKyBwcyLTEuNS4yuAfYFsIHBzMtMi41LjPIB9UC&sclient=gws-wiz-serp','tiktok - Google Search','2025-11-29 13:05:04'),(330,3,'https://youtube.com/','Untitled Page','2025-11-29 13:05:24'),(331,3,'https://www.youtube.com/','Untitled Page','2025-11-29 13:05:24'),(332,3,'https://www.youtube.com/','Untitled Page','2025-11-29 13:05:29'),(333,3,'https://www.youtube.com/','Untitled Page','2025-11-29 13:05:32'),(334,3,'https://www.youtube.com/','Untitled Page','2025-11-29 13:05:35'),(335,3,'https://www.youtube.com/','Untitled Page','2025-11-29 13:05:36'),(336,3,'https://www.youtube.com/','YouTube','2025-11-29 13:05:37'),(337,3,'https://www.youtube.com/','YouTube','2025-11-29 13:05:38'),(338,3,'https://www.youtube.com/','Untitled Page','2025-11-29 13:05:39'),(339,3,'https://www.youtube.com/','Untitled Page','2025-11-29 13:05:39'),(598,7,'https://www.google.com/search?q=facebook','google.com','2025-12-02 04:40:44'),(599,7,'https://www.google.com/sorry/index?continue=https://www.google.com/search%3Fq%3Dfacebook&q=EgR5NJpIGNHbuckGIjB92jn99rV4IbAZqKIcIZchGfCell1KBw2uL0JFi0Ef8SV8ociT8qvySkes0SYMwWMyAnJSWgFD','google.com','2025-12-02 04:40:45'),(600,7,'https://www.google.com/sorry/index','google.com','2025-12-02 04:40:59'),(601,7,'https://www.google.com/search?q=facebook&google_abuse=GOOGLE_ABUSE_EXEMPTION%3DID%3D752df0f705491786:TM%3D1764650449:C%3Dr:IP%3D121.52.154.72-:S%3DHOA_U9oLxQoq2IjWw3uiOIE%3B+path%3D/%3B+domain%3Dgoogle.com%3B+expires%3DTue,+02-Dec-2025+07:40:49+GMT','google.com','2025-12-02 04:40:59'),(602,7,'https://www.google.com/search?q=facebook','google.com','2025-12-02 04:40:59'),(603,7,'https://www.google.com/search?q=facebook&sei=4G0uabf3FdikhbIP6_vCqA8','google.com','2025-12-02 04:41:00'),(604,7,'https://www.facebook.com/','facebook.com','2025-12-02 04:41:06'),(612,1,'https://www.google.com/search?q=youtube','google.com','2026-01-22 18:51:10'),(613,1,'https://www.google.com/search?q=youtube&sei=n3FyadOVA_GnseMPlv-agQw','google.com','2026-01-22 18:51:12'),(614,1,'https://www.google.com/search?q=youtube','google.com','2026-01-22 19:51:18'),(615,1,'https://www.google.com/search?q=youtube&sei=tn9yaY2EON2TseMPotrDyA0','google.com','2026-01-22 19:51:19'),(616,1,'https://www.google.com/search?q=youtube','google.com','2026-01-22 22:04:26'),(617,1,'https://www.google.com/search?q=youtube&sei=6p5yafaIM8D2seMPo_bsiQk','google.com','2026-01-22 22:04:28'),(618,1,'https://www.youtube.com/','youtube.com','2026-01-22 22:04:34'),(619,1,'https://www.youtube.com/results?search_query=tarzen','youtube.com','2026-01-22 22:04:55'),(620,1,'https://iba-sud.edu.pk/','iba-sud.edu.pk','2026-01-22 22:05:37'),(621,1,'https://www.google.com/search?q=pk','google.com','2026-01-22 22:06:03'),(622,1,'https://youtube.com/','youtube.com','2026-01-22 22:06:15'),(623,1,'https://www.youtube.com/','youtube.com','2026-01-22 22:06:15'),(624,1,'https://iba-suk.edu.pk/','iba-suk.edu.pk','2026-01-22 22:07:06'),(625,1,'https://tiktok.com/','tiktok.com','2026-01-22 22:07:33'),(626,1,'https://www.tiktok.com/','tiktok.com','2026-01-22 22:07:34'),(627,1,'https://www.tiktok.com/explore','tiktok.com','2026-01-22 22:07:36'),(628,1,'https://www.google.com/search?q=iba+suk','google.com','2026-01-22 22:08:09'),(629,1,'https://www.iba-suk.edu.pk/','iba-suk.edu.pk','2026-01-22 22:08:27'),(630,1,'https://www.iba-suk.edu.pk/sts/announcements','iba-suk.edu.pk','2026-01-22 22:08:48'),(631,1,'https://www.facebook.com/SukkurIBA.University/','facebook.com','2026-01-22 22:08:53');
/*!40000 ALTER TABLE `history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'admin','admin123','2025-11-26 07:09:30'),(2,'user','user123','2025-11-26 07:09:30'),(3,'yougesh','123','2025-11-26 10:56:03'),(5,'talha','12345678','2025-12-01 13:25:16'),(6,'mustafa','123','2025-12-01 13:39:32'),(7,'khadim','123','2025-12-01 14:03:10');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-02-01 18:48:38
