package com.flystore.modulos.gestionarventa.aplicacion;

import com.flystore.contratos.configuracion.CuentaBancariaAdminDTO;
import com.flystore.contratos.configuracion.GuardarCuentaBancariaPeticionDTO;
import com.flystore.contratos.gestionarventa.DatosBancariosDTO;
import java.util.List;
import java.util.UUID;

/** Cuentas bancarias de la tienda: la activa para el checkout y su administración en Configuración (solo ADMIN). */
public interface IDatoBancarioBO {

    /** Cuenta activa que el cliente ve al pagar por transferencia. */
    DatosBancariosDTO obtenerDatosBancarios();

    // ===== Configuración (ADMIN) =====

    /** Todas las cuentas, la activa primero. */
    List<CuentaBancariaAdminDTO> listarCuentas();

    /** @param authIdAdmin administrador que la registra (dueño de la cuenta en la base). */
    CuentaBancariaAdminDTO crearCuenta(UUID authIdAdmin, GuardarCuentaBancariaPeticionDTO peticion);

    /** Activar una cuenta desactiva las demás. */
    CuentaBancariaAdminDTO editarCuenta(Long idCuenta, GuardarCuentaBancariaPeticionDTO peticion);

    /** Si era la activa, el checkout deja de ofrecer transferencia hasta activar otra. */
    void eliminarCuenta(Long idCuenta);
}
