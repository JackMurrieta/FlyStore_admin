-- FLYSTORE 007: combos armados por el personal, reutilizando detalle_pedido y detalle_pedido_variante_producto.
--   · Un combo es un detalle_pedido «plantilla» SIN pedido (pedido_venta_id NULL): nombre, descripción,
--     imagen, precio (precio_unitario), activo y vigencia (fecha_inicio / fecha_fin, opcionales).
--     Sus piezas son filas de detalle_pedido_variante_producto con cantidad_en_combo.
--   · Al agregarlo al carrito se crea un detalle_pedido del pedido con combo_id = plantilla y una copia
--     de sus piezas; así el pedido conserva lo que se vendió aunque el combo cambie después.
-- Para bases que ya existen. Una base nueva ya lo recibe con 000.
-- Se puede ejecutar más de una vez. Solo agrega columnas opcionales y relaja pedido_venta_id; no borra datos.
BEGIN;
SET LOCAL search_path TO public;

ALTER TABLE public.detalle_pedido ALTER COLUMN pedido_venta_id DROP NOT NULL;
ALTER TABLE public.detalle_pedido ADD COLUMN IF NOT EXISTS activo boolean;
ALTER TABLE public.detalle_pedido ADD COLUMN IF NOT EXISTS fecha_fin date;
ALTER TABLE public.detalle_pedido ADD COLUMN IF NOT EXISTS fecha_inicio date;
ALTER TABLE public.detalle_pedido ADD COLUMN IF NOT EXISTS combo_id bigint;
ALTER TABLE public.detalle_pedido ADD COLUMN IF NOT EXISTS descripcion TEXT;
ALTER TABLE public.detalle_pedido ADD COLUMN IF NOT EXISTS imagen_url varchar(500);
ALTER TABLE public.detalle_pedido ADD COLUMN IF NOT EXISTS nombre varchar(120);

DO $combos$
BEGIN
    -- Mismo nombre que genera Hibernate en 000.
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fkm8jhy376r1pp4ftgas9xh7jsx') THEN
        ALTER TABLE public.detalle_pedido ADD CONSTRAINT FKm8jhy376r1pp4ftgas9xh7jsx
            FOREIGN KEY (combo_id) REFERENCES public.detalle_pedido;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'ck_detalle_pedido_vigencia') THEN
        ALTER TABLE public.detalle_pedido ADD CONSTRAINT ck_detalle_pedido_vigencia CHECK (fecha_fin >= fecha_inicio);
    END IF;
    -- Solo las líneas de un pedido apuntan a un combo; una plantilla nunca apunta a otra.
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'ck_detalle_pedido_combo_en_pedido') THEN
        ALTER TABLE public.detalle_pedido ADD CONSTRAINT ck_detalle_pedido_combo_en_pedido
            CHECK (combo_id IS NULL OR pedido_venta_id IS NOT NULL);
    END IF;
END
$combos$;

CREATE INDEX IF NOT EXISTS idx_detalle_pedido_combo ON detalle_pedido (combo_id);
CREATE INDEX IF NOT EXISTS idx_detalle_pedido_plantilla ON detalle_pedido (id) WHERE pedido_venta_id IS NULL;

COMMIT;
