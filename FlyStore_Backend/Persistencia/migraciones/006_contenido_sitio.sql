-- FLYSTORE 006: contenido del sitio que el personal cambia sin tocar el código.
--   · banner_sitio: slides del carrusel principal (CARRUSEL) y tarjetas promocionales (PROMOCION).
--   · contenido_sitio: textos sueltos por clave (títulos del inicio, contacto del pie).
--   · seccion_inicio / seccion_inicio_producto: filas de productos del inicio («Productos destacados»
--     y las que el personal agregue), con los productos elegidos a mano y su orden.
-- Para bases que ya existen. Una base nueva ya lo recibe con 000 (generado desde las entidades).
-- Se puede ejecutar más de una vez: crea lo que falta y solo carga el contenido inicial si está vacío.
-- No borra ni modifica datos existentes.
BEGIN;
SET LOCAL search_path TO public;

CREATE TABLE IF NOT EXISTS public.banner_sitio (
    activo boolean NOT NULL,
    orden integer NOT NULL,
    fecha_actualizacion timestamp(6) with time zone,
    id bigserial NOT NULL,
    enlace varchar(500),
    imagen_url varchar(500),
    subtitulo varchar(500),
    texto_boton varchar(255),
    titulo varchar(255),
    ubicacion varchar(255) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS public.contenido_sitio (
    fecha_actualizacion timestamp(6) with time zone,
    clave varchar(255) NOT NULL,
    valor TEXT,
    PRIMARY KEY (clave)
);

CREATE TABLE IF NOT EXISTS public.seccion_inicio (
    activo boolean NOT NULL,
    orden integer NOT NULL,
    fecha_actualizacion timestamp(6) with time zone,
    id bigserial NOT NULL,
    subtitulo varchar(500),
    titulo varchar(255) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS public.seccion_inicio_producto (
    orden integer NOT NULL,
    producto_id bigint NOT NULL,
    seccion_inicio_id bigint NOT NULL,
    PRIMARY KEY (producto_id, seccion_inicio_id)
);

DO $llaves$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk9txnwx71aqt1syiqco7dyg2s6') THEN
        ALTER TABLE public.seccion_inicio_producto ADD CONSTRAINT FK9txnwx71aqt1syiqco7dyg2s6
            FOREIGN KEY (producto_id) REFERENCES public.producto;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fkikufs4lbbk40c2lgsfoivil36') THEN
        ALTER TABLE public.seccion_inicio_producto ADD CONSTRAINT FKikufs4lbbk40c2lgsfoivil36
            FOREIGN KEY (seccion_inicio_id) REFERENCES public.seccion_inicio;
    END IF;
END
$llaves$;

-- Mismo bloque que el final de 000_esquema_inicial.sql.
CREATE INDEX IF NOT EXISTS idx_banner_sitio_ubicacion ON banner_sitio (ubicacion, orden);
CREATE INDEX IF NOT EXISTS idx_seccion_inicio_producto_seccion ON seccion_inicio_producto (seccion_inicio_id, orden);
ALTER TABLE public.banner_sitio ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.contenido_sitio ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.seccion_inicio ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.seccion_inicio_producto ENABLE ROW LEVEL SECURITY;

-- Contenido inicial: el mismo que hoy está escrito en el frontend. Las imágenes del carrusel quedan
-- en /public/carrusel del frontend; el personal puede reemplazarlas por fotos subidas a Storage.
INSERT INTO banner_sitio (ubicacion, titulo, subtitulo, texto_boton, enlace, imagen_url, orden, activo, fecha_actualizacion)
SELECT 'CARRUSEL', 'Descubre nuestra colección', 'Encuentra productos de calidad para tu estilo', 'Ver productos',
       '/categoria/caps', '/carrusel/carrusel' || n || '.webp', n, true, now()
FROM generate_series(1, 5) AS n
WHERE NOT EXISTS (SELECT 1 FROM banner_sitio);

INSERT INTO banner_sitio (ubicacion, titulo, subtitulo, enlace, orden, activo, fecha_actualizacion)
SELECT 'PROMOCION', t.titulo, t.subtitulo, '/preguntas-frecuentes', t.orden, true, now()
FROM (VALUES ('Envío gratis', 'En compras mayores a $500', 1),
             ('Garantía extendida', '12 meses en todos los productos', 2),
             ('Atención 24/7', 'Soporte vía WhatsApp', 3)) AS t(titulo, subtitulo, orden)
WHERE NOT EXISTS (SELECT 1 FROM banner_sitio WHERE ubicacion = 'PROMOCION');

INSERT INTO contenido_sitio (clave, valor, fecha_actualizacion)
VALUES ('inicio.lineas.titulo', 'Nuestras líneas de producto', now()),
       ('inicio.lineas.subtitulo', 'Explora nuestras categorías', now()),
       ('tienda.descripcion', 'Gorras, ropa, perfumes y tenis. Ciudad Obregón, Sonora.', now()),
       ('contacto.correo', 'flycontact555@gmail.com', now()),
       ('contacto.whatsapp', '', now()),
       ('contacto.ciudad', 'Ciudad Obregón, Sonora, México', now())
ON CONFLICT (clave) DO NOTHING;

-- «Productos destacados» con los cuatro productos visibles más recientes (el personal los cambia después).
DO $destacados$
DECLARE
    seccion_id bigint;
BEGIN
    IF EXISTS (SELECT 1 FROM seccion_inicio) THEN
        RETURN;
    END IF;
    INSERT INTO seccion_inicio (titulo, subtitulo, orden, activo, fecha_actualizacion)
        VALUES ('Productos destacados', 'Descubre nuestra selección especial', 1, true, now())
        RETURNING id INTO seccion_id;
    INSERT INTO seccion_inicio_producto (seccion_inicio_id, producto_id, orden)
    SELECT seccion_id, x.id, row_number() OVER (ORDER BY x.id DESC)
    FROM (
        SELECT p.id FROM producto p
        WHERE cast(p.estado_producto AS text) IN ('PUBLICADO', 'STOCK_BAJO')
          AND EXISTS (SELECT 1 FROM variante_producto v WHERE v.producto_id = p.id AND v.stock > 0)
          AND EXISTS (SELECT 1 FROM precio_producto pp WHERE pp.producto_id = p.id AND pp.precio IS NOT NULL)
        ORDER BY p.id DESC
        LIMIT 4
    ) AS x;
END
$destacados$;

COMMIT;

-- Comprobación: cuatro tablas nuevas con su contenido inicial.
SELECT 'banner_sitio' AS tabla, count(*) FROM banner_sitio
UNION ALL SELECT 'contenido_sitio', count(*) FROM contenido_sitio
UNION ALL SELECT 'seccion_inicio', count(*) FROM seccion_inicio
UNION ALL SELECT 'seccion_inicio_producto', count(*) FROM seccion_inicio_producto;
