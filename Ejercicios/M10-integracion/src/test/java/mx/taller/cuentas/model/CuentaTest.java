package mx.taller.cuentas.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import mx.taller.cuentas.enums.EstatusCuenta;
import mx.taller.cuentas.exception.CuentaBloqueadaException;
import mx.taller.cuentas.exception.DatoInvalidoException;
import mx.taller.cuentas.exception.MontoInvalidoException;
import mx.taller.cuentas.exception.SaldoInsuficienteException;

class CuentaTest {

    private Cuenta cuenta;

    @BeforeEach
    void preparar() {
        cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
    }

    private void assertSaldo(String esperado) {
        assertEquals(0, new BigDecimal(esperado).compareTo(cuenta.getSaldo()),
                "Saldo esperado " + esperado + " y llegó " + cuenta.getSaldo());
    }

    // --- Práctica guiada: crear (R1), abonar y cargar (R2, R3) ---

    @Test
    @DisplayName("Ciclo 1: una cuenta nueva guarda número, titular y saldo inicial, sin id")
    void crearCuenta() {
        assertAll(
                () -> assertEquals("1000000000", cuenta.getNumero()),
                () -> assertEquals("Ana López", cuenta.getTitular()),
                () -> assertEquals(0, new BigDecimal("100.00").compareTo(cuenta.getSaldo())),
                () -> assertNull(cuenta.getId()));
    }

    @Test
    @DisplayName("Ciclo 2 (R1): el titular vacío o nulo es un dato inválido")
    void titularVacioEsInvalido() {
        assertAll(
                () -> assertThrows(DatoInvalidoException.class,
                        () -> new Cuenta("1000000001", "  ", BigDecimal.ZERO)),
                () -> assertThrows(DatoInvalidoException.class,
                        () -> new Cuenta("1000000001", null, BigDecimal.ZERO)));
    }

    @Test
    @DisplayName("Ciclo 3 (R1): el saldo inicial negativo es un monto inválido")
    void saldoInicialNegativoEsInvalido() {
        assertThrows(MontoInvalidoException.class,
                () -> new Cuenta("1000000001", "Ana López", new BigDecimal("-0.01")));
    }

    @Test
    @DisplayName("Ciclo 4: abonar suma el monto al saldo")
    void abonarSumaAlSaldo() {
        cuenta.abonar(new BigDecimal("50.00"));

        assertSaldo("150.00");
    }

    @Test
    @DisplayName("Ciclo 5 (R2): abonar cero o un monto negativo es inválido")
    void abonarMontoNoPositivoEsInvalido() {
        assertAll(
                () -> assertThrows(MontoInvalidoException.class, () -> cuenta.abonar(BigDecimal.ZERO)),
                () -> assertThrows(MontoInvalidoException.class, () -> cuenta.abonar(new BigDecimal("-5"))));
        assertSaldo("100.00");
    }

    @Test
    @DisplayName("Ciclo 6: cargar resta el monto del saldo")
    void cargarRestaDelSaldo() {
        cuenta.cargar(new BigDecimal("30.00"));

        assertSaldo("70.00");
    }

    @Test
    @DisplayName("Ciclo 7 (R2): cargar cero o un monto negativo es inválido")
    void cargarMontoNoPositivoEsInvalido() {
        assertAll(
                () -> assertThrows(MontoInvalidoException.class, () -> cuenta.cargar(BigDecimal.ZERO)),
                () -> assertThrows(MontoInvalidoException.class, () -> cuenta.cargar(new BigDecimal("-5"))));
        assertSaldo("100.00");
    }

    @Test
    @DisplayName("Ciclo 8 (R3): cargar más que el saldo lanza saldo insuficiente y no cambia el saldo")
    void cargarMasQueElSaldoEsInsuficiente() {
        assertThrows(SaldoInsuficienteException.class, () -> cuenta.cargar(new BigDecimal("100.01")));
        assertSaldo("100.00");
    }

    // --- Práctica autónoma: estatus, bloquear/desbloquear y R4 ---

    @Test
    @DisplayName("Ciclo 9: toda cuenta nueva nace ACTIVA")
    void cuentaNuevaNaceActiva() {
        assertEquals(EstatusCuenta.ACTIVA, cuenta.getEstatus());
    }

    @Test
    @DisplayName("Ciclo 10: bloquear deja la cuenta BLOQUEADA")
    void bloquearDejaLaCuentaBloqueada() {
        cuenta.bloquear();

        assertEquals(EstatusCuenta.BLOQUEADA, cuenta.getEstatus());
    }

    @Test
    @DisplayName("Ciclo 11: desbloquear devuelve la cuenta a ACTIVA")
    void desbloquearDevuelveLaCuentaAActiva() {
        cuenta.bloquear();
        cuenta.desbloquear();

        assertEquals(EstatusCuenta.ACTIVA, cuenta.getEstatus());
    }

    @Test
    @DisplayName("Ciclo 12 (R4): una cuenta bloqueada no acepta abonos")
    void cuentaBloqueadaNoAceptaAbonos() {
        cuenta.bloquear();

        assertThrows(CuentaBloqueadaException.class, () -> cuenta.abonar(new BigDecimal("10.00")));
        assertSaldo("100.00");
    }

    @Test
    @DisplayName("Ciclo 13 (R4): una cuenta bloqueada no acepta cargos")
    void cuentaBloqueadaNoAceptaCargos() {
        cuenta.bloquear();

        assertThrows(CuentaBloqueadaException.class, () -> cuenta.cargar(new BigDecimal("10.00")));
        assertSaldo("100.00");
    }

    // --- Módulo 6: actualizarTitular (práctica autónoma, antes del servicio) ---

    @Test
    @DisplayName("Ciclo 14: actualizarTitular cambia el titular")
    void actualizarTitularCambiaElTitular() {
        cuenta.actualizarTitular("Ana María López");

        assertEquals("Ana María López", cuenta.getTitular());
    }

    @Test
    @DisplayName("Ciclo 15 (R1): actualizarTitular rechaza un titular vacío o nulo y no lo cambia")
    void actualizarTitularVacioEsInvalido() {
        assertAll(
                () -> assertThrows(DatoInvalidoException.class, () -> cuenta.actualizarTitular("  ")),
                () -> assertThrows(DatoInvalidoException.class, () -> cuenta.actualizarTitular(null)));
        assertEquals("Ana López", cuenta.getTitular());
    }
}
