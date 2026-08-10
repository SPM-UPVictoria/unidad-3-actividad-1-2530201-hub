package com.astrea.core;

import org.junit.Test;

import java.util.Random;

import static org.junit.Assert.*;

/**
 * Suite de pruebas unitarias del núcleo de simulación Astrea.
 *
 * Nota de diseño: {@link NaveExploracion} acepta una fuente de aleatoriedad
 * ({@link Random}) inyectable en su constructor. Para probar de forma
 * determinista el salto probabilístico en warp extremo (30% de fallo),
 * se usan aquí subclases anónimas de Random que fuerzan el resultado
 * deseado, en lugar de depender del azar real.
 */
public class NaveTest {

    // ---------- Utilidades de prueba ----------

    /** Random que siempre "falla" el nucleo (nextDouble() por debajo del umbral 0.30). */
    private static Random randomQueSiempreFalla() {
        return new Random() {
            @Override
            public double nextDouble() {
                return 0.0;
            }
        };
    }

    /** Random que nunca "falla" el nucleo (nextDouble() por encima del umbral 0.30). */
    private static Random randomQueNuncaFalla() {
        return new Random() {
            @Override
            public double nextDouble() {
                return 0.99;
            }
        };
    }

    // ---------- HAPPY PATHS ----------

    @Test
    public void testCrearNaveCargaValida() throws AstreaException {
        NaveCarga nave = new NaveCarga("AST-001", "Cargo-Class", 100.0, 200.0, 20.0, 100.0);

        assertEquals("AST-001", nave.getMatricula());
        assertEquals("Cargo-Class", nave.getModelo());
        assertEquals(100.0, nave.getCombustible(), 0.001);
        assertEquals(200.0, nave.getCapacidadCombustible(), 0.001);
        assertFalse(nave.estaSobrecargada());
    }

    @Test
    public void testCrearNaveExploracionValida() throws AstreaException {
        NaveExploracion nave = new NaveExploracion("AST-002", "Explorer-Class", 150.0, 300.0);

        assertEquals(100.0, nave.getIntegridadEscudo(), 0.001);
        assertTrue(nave.isHiperviajeListo());
    }

    @Test
    public void testRepostarCombustibleValido() throws AstreaException {
        NaveCarga nave = new NaveCarga("AST-003", "Cargo-Class", 50.0, 200.0, 0.0, 100.0);

        nave.repostarCombustible(30.0);

        assertEquals(80.0, nave.getCombustible(), 0.001);
    }

    @Test
    public void testViajarConsumoLinealNaveCarga() throws AstreaException {
        // cargaActual (10) no supera el 50% de cargaMaxima (100) -> consumo estandar 1.5/anio luz
        NaveCarga nave = new NaveCarga("AST-004", "Cargo-Class", 100.0, 200.0, 10.0, 100.0);

        nave.viajar(10.0); // consumo esperado: 15.0

        assertEquals(85.0, nave.getCombustible(), 0.001);
    }

    @Test
    public void testViajarConsumoLinealNaveExploracion() throws AstreaException {
        NaveExploracion nave = new NaveExploracion("AST-005", "Explorer-Class", 100.0, 300.0);

        nave.viajar(10.0); // consumo esperado: 0.8 * 10 = 8.0

        assertEquals(92.0, nave.getCombustible(), 0.001);
    }

    // ---------- EDGE CASES ----------

    @Test
    public void testSobrecargaDuplicaConsumoDeCombustible() throws AstreaException {
        // cargaActual (60) supera el 50% de cargaMaxima (100) -> consumo 3.0/anio luz
        NaveCarga nave = new NaveCarga("AST-006", "Cargo-Class", 100.0, 200.0, 60.0, 100.0);

        assertTrue(nave.estaSobrecargada());

        nave.viajar(10.0); // consumo esperado: 3.0 * 10 = 30.0

        assertEquals(70.0, nave.getCombustible(), 0.001);
    }

    @Test
    public void testActivarHiperviajeConsumeCincuentaUnidadesFijas() throws AstreaException, FallaSistemasException,
            CombustibleInsuficienteException {
        NaveExploracion nave = new NaveExploracion("AST-007", "Explorer-Class", 200.0, 300.0, randomQueNuncaFalla());

        nave.activarHiperviaje(5.0); // factorWarp <= 9.0, no hay probabilidad de fallo

        assertEquals(150.0, nave.getCombustible(), 0.001);
        assertTrue(nave.isHiperviajeListo());
    }

    @Test
    public void testSaltoWarpExtremoFallaNucleoLanzaExcepcionYDesactivaHiperviaje() throws AstreaException {
        NaveExploracion nave = new NaveExploracion("AST-008", "Explorer-Class", 200.0, 300.0, randomQueSiempreFalla());

        try {
            nave.activarHiperviaje(9.5); // factorWarp > 9.0 -> entra a evaluacion probabilistica
            fail("Se esperaba FallaSistemasException por fallo del nucleo en warp extremo.");
        } catch (FallaSistemasException e) {
            assertFalse(nave.isHiperviajeListo());
            // El combustible del intento igualmente se consume (se gasto al activar los capacitores).
            assertEquals(150.0, nave.getCombustible(), 0.001);
        } catch (CombustibleInsuficienteException e) {
            fail("No se esperaba CombustibleInsuficienteException en este escenario.");
        }
    }

    @Test
    public void testSaltoWarpExtremoExitosoDejaHiperviajeListo() throws AstreaException, FallaSistemasException,
            CombustibleInsuficienteException {
        NaveExploracion nave = new NaveExploracion("AST-009", "Explorer-Class", 200.0, 300.0, randomQueNuncaFalla());

        nave.activarHiperviaje(9.8); // factorWarp > 9.0, pero el nucleo no falla

        assertTrue(nave.isHiperviajeListo());
        assertEquals(150.0, nave.getCombustible(), 0.001);
    }

    // ---------- NEGATIVE PATHS ----------

    @Test
    public void testViajarSinCombustibleSuficienteLanzaExcepcionYNoAlteraCombustible() throws AstreaException {
        NaveCarga nave = new NaveCarga("AST-010", "Cargo-Class", 5.0, 200.0, 0.0, 100.0);

        try {
            nave.viajar(100.0); // requeriria 150.0 de combustible, solo hay 5.0
            fail("Se esperaba CombustibleInsuficienteException.");
        } catch (CombustibleInsuficienteException e) {
            // Principio de atomicidad: el combustible no debe verse afectado tras la falla.
            assertEquals(5.0, nave.getCombustible(), 0.001);
        }
    }

    @Test
    public void testActivarHiperviajeSinCombustibleSuficienteNoAlteraEstado() throws AstreaException {
        NaveExploracion nave = new NaveExploracion("AST-011", "Explorer-Class", 20.0, 300.0, randomQueNuncaFalla());

        try {
            nave.activarHiperviaje(5.0); // requiere 50.0, solo hay 20.0
            fail("Se esperaba CombustibleInsuficienteException.");
        } catch (CombustibleInsuficienteException e) {
            assertEquals(20.0, nave.getCombustible(), 0.001);
            assertTrue(nave.isHiperviajeListo());
        } catch (FallaSistemasException e) {
            fail("No se esperaba FallaSistemasException en este escenario.");
        }
    }

    @Test
    public void testRepostarQueExcedeCapacidadMaximaLanzaExcepcion() throws AstreaException {
        NaveCarga nave = new NaveCarga("AST-012", "Cargo-Class", 90.0, 100.0, 0.0, 100.0);

        try {
            nave.repostarCombustible(20.0); // 90 + 20 = 110 > capacidad (100)
            fail("Se esperaba AstreaException por violar el limite de capacidad de combustible.");
        } catch (AstreaException e) {
            // El encapsulamiento del limite se mantiene: el combustible no cambia.
            assertEquals(90.0, nave.getCombustible(), 0.001);
        }
    }

    @Test
    public void testConstructorConCombustibleInicialMayorACapacidadLanzaExcepcion() {
        try {
            new NaveCarga("AST-013", "Cargo-Class", 250.0, 200.0, 0.0, 100.0);
            fail("Se esperaba AstreaException: combustible inicial mayor a la capacidad maxima.");
        } catch (AstreaException e) {
            // Comportamiento esperado.
        }
    }

    @Test
    public void testRecibirImpactoColapsaEscudoLanzaEscudoCriticoException() throws AstreaException {
        NaveExploracion nave = new NaveExploracion("AST-014", "Explorer-Class", 100.0, 300.0);

        try {
            nave.recibirImpacto(150.0); // 100.0 - 150.0 <= 0.0
            fail("Se esperaba EscudoCriticoException por colapso del escudo.");
        } catch (EscudoCriticoException e) {
            assertEquals(0.0, nave.getIntegridadEscudo(), 0.001);
        }
    }

    @Test
    public void testRecibirImpactoConEscudosYaInhabilitadosLanzaExcepcion() throws AstreaException {
        NaveExploracion nave = new NaveExploracion("AST-015", "Explorer-Class", 100.0, 300.0);

        try {
            nave.recibirImpacto(100.0); // colapsa el escudo a 0.0
        } catch (EscudoCriticoException e) {
            // Colapso esperado en el primer impacto.
        }

        try {
            nave.recibirImpacto(1.0); // escudos ya inhabilitados
            fail("Se esperaba EscudoCriticoException por operar con escudos inhabilitados.");
        } catch (EscudoCriticoException e) {
            assertEquals(0.0, nave.getIntegridadEscudo(), 0.001);
        }
    }
}
