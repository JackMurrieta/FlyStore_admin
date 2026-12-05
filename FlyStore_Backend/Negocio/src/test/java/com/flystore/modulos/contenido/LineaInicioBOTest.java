package com.flystore.modulos.contenido;

import com.flystore.contratos.contenido.GuardarLineaPeticionDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.catalogo.aplicacion.ImagenesPublicas;
import com.flystore.modulos.catalogo.aplicacion.modelo.ArchivoImagen;
import com.flystore.modulos.catalogo.aplicacion.modelo.ImagenAlmacenada;
import com.flystore.modulos.catalogo.aplicacion.puertos.IAlmacenImagenes;
import com.flystore.modulos.contenido.aplicacion.IContenidoSitioBO;
import com.flystore.modulos.contenido.aplicacion.LineaInicioBO;
import com.flystore.persistencia.dao.interfaces.ICategoriaDAO;
import com.flystore.persistencia.entidades.Categoria;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static com.flystore.soporte.Dobles.puerto;
import static org.junit.jupiter.api.Assertions.*;

/** Contenido del sitio · Tarjetas de las líneas del inicio (imagen, foto de celular, título y descripción). */
class LineaInicioBOTest {

    private static final ArchivoImagen PNG = new ArchivoImagen(new byte[]{(byte) 137, 80, 78, 71, 13, 10, 26, 10}, "image/png");
    private static final String SUBIDA = "https://proyecto.supabase.co/storage/v1/object/public/productos/catalogo/";

    private final List<Categoria> categorias = new ArrayList<>();
    private final Map<String, String> valores = new LinkedHashMap<>();
    private final List<String> almacen = new ArrayList<>();
    private int subidas;

    private LineaInicioBO bo() {
        var dao = puerto(ICategoriaDAO.class, (m, a) -> switch (m) {
            case "obtenerTodas" -> List.copyOf(categorias);
            case "obtenerPorId" -> categorias.stream().filter(c -> c.getId().equals(a[0])).findFirst();
            case "guardar" -> a[0];
            default -> throw new AssertionError(m);
        });
        var contenido = puerto(IContenidoSitioBO.class, (m, a) -> switch (m) {
            case "obtenerValores" -> new LinkedHashMap<>(valores);
            case "guardarValor" -> { valores.put((String) a[0], (String) a[1]); yield null; }
            default -> throw new AssertionError(m);
        });
        var storage = puerto(IAlmacenImagenes.class, (m, a) -> switch (m) {
            case "subir" -> { subidas++; almacen.add("subir"); yield new ImagenAlmacenada("catalogo/n" + subidas + ".png", SUBIDA + "n" + subidas + ".png"); }
            case "rutaDe" -> ((String) a[0]).startsWith(SUBIDA) ? Optional.of(((String) a[0]).substring(SUBIDA.length() - 9)) : Optional.empty();
            case "eliminar" -> { almacen.add("eliminar " + a[0]); yield null; }
            default -> throw new AssertionError(m);
        });
        return new LineaInicioBO(dao, contenido, new ImagenesPublicas(storage));
    }

    private Categoria categoria(long id, String nombre, String imagen) {
        var c = new Categoria();
        c.setId(id);
        c.setNombre(nombre);
        c.setLogoUrl(imagen);
        categorias.add(c);
        return c;
    }

    private static TipoError error(Runnable accion) {
        return assertThrows(NegocioException.class, accion::run).getTipoError();
    }

    @Test void listaCadaCategoriaConSuClaveYLoQueConfiguroElPersonal() {
        categoria(4, "ESSENCE ", null);
        categoria(2, "CAPS", SUBIDA + "caps.png");
        valores.put("linea.caps.titulo", "Gorras");
        valores.put("linea.caps.imagen_movil", "");
        var lineas = bo().listarLineas();
        assertEquals(List.of("essence", "caps"), lineas.stream().map(l -> l.clave()).toList());
        var essence = lineas.get(0);
        assertEquals("ESSENCE", essence.nombre());
        assertEquals("", essence.titulo());
        assertNull(essence.imagenUrl(), "sin imagen la tienda usa la suya");
        var caps = lineas.get(1);
        assertEquals("Gorras", caps.titulo());
        assertEquals(SUBIDA + "caps.png", caps.imagenUrl());
        assertNull(caps.imagenMovilUrl(), "un valor vacío cuenta como sin foto de celular");
    }

    @Test void guardaTextosLimpiosYValidaSuLargo() {
        categoria(2, "CAPS", null);
        var bo = bo();
        var linea = bo.editarLinea(2L, new GuardarLineaPeticionDTO("  Gorras   y  más ", " Snapback, fitted ", null, null), null, null);
        assertEquals("Gorras y más", linea.titulo());
        assertEquals("Snapback, fitted", linea.descripcion());
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.editarLinea(2L, new GuardarLineaPeticionDTO("x".repeat(41), null, null, null), null, null)));
        assertEquals(TipoError.DATOS_INVALIDOS, error(() -> bo.editarLinea(2L, new GuardarLineaPeticionDTO(null, "x".repeat(101), null, null), null, null)));
        assertEquals(TipoError.RECURSO_NO_ENCONTRADO, error(() -> bo.editarLinea(99L, new GuardarLineaPeticionDTO(null, null, null, null), null, null)));
        assertTrue(almacen.isEmpty());
    }

    @Test void cambiarOQuitarFotosRetiraLasAnterioresQueSubioElBackend() {
        var caps = categoria(2, "CAPS", SUBIDA + "vieja.png");
        valores.put("linea.caps.imagen_movil", SUBIDA + "movil.png");
        var bo = bo();
        var linea = bo.editarLinea(2L, new GuardarLineaPeticionDTO("Gorras", null, null, null), PNG, PNG);
        assertEquals(SUBIDA + "n1.png", caps.getLogoUrl());
        assertEquals(SUBIDA + "n2.png", linea.imagenMovilUrl());
        assertEquals(List.of("subir", "eliminar catalogo/vieja.png", "subir", "eliminar catalogo/movil.png"), almacen);

        almacen.clear();
        var quitada = bo.editarLinea(2L, new GuardarLineaPeticionDTO("Gorras", null, true, true), null, null);
        assertNull(quitada.imagenUrl());
        assertNull(quitada.imagenMovilUrl());
        assertEquals(List.of("eliminar catalogo/n1.png", "eliminar catalogo/n2.png"), almacen);

        assertEquals(TipoError.DATOS_INVALIDOS,
                error(() -> bo.editarLinea(2L, new GuardarLineaPeticionDTO(null, null, true, null), PNG, null)), "subir y quitar a la vez");
    }
}
