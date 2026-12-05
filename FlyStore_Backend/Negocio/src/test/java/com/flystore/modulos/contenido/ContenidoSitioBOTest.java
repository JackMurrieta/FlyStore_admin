package com.flystore.modulos.contenido;

import com.flystore.contratos.contenido.TextosSitioDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.contenido.aplicacion.ContenidoSitioBO;
import com.flystore.persistencia.dao.interfaces.IContenidoSitioDAO;
import com.flystore.persistencia.entidades.ContenidoSitio;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static com.flystore.soporte.Dobles.puerto;
import static org.junit.jupiter.api.Assertions.*;

/** Contenido del sitio · Textos por clave del inicio y del pie de página. */
class ContenidoSitioBOTest {

    private final Map<String, ContenidoSitio> guardados = new LinkedHashMap<>();
    private int escrituras;

    private ContenidoSitioBO bo() {
        return new ContenidoSitioBO(puerto(IContenidoSitioDAO.class, (m, a) -> switch (m) {
            case "obtenerTodos" -> List.copyOf(guardados.values());
            case "obtenerPorClave" -> Optional.ofNullable(guardados.get((String) a[0]));
            case "guardar" -> { escrituras++; var c = (ContenidoSitio) a[0]; guardados.put(c.getClave(), c); yield c; }
            default -> throw new AssertionError(m);
        }), Clock.fixed(Instant.parse("2026-12-01T00:00:00Z"), ZoneOffset.UTC));
    }

    private void guardado(String clave, String valor) {
        var contenido = new ContenidoSitio();
        contenido.setClave(clave);
        contenido.setValor(valor);
        guardados.put(clave, contenido);
    }

    @Test void devuelveTodasLasClavesConocidasEnOrdenYVacioSiFaltan() {
        guardado("contacto.correo", "hola@flystore.mx");
        guardado("clave.vieja", "no se expone");
        var textos = bo().obtenerTextos().textos();
        assertEquals(List.of("inicio.lineas.titulo", "inicio.lineas.subtitulo", "tienda.descripcion",
                "contacto.correo", "contacto.whatsapp", "contacto.ciudad"), List.copyOf(textos.keySet()));
        assertEquals("hola@flystore.mx", textos.get("contacto.correo"));
        assertEquals("", textos.get("contacto.whatsapp"));
    }

    @Test void guardaSoloLoQueCambiaYLimpiaElWhatsApp() {
        guardado("contacto.ciudad", "Ciudad Obregón, Sonora");
        var textos = bo().guardarTextos(new TextosSitioDTO(Map.of(
                "contacto.whatsapp", "+52 (644) 123-4567",
                "contacto.ciudad", "  Ciudad Obregón, Sonora  ",
                "contacto.correo", " Ventas@FlyStore.MX "))).textos();
        assertEquals("526441234567", textos.get("contacto.whatsapp"));
        assertEquals("ventas@flystore.mx", textos.get("contacto.correo"));
        assertEquals(2, escrituras, "la ciudad no cambió");
    }

    @Test void unaClaveDesconocidaOUnValorInvalidoNoGuardaNada() {
        var bo = bo();
        for (var textos : List.of(
                Map.of("inicio.lineas.titulo", "Nuevo", "pie.copyright", "x"),
                Map.of("inicio.lineas.titulo", "Nuevo", "contacto.correo", "sin-arroba"),
                Map.of("contacto.whatsapp", "644 123"),
                Map.of("tienda.descripcion", "x".repeat(201)))) {
            var error = assertThrows(NegocioException.class, () -> bo.guardarTextos(new TextosSitioDTO(textos)));
            assertEquals(TipoError.DATOS_INVALIDOS, error.getTipoError());
        }
        assertEquals(0, escrituras);
    }

    @Test void vaciarUnTextoLoOcultaEnLaTienda() {
        guardado("contacto.whatsapp", "526441234567");
        var mapa = new LinkedHashMap<String, String>();
        mapa.put("contacto.whatsapp", null);
        assertEquals("", bo().guardarTextos(new TextosSitioDTO(mapa)).textos().get("contacto.whatsapp"));
    }

    @Test void losValoresPorPrefijoNoSeMezclanConLosTextosDelSitio() {
        guardado("linea.caps.titulo", "Gorras");
        guardado("contacto.correo", "hola@flystore.mx");
        var bo = bo();
        assertEquals(Map.of("linea.caps.titulo", "Gorras"), bo.obtenerValores("linea."));
        bo.guardarValor("linea.caps.imagen_movil", "https://x/y.png");
        assertEquals("https://x/y.png", guardados.get("linea.caps.imagen_movil").getValor());
        assertFalse(bo.obtenerTextos().textos().containsKey("linea.caps.titulo"));
        int antes = escrituras;
        bo.guardarValor("linea.caps.titulo", "Gorras");
        assertEquals(antes, escrituras, "sin cambios no se escribe");
    }
}
