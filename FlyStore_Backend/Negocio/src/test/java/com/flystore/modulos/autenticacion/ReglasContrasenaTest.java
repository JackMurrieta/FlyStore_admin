package com.flystore.modulos.autenticacion;

import com.flystore.contratos.autenticacion.ReglasContrasena;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** La regla de caracteres de las contraseñas nuevas es la misma que exige Supabase Auth. */
class ReglasContrasenaTest {

    private static final Pattern REGLA = Pattern.compile(ReglasContrasena.CARACTERES);

    @Test void exigeMinusculaMayusculaNumeroYSimbolo() {
        for (var buena : List.of("Fly2026!", "aA1-xxxx", "Abc123\\x", "Ñandú9#oK", "P4ss\"word", "aB3`~~~~"))
            assertTrue(REGLA.matcher(buena).matches(), buena);
        for (var mala : List.of("Ñandú9#ok", "flystore2026!", "FLYSTORE2026!", "FlyStore!!", "FlyStore2026", "Ñandú9ok "))
            assertFalse(REGLA.matcher(mala).matches(), mala);
    }
}
