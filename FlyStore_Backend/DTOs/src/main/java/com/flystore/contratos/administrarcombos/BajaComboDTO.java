package com.flystore.contratos.administrarcombos;

/**
 * Administrar combos · Resultado de DELETE /api/admin/combos/{id}.
 *
 * @param eliminado true si se borró (ningún pedido registrado lo tenía); false si solo se desactivó.
 * @param combo     el combo desactivado; null si se borró.
 */
public record BajaComboDTO(boolean eliminado, String mensaje, ComboAdminDTO combo) {}
