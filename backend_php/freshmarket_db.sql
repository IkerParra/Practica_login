-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 18-12-2026 a las 16:28:53
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `freshmarket_db`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `lineas_pedido`
--

CREATE TABLE `lineas_pedido` (
  `id` int(11) NOT NULL,
  `pedido_id` int(11) NOT NULL,
  `producto_id` int(11) NOT NULL,
  `cantidad` int(11) NOT NULL,
  `precio_unitario` decimal(10,2) NOT NULL
) ;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `pedidos`
--

CREATE TABLE `pedidos` (
  `id` int(11) NOT NULL,
  `cliente_nombre` varchar(100) NOT NULL,
  `direccion` varchar(200) NOT NULL,
  `total` decimal(10,2) NOT NULL,
  `fecha_pedido` datetime NOT NULL DEFAULT current_timestamp()
) ;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `productos`
--

CREATE TABLE `productos` (
  `id` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `descripcion` text DEFAULT NULL,
  `categoria` varchar(50) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `stock` int(11) NOT NULL DEFAULT 0,
  `imagen_url` varchar(255) DEFAULT NULL
) ;

--
-- Volcado de datos para la tabla `productos`
--

INSERT INTO `productos` (`id`, `nombre`, `descripcion`, `categoria`, `precio`, `stock`, `imagen_url`) VALUES
(1, 'Leche entera 1 L', 'Leche entera UHT.', 'Lacteos', 1.15, 42, 'https://images.unsplash.com/photo-1563636619-e9143da7973b?w=600'),
(2, 'Leche semidesnatada 1 L', 'Leche semidesnatada UHT.', 'Lacteos', 1.09, 35, 'https://images.unsplash.com/photo-1563636619-e9143da7973b?w=600'),
(3, 'Yogur natural pack 4', 'Pack de cuatro yogures naturales.', 'Lacteos', 1.49, 28, 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=600'),
(4, 'Queso curado 250 g', 'Queso curado en porciones.', 'Lacteos', 3.25, 16, 'https://images.unsplash.com/photo-1486297678162-eb2a19b0a32d?w=600'),
(5, 'Manzanas rojas 1 kg', 'Manzanas rojas frescas.', 'Fruteria', 2.10, 30, 'https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=600'),
(6, 'Platanos 1 kg', 'Platanos de temporada.', 'Fruteria', 1.79, 24, 'https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=600'),
(7, 'Aguacate Hass unidad', 'Aguacate Hass listo para consumir.', 'Fruteria', 1.35, 18, 'https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=600'),
(8, 'Tomates 1 kg', 'Tomates frescos para ensalada.', 'Fruteria', 2.25, 22, 'https://images.unsplash.com/photo-1546094096-0df4bcaaa337?w=600'),
(9, 'Barra de pan', 'Barra de pan de trigo.', 'Panaderia', 0.85, 50, 'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=600'),
(10, 'Croissant unidad', 'Croissant de mantequilla.', 'Panaderia', 1.10, 20, 'https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=600'),
(11, 'Agua mineral 1.5 L', 'Agua mineral natural.', 'Bebidas', 0.65, 60, 'https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=600'),
(12, 'Zumo de naranja 1 L', 'Zumo de naranja.', 'Bebidas', 2.05, 19, 'https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=600'),
(13, 'Arroz redondo 1 kg', 'Arroz redondo de grano medio.', 'Despensa', 1.45, 40, 'https://images.unsplash.com/photo-1586201375761-83865001e31c?w=600'),
(14, 'Pasta espagueti 500 g', 'Pasta de trigo duro.', 'Despensa', 1.20, 33, 'https://images.unsplash.com/photo-1551462147-ff29053bfc14?w=600'),
(15, 'Aceite de oliva 1 L', 'Aceite de oliva.', 'Despensa', 8.90, 12, 'https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=600');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `lineas_pedido`
--
ALTER TABLE `lineas_pedido`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_lineas_pedido_pedido_id` (`pedido_id`),
  ADD KEY `idx_lineas_pedido_producto_id` (`producto_id`);

--
-- Indices de la tabla `pedidos`
--
ALTER TABLE `pedidos`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_pedidos_fecha` (`fecha_pedido`);

--
-- Indices de la tabla `productos`
--
ALTER TABLE `productos`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `lineas_pedido`
--
ALTER TABLE `lineas_pedido`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `pedidos`
--
ALTER TABLE `pedidos`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `productos`
--
ALTER TABLE `productos`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `lineas_pedido`
--
ALTER TABLE `lineas_pedido`
  ADD CONSTRAINT `fk_lineas_pedido_pedido` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_lineas_pedido_producto` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
