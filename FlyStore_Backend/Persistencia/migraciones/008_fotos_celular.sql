-- FLYSTORE 008: foto opcional para celular en los slides del carrusel del inicio.
--   · banner_sitio.imagen_movil_url: la tienda la muestra en pantallas de menos de 768 px; sin ella usa
--     imagen_url completa con relleno desenfocado.
--   · Las tarjetas de las líneas (Gorras, Perfumes, Tenis, Ropa) no necesitan columnas nuevas: su imagen va en
--     categoria.logo_url y su título, descripción y foto de celular en contenido_sitio (linea.{clave}.*).
-- Para bases que ya existen. Una base nueva ya lo recibe con 000.
-- Se puede ejecutar más de una vez. Solo agrega una columna opcional; no borra datos.
BEGIN;
SET LOCAL search_path TO public;

ALTER TABLE public.banner_sitio ADD COLUMN IF NOT EXISTS imagen_movil_url varchar(500);

COMMIT;
