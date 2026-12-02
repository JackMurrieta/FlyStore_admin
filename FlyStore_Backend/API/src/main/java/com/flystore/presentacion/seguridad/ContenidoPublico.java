package com.flystore.presentacion.seguridad;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Rutas del contenido del sitio que ve la tienda sin sesión (GET /api/contenido/inicio y /sitio).
 * Como en el catálogo, un access token vencido no debe responder 401: la sesión es opcional.
 * La edición vive en /api/admin/contenido y exige ADMIN o EMPLEADO.
 */
public final class ContenidoPublico {

    /** Patrones para Spring Security (solo GET). */
    public static final String[] RUTAS = {"/api/contenido/**"};

    private ContenidoPublico() {}

    /** ¿La petición es una consulta pública del contenido del sitio? */
    public static boolean esPublica(HttpServletRequest request) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) return false;
        var ruta = request.getRequestURI().substring(request.getContextPath().length());
        return ruta.startsWith("/api/contenido/");
    }
}
