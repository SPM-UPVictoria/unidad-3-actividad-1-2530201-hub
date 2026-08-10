package com.astrea.core;

/**
 * Se lanza cuando una nave intenta ejecutar una operación (viaje físico o
 * activación de hiperviaje) que excede la autonomía permitida por su
 * combustible actual. El estado de la nave debe permanecer intacto
 * (atomicidad) cuando esta excepción es lanzada.
 */
public class CombustibleInsuficienteException extends AstreaException {

    public CombustibleInsuficienteException(String message) {
        super(message);
    }
}
