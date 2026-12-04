package com.flystore.modulos.gestionarventa.aplicacion;

import java.util.Map;
import java.util.Optional;

/**
 * Reglas de una cuenta bancaria mexicana: CLABE de 18 dígitos (banco, plaza, cuenta y dígito verificador)
 * y número de cuenta de 10 u 11 dígitos. El front usa las mismas reglas.
 */
public final class ReglasCuentaBancaria {

    private static final int[] PESOS = {3, 7, 1};

    /** Bancos por los 3 primeros dígitos de la CLABE (claves de Banxico más comunes). */
    static final Map<String, String> BANCOS = Map.ofEntries(
            Map.entry("002", "Banamex"), Map.entry("012", "BBVA"), Map.entry("014", "Santander"),
            Map.entry("021", "HSBC"), Map.entry("030", "BanBajío"), Map.entry("036", "Inbursa"),
            Map.entry("042", "Mifel"), Map.entry("044", "Scotiabank"), Map.entry("058", "Banregio"),
            Map.entry("059", "Invex"), Map.entry("062", "Afirme"), Map.entry("072", "Banorte"),
            Map.entry("127", "Banco Azteca"), Map.entry("130", "Compartamos"), Map.entry("132", "Multiva"),
            Map.entry("136", "Intercam"), Map.entry("137", "BanCoppel"), Map.entry("138", "ABC Capital"),
            Map.entry("166", "Banco del Bienestar"), Map.entry("638", "Nu México"), Map.entry("646", "STP"),
            Map.entry("722", "Mercado Pago"), Map.entry("728", "Spin by OXXO"));

    private ReglasCuentaBancaria() {}

    /** Solo dígitos (quita espacios y guiones). */
    public static String digitos(String valor) {
        return valor == null ? "" : valor.replaceAll("[\\s-]", "");
    }

    /** 18 dígitos y el último coincide con el dígito verificador de los 17 anteriores. */
    public static boolean clabeValida(String clabe) {
        if (clabe == null || !clabe.matches("\\d{18}")) return false;
        int suma = 0;
        for (int i = 0; i < 17; i++) suma += (clabe.charAt(i) - '0') * PESOS[i % 3] % 10;
        return (10 - suma % 10) % 10 == clabe.charAt(17) - '0';
    }

    public static boolean numeroCuentaValido(String numero) {
        return numero != null && numero.matches("\\d{10,11}");
    }

    /** Banco de la CLABE, si su clave es conocida. */
    public static Optional<String> bancoDeClabe(String clabe) {
        return clabe == null || clabe.length() < 3 ? Optional.empty() : Optional.ofNullable(BANCOS.get(clabe.substring(0, 3)));
    }
}
