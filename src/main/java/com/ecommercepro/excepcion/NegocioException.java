package com.ecommercepro.excepcion;

/**
 * Excepción de dominio para reglas de negocio (stock insuficiente, duplicados, validaciones).
 */
public class NegocioException extends RuntimeException {

    public NegocioException(String message) {
        super(message);
    }
}
