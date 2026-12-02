package com.flystore.modulos.catalogo;

import com.flystore.contratos.administrarmarcas.GuardarMarcaPeticionDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.catalogo.aplicacion.ImagenesPublicas;
import com.flystore.modulos.catalogo.aplicacion.MarcaBO;
import com.flystore.modulos.catalogo.aplicacion.modelo.ArchivoImagen;
import com.flystore.modulos.catalogo.aplicacion.modelo.ImagenAlmacenada;
import com.flystore.modulos.catalogo.aplicacion.puertos.IAlmacenImagenes;
import com.flystore.persistencia.dao.interfaces.IMarcaDAO;
import com.flystore.persistencia.entidades.Marca;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static com.flystore.soporte.Dobles.puerto;
import static org.junit.jupiter.api.Assertions.*;

/** Administrar marcas: nombre único, logo en Storage y baja solo sin productos. */
class MarcaBOTest {

    private static final String LOGO_SUBIDO = "https://proyecto.supabase.co/storage/v1/object/public/productos/catalogo/logo.png";
    private final List<Marca> marcas = new ArrayList<>();
    private final List<String> acciones = new ArrayList<>();

    private MarcaBO bo(Map<Long, Long> productosPorMarca) {
        var dao = puerto(IMarcaDAO.class, (m, a) -> switch (m) {
            case "obtenerTodas" -> List.copyOf(marcas);
            case "obtenerPorId" -> marcas.stream().filter(x -> x.getId().equals(a[0])).findFirst();
            case "existeOtraConNombre" -> marcas.stream().anyMatch(x -> x.getNombre().equalsIgnoreCase((String) a[0]) && !x.getId().equals(a[1]));
            case "guardar" -> { var marca = (Marca) a[0]; if (marca.getId() == null) { marca.setId(70L); marcas.add(marca); } yield marca; }
            case "contarProductosPorMarca" -> productosPorMarca;
            case "eliminar" -> { acciones.add("eliminar marca"); marcas.remove(a[0]); yield null; }
            default -> throw new AssertionError(m);
        });
        var storage = puerto(IAlmacenImagenes.class, (m, a) -> switch (m) {
            case "subir" -> { acciones.add("subir"); yield new ImagenAlmacenada("catalogo/nuevo.png", LOGO_SUBIDO.replace("logo", "nuevo")); }
            case "rutaDe" -> ((String) a[0]).contains("/catalogo/") ? Optional.of("catalogo/logo.png") : Optional.empty();
            case "eliminar" -> { acciones.add("eliminar " + a[0]); yield null; }
            default -> throw new AssertionError(m);
        });
        return new MarcaBO(dao, new ImagenesPublicas(storage));
    }

    private Marca marca(long id, String nombre, String logo) {
        var marca = new Marca();
        marca.setId(id);
        marca.setNombre(nombre);
        marca.setLogoUrl(logo);
        marca.setActivo(true);
        marcas.add(marca);
        return marca;
    }

    @Test void elNombreEsObligatorioYUnico() {
        marca(1, "New Era", null);
        var bo = bo(Map.of());
        assertEquals(TipoError.DATOS_INVALIDOS, assertThrows(NegocioException.class,
                () -> bo.crearMarca(new GuardarMarcaPeticionDTO("  ", null, null), null)).getTipoError());
        assertEquals(TipoError.RECURSO_YA_EXISTE, assertThrows(NegocioException.class,
                () -> bo.crearMarca(new GuardarMarcaPeticionDTO("new era", null, null), null)).getTipoError());
        var creada = bo.crearMarca(new GuardarMarcaPeticionDTO("  Mitchell   & Ness ", null, null),
                new ArchivoImagen(new byte[]{(byte) 137, 80, 78, 71, 13, 10, 26, 10}, "image/png"));
        assertEquals("Mitchell & Ness", creada.nombre());
        assertTrue(creada.activo());
        assertNotNull(creada.logoUrl());
        assertEquals(List.of("subir"), acciones);
    }

    @Test void desactivarYQuitarElLogoRetiraElArchivoSubido() {
        marca(1, "Fly", LOGO_SUBIDO);
        var editada = bo(Map.of(1L, 3L)).editarMarca(1L, new GuardarMarcaPeticionDTO("Fly", false, true), null);
        assertFalse(editada.activo());
        assertNull(editada.logoUrl());
        assertEquals(3, editada.productos());
        assertEquals(List.of("eliminar catalogo/logo.png"), acciones);
    }

    @Test void soloSeBorraUnaMarcaSinProductos() {
        marca(1, "Fly", null);
        marca(2, "Vacía", null);
        var bo = bo(Map.of(1L, 2L));
        assertEquals(TipoError.CONFLICTO_DE_DATOS, assertThrows(NegocioException.class, () -> bo.eliminarMarca(1L)).getTipoError());
        bo.eliminarMarca(2L);
        assertEquals(List.of("eliminar marca"), acciones);
        assertEquals(TipoError.RECURSO_NO_ENCONTRADO, assertThrows(NegocioException.class, () -> bo.eliminarMarca(2L)).getTipoError());
    }
}
