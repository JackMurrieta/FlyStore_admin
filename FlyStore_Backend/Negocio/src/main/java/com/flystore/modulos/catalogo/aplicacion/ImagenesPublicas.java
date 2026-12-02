package com.flystore.modulos.catalogo.aplicacion;

import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.catalogo.aplicacion.modelo.ArchivoImagen;
import com.flystore.modulos.catalogo.aplicacion.modelo.ImagenAlmacenada;
import com.flystore.modulos.catalogo.aplicacion.puertos.IAlmacenImagenes;
import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Fotos públicas del sitio que sube el personal fuera del catálogo: logos de marca y fotos del carrusel.
 * Usa el mismo Storage que las fotos de producto (IAlmacenImagenes) y la misma compensación: si la
 * transacción se revierte, la foto recién subida se retira; la foto reemplazada se borra al confirmar.
 * Las URLs que no subió el backend (p. ej. /carrusel/carrusel1.webp del frontend) nunca se borran.
 */
@Component
public class ImagenesPublicas {

    private static final Logger logger = LoggerFactory.getLogger(ImagenesPublicas.class);

    private final IAlmacenImagenes almacenImagenes;

    public ImagenesPublicas(IAlmacenImagenes almacenImagenes) {
        this.almacenImagenes = almacenImagenes;
    }

    /** Revisa que sea una imagen JPG, PNG o WEBP real de hasta 5 MB. */
    public void validar(ArchivoImagen imagen) {
        if (imagen == null || imagen.contenido() == null || imagen.contenido().length == 0)
            throw invalido("Selecciona una imagen");
        byte[] datos = imagen.contenido();
        if (datos.length > ArchivoImagen.MAX_BYTES) throw invalido("La imagen no debe superar 5 MB");
        boolean jpg = datos.length >= 3 && (datos[0] & 255) == 255 && (datos[1] & 255) == 216 && (datos[2] & 255) == 255;
        boolean png = datos.length >= 8 && Arrays.equals(Arrays.copyOf(datos, 8), new byte[]{(byte) 137, 80, 78, 71, 13, 10, 26, 10});
        boolean webp = datos.length >= 12 && datos[0] == 'R' && datos[1] == 'I' && datos[2] == 'F' && datos[3] == 'F'
                && datos[8] == 'W' && datos[9] == 'E' && datos[10] == 'B' && datos[11] == 'P';
        if (!(jpg && "image/jpeg".equals(imagen.tipoContenido()) || png && "image/png".equals(imagen.tipoContenido())
                || webp && "image/webp".equals(imagen.tipoContenido())))
            throw invalido("El archivo debe ser una imagen JPG, PNG o WEBP válida");
    }

    /** Sube la imagen. Si la transacción en curso se revierte, la retira de Storage. @return URL pública. */
    public String subir(ArchivoImagen imagen) {
        validar(imagen);
        ImagenAlmacenada subida = almacenImagenes.subir(imagen);
        if (enTransaccion()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCompletion(int estado) {
                    if (estado == STATUS_ROLLED_BACK) retirarRuta(subida.ruta());
                }
            });
        }
        return subida.url();
    }

    /** Borra de Storage la imagen que ya no se usa, cuando la transacción se confirma (solo si la subió el backend). */
    public void retirarAlConfirmar(String url) {
        var ruta = almacenImagenes.rutaDe(url);
        if (ruta.isEmpty()) return;
        if (!enTransaccion()) {
            retirarRuta(ruta.get());
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { retirarRuta(ruta.get()); }
        });
    }

    private void retirarRuta(String ruta) {
        try {
            almacenImagenes.eliminar(ruta);
        } catch (RuntimeException e) {
            logger.error("No se pudo retirar la imagen {} de Storage; requiere limpieza", ruta);
        }
    }

    private static boolean enTransaccion() {
        return TransactionSynchronizationManager.isSynchronizationActive()
                && TransactionSynchronizationManager.isActualTransactionActive();
    }

    private static NegocioException invalido(String mensaje) {
        return new NegocioException(TipoError.DATOS_INVALIDOS, mensaje);
    }
}
