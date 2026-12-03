package com.ecommercepro.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para actualizar las preferencias del cliente (CUS-03 / RF-04).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreferenciasDTO {

    private String idioma;
    private String metodoPago;
    private boolean notifEmail;
    private boolean notifSms;
    private boolean notifPromociones;
}
