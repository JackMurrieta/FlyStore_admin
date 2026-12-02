package com.flystore.contratos.autenticacion;

/**
 * Regla única de contraseñas nuevas (registro, cambiar, restablecer e invitación), igual a la que
 * exige Supabase Auth: mínimo 8 caracteres con minúscula, mayúscula, número y símbolo. El máximo de
 * 72 es el límite de bcrypt. El frontend aplica la misma regla en compartido/reglas/contrasena.ts.
 */
public final class ReglasContrasena {

    public static final int MINIMO = 8;
    public static final int MAXIMO = 72;

    /** Al menos una minúscula, una mayúscula, un número y uno de los símbolos que acepta Supabase. */
    public static final String CARACTERES =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};'\\\\:\"|<>?,./`~]).*$";

    public static final String MENSAJE_LARGO = "La contraseña debe tener entre 8 y 72 caracteres";
    public static final String MENSAJE_CARACTERES =
            "La contraseña debe incluir una minúscula, una mayúscula, un número y un símbolo";

    private ReglasContrasena() {}
}
