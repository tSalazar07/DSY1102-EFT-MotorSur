-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 11-12-2026 a las 21:56:24
-- Versión del servidor: 10.11.19-MariaDB
-- Versión de PHP: 8.5.13

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `motorsur_db`
CREATE DATABASE IF NOT EXISTS motorsur_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE motorsur_db;
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `auto`
--

CREATE TABLE `auto` (
  `patente` varchar(10) NOT NULL,
  `cantidad_puertas` int(11) NOT NULL,
  `tipo_combustible` varchar(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `auto`
--

INSERT INTO `auto` (`patente`, `cantidad_puertas`, `tipo_combustible`) VALUES
('AAFG-23', 4, 'Diésel'),
('ABCD-12', 4, 'Bencina');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `camion`
--

CREATE TABLE `camion` (
  `patente` varchar(10) NOT NULL,
  `capacidad_toneladas` double NOT NULL,
  `cantidad_ejes` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `motocicleta`
--

CREATE TABLE `motocicleta` (
  `patente` varchar(10) NOT NULL,
  `cilindrada` int(11) NOT NULL,
  `tipo_moto` varchar(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `motocicleta`
--

INSERT INTO `motocicleta` (`patente`, `cilindrada`, `tipo_moto`) VALUES
('EFGH-34', 321, 'Naked');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `propietario`
--

CREATE TABLE `propietario` (
  `rut` varchar(12) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `telefono` varchar(20) NOT NULL,
  `correo` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `propietario`
--

INSERT INTO `propietario` (`rut`, `nombre`, `telefono`, `correo`) VALUES
('11.111.111-1', 'Carlos Mendoza', '+56911112222', 'cmendoza@correo.cl'),
('22.222.222-2', 'María Fernanda Rojas', '+56933334444', 'mrojas@correo.cl');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `vehiculo`
--

CREATE TABLE `vehiculo` (
  `patente` varchar(10) NOT NULL,
  `marca` varchar(50) NOT NULL,
  `modelo` varchar(50) NOT NULL,
  `anio` int(11) NOT NULL,
  `tipo_vehiculo` enum('AUTO','MOTOCICLETA','CAMION') NOT NULL,
  `estado` enum('INGRESADO','EN_DIAGNOSTICO','EN_REPARACION','ESPERA_REPUESTOS','LISTO_ENTREGA','ENTREGADO') NOT NULL DEFAULT 'INGRESADO',
  `rut_propietario` varchar(12) NOT NULL,
  `fecha_ingreso` date NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `vehiculo`
--

INSERT INTO `vehiculo` (`patente`, `marca`, `modelo`, `anio`, `tipo_vehiculo`, `estado`, `rut_propietario`, `fecha_ingreso`) VALUES
('AAFG-23', 'Hyundai', 'i30', 2012, 'AUTO', 'INGRESADO', '11.111.111-1', '2026-12-11'),
('ABCD-12', 'Toyota', 'Corolla', 2021, 'AUTO', 'EN_REPARACION', '11.111.111-1', '2026-12-11'),
('EFGH-34', 'Yamaha', 'MT-03', 2023, 'MOTOCICLETA', 'INGRESADO', '22.222.222-2', '2026-12-11');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `auto`
--
ALTER TABLE `auto`
  ADD PRIMARY KEY (`patente`);

--
-- Indices de la tabla `camion`
--
ALTER TABLE `camion`
  ADD PRIMARY KEY (`patente`);

--
-- Indices de la tabla `motocicleta`
--
ALTER TABLE `motocicleta`
  ADD PRIMARY KEY (`patente`);

--
-- Indices de la tabla `propietario`
--
ALTER TABLE `propietario`
  ADD PRIMARY KEY (`rut`);

--
-- Indices de la tabla `vehiculo`
--
ALTER TABLE `vehiculo`
  ADD PRIMARY KEY (`patente`),
  ADD KEY `fk_vehiculo_propietario` (`rut_propietario`);

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `auto`
--
ALTER TABLE `auto`
  ADD CONSTRAINT `fk_auto_vehiculo` FOREIGN KEY (`patente`) REFERENCES `vehiculo` (`patente`) ON DELETE CASCADE;

--
-- Filtros para la tabla `camion`
--
ALTER TABLE `camion`
  ADD CONSTRAINT `fk_camion_vehiculo` FOREIGN KEY (`patente`) REFERENCES `vehiculo` (`patente`) ON DELETE CASCADE;

--
-- Filtros para la tabla `motocicleta`
--
ALTER TABLE `motocicleta`
  ADD CONSTRAINT `fk_moto_vehiculo` FOREIGN KEY (`patente`) REFERENCES `vehiculo` (`patente`) ON DELETE CASCADE;

--
-- Filtros para la tabla `vehiculo`
--
ALTER TABLE `vehiculo`
  ADD CONSTRAINT `fk_vehiculo_propietario` FOREIGN KEY (`rut_propietario`) REFERENCES `propietario` (`rut`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
