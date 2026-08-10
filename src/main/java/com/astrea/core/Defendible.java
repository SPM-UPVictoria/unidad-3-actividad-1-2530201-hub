package com.astrea.core;

/**
 * Contrato para los sistemas de protección (escudos) de una nave.
 */
public interface Defendible {

    void recibirImpacto(double potenciaDano) throws EscudoCriticoException;
}
