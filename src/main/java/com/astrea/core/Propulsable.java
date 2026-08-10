package com.astrea.core;

/**
 * Contrato para las capacidades de velocidad de la luz (FTL) de una nave.
 * Solo las naves diseñadas para saltos hiperespaciales deben implementar
 * esta interfaz (acoplamiento débil: no todas las {@link NaveEspacial}
 * tienen por qué ser propulsables).
 */
public interface Propulsable {

    void activarHiperviaje(double factorWarp)
            throws FallaSistemasException, CombustibleInsuficienteException;
}
