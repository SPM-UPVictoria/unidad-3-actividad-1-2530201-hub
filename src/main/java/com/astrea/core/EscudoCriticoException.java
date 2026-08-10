package com.astrea.core;

/**
 * Se lanza si un impacto defensivo reduce la integridad del escudo a un
 * nivel destructivo (menor o igual a 0.0), o si se intenta operar con los
 * escudos ya inhabilitados.
 */
public class EscudoCriticoException extends AstreaException {

    public EscudoCriticoException(String message) {
        super(message);
    }
}
