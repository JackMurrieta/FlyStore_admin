package com.flystore.compartido.presentacion;

import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.catalogo.aplicacion.modelo.ArchivoImagen;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;

/**
 * Convierte la foto que llega en una parte multipart (logo de marca, foto de un slide) en ArchivoImagen.
 * Negocio revisa después que de verdad sea JPG, PNG o WEBP.
 */
public final class ArchivosSubidos {

    private ArchivosSubidos() {}

    /** @return null si no se envió archivo. */
    public static ArchivoImagen imagen(MultipartFile archivo) throws IOException {
        if (archivo == null || archivo.isEmpty()) return null;
        if (archivo.getSize() > ArchivoImagen.MAX_BYTES)
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "La imagen debe ser JPG, PNG o WEBP de hasta 5 MB");
        return new ArchivoImagen(archivo.getBytes(), archivo.getContentType());
    }
}
