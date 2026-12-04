package com.flystore.modulos.catalogo;

import com.flystore.contratos.administrarsubcategorias.GuardarSubcategoriaPeticionDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.catalogo.aplicacion.SubcategoriaBO;
import com.flystore.persistencia.dao.interfaces.ICategoriaDAO;
import com.flystore.persistencia.dao.interfaces.ISubcategoriaDAO;
import com.flystore.persistencia.entidades.Categoria;
import com.flystore.persistencia.entidades.Subcategoria;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static com.flystore.soporte.Dobles.puerto;
import static org.junit.jupiter.api.Assertions.*;

/** Administrar subcategorías: nombre único por línea y protección cuando tiene productos. */
class SubcategoriaBOTest {

    private final Categoria caps = categoria(1, "Caps");
    private final Categoria essence = categoria(2, "Essence");
    private final List<Subcategoria> subcategorias = new ArrayList<>();
    private final List<String> acciones = new ArrayList<>();

    private SubcategoriaBO bo(Map<Long, Long> productos) {
        var dao = puerto(ISubcategoriaDAO.class, (m, a) -> switch (m) {
            case "obtenerTodas" -> List.copyOf(subcategorias);
            case "obtenerPorId" -> subcategorias.stream().filter(s -> s.getId().equals(a[0])).findFirst();
            case "existeOtraConNombre" -> subcategorias.stream().anyMatch(s -> s.getNombre().equalsIgnoreCase((String) a[0])
                    && s.getCategoria().getId().equals(a[1]) && !s.getId().equals(a[2]));
            case "guardar" -> { var s = (Subcategoria) a[0]; if (s.getId() == null) { s.setId(90L); subcategorias.add(s); } yield s; }
            case "contarProductosPorSubcategoria" -> productos;
            case "eliminar" -> { acciones.add("eliminar"); subcategorias.remove(a[0]); yield null; }
            default -> throw new AssertionError(m);
        });
        var categorias = puerto(ICategoriaDAO.class, (m, a) -> switch (m) {
            case "obtenerTodas" -> List.of(caps, essence);
            case "obtenerPorId" -> List.of(caps, essence).stream().filter(c -> c.getId().equals(a[0])).findFirst();
            default -> throw new AssertionError(m);
        });
        return new SubcategoriaBO(dao, categorias);
    }

    private static Categoria categoria(long id, String nombre) {
        var c = new Categoria();
        c.setId(id);
        c.setNombre(nombre);
        return c;
    }

    private Subcategoria subcategoria(long id, String nombre, Categoria categoria) {
        var s = new Subcategoria();
        s.setId(id);
        s.setNombre(nombre);
        s.setCategoria(categoria);
        subcategorias.add(s);
        return s;
    }

    @Test void listaCadaLineaConSusSubcategoriasAunqueNoTenga() {
        subcategoria(5, "Snapback", caps);
        subcategoria(6, "Dad hat", caps);
        var lista = bo(Map.of(5L, 3L)).listarSubcategorias();
        assertEquals(List.of("Caps", "Essence"), lista.stream().map(c -> c.nombre()).toList());
        assertEquals(List.of("Dad hat", "Snapback"), lista.get(0).subcategorias().stream().map(s -> s.nombre()).toList());
        assertEquals(3, lista.get(0).subcategorias().get(1).productos());
        assertTrue(lista.get(1).subcategorias().isEmpty());
    }

    @Test void elNombreEsObligatorioYUnicoEnSuLinea() {
        subcategoria(5, "Snapback", caps);
        var bo = bo(Map.of());
        assertEquals(TipoError.DATOS_INVALIDOS, assertThrows(NegocioException.class,
                () -> bo.crearSubcategoria(new GuardarSubcategoriaPeticionDTO("  ", null, 1L))).getTipoError());
        assertEquals(TipoError.DATOS_INVALIDOS, assertThrows(NegocioException.class,
                () -> bo.crearSubcategoria(new GuardarSubcategoriaPeticionDTO("Trucker", null, null))).getTipoError());
        assertEquals(TipoError.RECURSO_YA_EXISTE, assertThrows(NegocioException.class,
                () -> bo.crearSubcategoria(new GuardarSubcategoriaPeticionDTO(" snapback ", null, 1L))).getTipoError());
        var otraLinea = bo.crearSubcategoria(new GuardarSubcategoriaPeticionDTO("Snapback", "  ", 2L));
        assertEquals("Essence", otraLinea.categoria());
        assertNull(otraLinea.descripcion());
    }

    @Test void conProductosNoCambiaDeLineaPeroSiDeNombre() {
        subcategoria(5, "Snapback", caps);
        var bo = bo(Map.of(5L, 2L));
        assertEquals(TipoError.CONFLICTO_DE_DATOS, assertThrows(NegocioException.class,
                () -> bo.editarSubcategoria(5L, new GuardarSubcategoriaPeticionDTO("Snapback", null, 2L))).getTipoError());
        var editada = bo.editarSubcategoria(5L, new GuardarSubcategoriaPeticionDTO("Snap  back", "Visera plana", 1L));
        assertEquals("Snap back", editada.nombre());
        assertEquals(2, editada.productos());
    }

    @Test void sinProductosSePuedeMoverYBorrar() {
        subcategoria(5, "Snapback", caps);
        var bo = bo(Map.of());
        assertEquals(2L, bo.editarSubcategoria(5L, new GuardarSubcategoriaPeticionDTO("Snapback", null, 2L)).idCategoria());
        bo.eliminarSubcategoria(5L);
        assertEquals(List.of("eliminar"), acciones);
    }

    @Test void conProductosNoSeBorra() {
        subcategoria(5, "Snapback", caps);
        assertEquals(TipoError.CONFLICTO_DE_DATOS, assertThrows(NegocioException.class,
                () -> bo(Map.of(5L, 1L)).eliminarSubcategoria(5L)).getTipoError());
        assertTrue(acciones.isEmpty());
        assertEquals(TipoError.RECURSO_NO_ENCONTRADO, assertThrows(NegocioException.class,
                () -> bo(Map.of()).eliminarSubcategoria(99L)).getTipoError());
    }
}
