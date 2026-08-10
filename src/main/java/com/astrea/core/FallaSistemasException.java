package com.astrea.core;

/**
 * Se lanza cuando ocurre un error probabilístico durante la activación del
 * motor de hiperviaje FTL (por ejemplo, un salto en warp extremo que falla
 * el núcleo de salto).
 */
public class FallaSistemasException extends AstreaException {

    public FallaSistemasException(String message) {
        super(message);
    }
}
