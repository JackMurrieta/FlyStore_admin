package com.flystore.modulos.autenticacion.infraestructura.supabase.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Cuenta tal como la devuelve la API de administración de Supabase Auth (invitar, consultar). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SupabaseUsuarioAdmin(
        @JsonProperty("id") String id,
        @JsonProperty("email") String email,
        @JsonProperty("last_sign_in_at") String ultimoAcceso,
        @JsonProperty("email_confirmed_at") String correoConfirmado,
        @JsonProperty("confirmed_at") String confirmado) {}
