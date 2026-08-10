package com.astrea.core;

/**
 * Clase base (checked) de toda la jerarquía de excepciones técnicas del
 * sistema Astrea Fleet Management. Extiende de {@link java.lang.Exception}
 * porque las infracciones físicas, de seguridad o de recursos de una nave
 * son condiciones que el código cliente debe manejar de forma obligatoria
 * (no se permite falla silenciosa).
 */
public class AstreaException extends Exception {

    public AstreaException(String message) {
        super(message);
    }

    public AstreaException(String message, Throwable cause) {
        super(message, cause);
    }
}
