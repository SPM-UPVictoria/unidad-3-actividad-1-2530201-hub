package com.astrea.core;

import java.util.Random;

/**
 * Nave diseñada para expediciones de largo alcance. Es {@link Propulsable}
 * (posee capacitores de hiperviaje FTL) y {@link Defendible} (posee un
 * sistema de escudos independiente del combustible), ya que es la única
 * clase concreta del dominio que declara un atributo de integridad de
 * escudo.
 */
public class NaveExploracion extends NaveEspacial implements Propulsable, Defendible {

    private static final double CONSUMO_ESTANDAR = 0.8;
    private static final double COSTO_HIPERVIAJE = 50.0;
    private static final double WARP_EXTREMO = 9.0;
    private static final double PROBABILIDAD_FALLO_WARP_EXTREMO = 0.30;

    private double integridadEscudo;
    private boolean hiperviajeListo;

    // Fuente de aleatoriedad inyectable para permitir pruebas unitarias
    // deterministas del salto probabilístico en warp extremo.
    private final Random random;

    public NaveExploracion(String matricula, String modelo, double combustibleInicial,
                            double capacidadCombustible) throws AstreaException {
        this(matricula, modelo, combustibleInicial, capacidadCombustible, new Random());
    }

    public NaveExploracion(String matricula, String modelo, double combustibleInicial,
                            double capacidadCombustible, Random random) throws AstreaException {
        super(matricula, modelo, combustibleInicial, capacidadCombustible);
        this.integridadEscudo = 100.0;
        this.hiperviajeListo = true;
        this.random = random;
    }

    @Override
    public void viajar(double distanciaAniosLuz) throws CombustibleInsuficienteException, AstreaException {
        if (distanciaAniosLuz <= 0) {
            throw new AstreaException("La distancia a viajar debe ser estrictamente positiva.");
        }

        double consumoTotal = CONSUMO_ESTANDAR * distanciaAniosLuz;

        if (consumoTotal > this.combustible) {
            throw new CombustibleInsuficienteException(
                    "Combustible insuficiente para viajar " + distanciaAniosLuz
                            + " anios luz. Requerido: " + consumoTotal
                            + ", disponible: " + this.combustible);
        }

        this.combustible -= consumoTotal;
    }

    @Override
    public void activarHiperviaje(double factorWarp)
            throws FallaSistemasException, CombustibleInsuficienteException {
        if (this.combustible < COSTO_HIPERVIAJE) {
            // Atomicidad: no se altera el estado de la nave ante la falla.
            throw new CombustibleInsuficienteException(
                    "Combustible insuficiente para activar el hiperviaje. Requerido: "
                            + COSTO_HIPERVIAJE + ", disponible: " + this.combustible);
        }

        this.combustible -= COSTO_HIPERVIAJE;

        if (factorWarp > WARP_EXTREMO) {
            boolean fallaNucleo = random.nextDouble() < PROBABILIDAD_FALLO_WARP_EXTREMO;
            if (fallaNucleo) {
                this.hiperviajeListo = false;
                throw new FallaSistemasException(
                        "Fallo del nucleo de salto en warp extremo (factorWarp=" + factorWarp + ").");
            }
        }

        this.hiperviajeListo = true;
    }

    @Override
    public void recibirImpacto(double potenciaDano) throws EscudoCriticoException {
        if (this.integridadEscudo <= 0.0) {
            throw new EscudoCriticoException(
                    "No es posible recibir el impacto: los escudos ya estan inhabilitados.");
        }

        this.integridadEscudo -= potenciaDano;

        if (this.integridadEscudo <= 0.0) {
            this.integridadEscudo = 0.0;
            throw new EscudoCriticoException(
                    "El escudo ha colapsado tras recibir " + potenciaDano + " unidades de dano.");
        }
    }

    public double getIntegridadEscudo() {
        return integridadEscudo;
    }

    public boolean isHiperviajeListo() {
        return hiperviajeListo;
    }
}
