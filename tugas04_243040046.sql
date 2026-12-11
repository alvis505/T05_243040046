-- phpMyAdmin SQL Dump
-- version 5.2.0
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3306
-- Generation Time: Dec 05, 2026 at 01:45 PM
-- Server version: 8.0.30
-- PHP Version: 8.1.10

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `tugas04_243040046`
--
CREATE DATABASE IF NOT EXISTS `tugas04_243040046` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `tugas04_243040046`;

-- --------------------------------------------------------

--
-- Table structure for table `barang`
--

DROP TABLE IF EXISTS `barang`;
CREATE TABLE `barang` (
  `kode` varchar(20) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `kategori` varchar(30) NOT NULL,
  `jumlah` int NOT NULL,
  `harga` decimal(12,2) NOT NULL
) ;

--
-- Dumping data for table `barang`
--

INSERT INTO `barang` (`kode`, `nama`, `kategori`, `jumlah`, `harga`) VALUES
('ATK-001', 'Buku Tulis', 'Alat Tulis', 100, '5000.00'),
('ATK-002', 'Pensil 2B', 'Alat Tulis', 200, '2500.00'),
('ATK-003', 'Penghapus', 'Alat Tulis', 3, '1500.00'),
('ATK-004', 'Pulpen', 'Alat Tulis', 150, '3000.00'),
('ELK-001', 'Kabel USB', 'Elektronik', 40, '15000.00'),
('ELK-002', 'Mouse', 'Elektronik', 25, '85000.00'),
('ELK-003', 'Keyboard', 'Elektronik', 15, '150000.00'),
('ELK-004', 'Lampu LED', 'Elektronik', 60, '20000.00'),
('PRB-001', 'Kursi', 'Perabot', 12, '250000.00'),
('PRB-002', 'Meja Belajar', 'Perabot', 8, '450000.00');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `barang`
--
ALTER TABLE `barang`
  ADD PRIMARY KEY (`kode`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
