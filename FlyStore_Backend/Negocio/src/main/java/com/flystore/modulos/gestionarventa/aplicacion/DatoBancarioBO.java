package com.flystore.modulos.gestionarventa.aplicacion;

import com.flystore.contratos.configuracion.CuentaBancariaAdminDTO;
import com.flystore.contratos.configuracion.GuardarCuentaBancariaPeticionDTO;
import com.flystore.contratos.gestionarventa.DatosBancariosDTO;
import com.flystore.dominio.excepcion.NegocioException;
import com.flystore.dominio.excepcion.TipoError;
import com.flystore.modulos.gestionarventa.aplicacion.mappers.PedidoVentaMapper;
import com.flystore.persistencia.dao.interfaces.IAdminDAO;
import com.flystore.persistencia.dao.interfaces.IDatoBancarioDAO;
import com.flystore.persistencia.entidades.DatoBancario;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cuentas bancarias de la tienda. Solo una está activa: la que ve el cliente al pagar por transferencia. */
@Service
@Transactional(readOnly = true)
public class DatoBancarioBO implements IDatoBancarioBO {

    static final int MAX_BANCO = 60;
    static final int MAX_TITULAR = 120;

    private final IDatoBancarioDAO datoBancarioDAO;
    private final IAdminDAO adminDAO;
    private final PedidoVentaMapper mapper;

    public DatoBancarioBO(IDatoBancarioDAO datoBancarioDAO, IAdminDAO adminDAO, PedidoVentaMapper mapper) {
        this.datoBancarioDAO = datoBancarioDAO;
        this.adminDAO = adminDAO;
        this.mapper = mapper;
    }

    @Override
    public DatosBancariosDTO obtenerDatosBancarios() {
        return datoBancarioDAO.obtenerDatoBancarioActivo()
                .map(mapper::aDatosBancariosDTO)
                .orElseThrow(() -> new NegocioException(TipoError.SERVICIO_NO_DISPONIBLE,
                        "La tienda todavía no tiene una cuenta para transferencias. Elige pago en efectivo o intenta más tarde."));
    }

    @Override
    public List<CuentaBancariaAdminDTO> listarCuentas() {
        return datoBancarioDAO.obtenerTodos().stream()
                .sorted(Comparator.comparing((DatoBancario d) -> !Boolean.TRUE.equals(d.getActivo())).thenComparing(DatoBancario::getId))
                .map(DatoBancarioBO::aDTO).toList();
    }

    @Override
    @Transactional
    public CuentaBancariaAdminDTO crearCuenta(UUID authIdAdmin, GuardarCuentaBancariaPeticionDTO peticion) {
        var admin = adminDAO.findByAuthId(authIdAdmin)
                .orElseThrow(() -> new NegocioException(TipoError.ACCESO_DENEGADO, "Solo un administrador puede registrar cuentas"));
        var cuenta = new DatoBancario();
        cuenta.setAdmin(admin);
        aplicar(cuenta, peticion, null);
        var activa = peticion.activa() != null ? peticion.activa() : datoBancarioDAO.obtenerDatoBancarioActivo().isEmpty();
        cuenta.setActivo(activa);
        return guardar(cuenta);
    }

    @Override
    @Transactional
    public CuentaBancariaAdminDTO editarCuenta(Long idCuenta, GuardarCuentaBancariaPeticionDTO peticion) {
        var cuenta = cuenta(idCuenta);
        aplicar(cuenta, peticion, idCuenta);
        if (peticion.activa() != null) cuenta.setActivo(peticion.activa());
        return guardar(cuenta);
    }

    @Override
    @Transactional
    public void eliminarCuenta(Long idCuenta) {
        datoBancarioDAO.eliminar(cuenta(idCuenta));
    }

    private CuentaBancariaAdminDTO guardar(DatoBancario cuenta) {
        var guardada = datoBancarioDAO.guardar(cuenta);
        if (Boolean.TRUE.equals(guardada.getActivo())) datoBancarioDAO.desactivarOtras(guardada.getId());
        return aDTO(guardada);
    }

    private DatoBancario cuenta(Long id) {
        if (id == null) throw new NegocioException(TipoError.DATOS_INVALIDOS, "Cuenta inválida");
        return datoBancarioDAO.obtenerPorId(id)
                .orElseThrow(() -> new NegocioException(TipoError.RECURSO_NO_ENCONTRADO, "La cuenta ya no existe"));
    }

    /** Valida y copia los datos; el banco vacío se toma de la CLABE. */
    private void aplicar(DatoBancario cuenta, GuardarCuentaBancariaPeticionDTO peticion, Long idCuenta) {
        if (peticion == null) throw new NegocioException(TipoError.DATOS_INVALIDOS, "Faltan los datos de la cuenta");
        var clabe = ReglasCuentaBancaria.digitos(peticion.clabe());
        if (!ReglasCuentaBancaria.clabeValida(clabe))
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "La CLABE debe tener 18 dígitos y ser válida; revisa que esté completa");
        if (datoBancarioDAO.existeOtraConClabe(clabe, idCuenta))
            throw new NegocioException(TipoError.RECURSO_YA_EXISTE, "Ya registraste una cuenta con esa CLABE");

        var banco = texto(peticion.banco());
        if (banco == null) banco = ReglasCuentaBancaria.bancoDeClabe(clabe).orElseThrow(
                () -> new NegocioException(TipoError.DATOS_INVALIDOS, "Escribe el nombre del banco"));
        if (banco.length() > MAX_BANCO)
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "El banco debe tener máximo " + MAX_BANCO + " caracteres");

        var titular = texto(peticion.titular());
        if (titular == null) throw new NegocioException(TipoError.DATOS_INVALIDOS, "Escribe el titular de la cuenta");
        if (titular.length() > MAX_TITULAR)
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "El titular debe tener máximo " + MAX_TITULAR + " caracteres");

        var numero = ReglasCuentaBancaria.digitos(peticion.numeroCuenta());
        if (!ReglasCuentaBancaria.numeroCuentaValido(numero))
            throw new NegocioException(TipoError.DATOS_INVALIDOS, "El número de cuenta debe tener 10 u 11 dígitos");

        cuenta.setNombreBanco(banco);
        cuenta.setTitular(titular);
        cuenta.setNumeroCuenta(numero);
        cuenta.setClabe(clabe);
    }

    private static String texto(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim().replaceAll("\\s+", " ");
    }

    private static CuentaBancariaAdminDTO aDTO(DatoBancario d) {
        return new CuentaBancariaAdminDTO(d.getId(), d.getNombreBanco(), d.getTitular(), d.getNumeroCuenta(), d.getClabe(),
                Boolean.TRUE.equals(d.getActivo()));
    }
}
