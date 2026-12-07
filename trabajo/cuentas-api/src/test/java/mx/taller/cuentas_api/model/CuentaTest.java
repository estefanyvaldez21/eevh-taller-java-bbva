
package mx.taller.cuentas_api.model;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CuentaTest {

    private Cuenta cuenta;

    @BeforeEach
    void preparar() {
        cuenta = new Cuenta(
            "1000000000",
            "Ana López",
            new BigDecimal("100.00")
        );
    }

    @Test
    @DisplayName("Una cuenta nueva guarda sus datos y tiene id nulo")
    void crearCuenta() {
        assertAll(
            () -> assertEquals("1000000000", cuenta.getNumero()),
            () -> assertEquals("Ana López", cuenta.getTitular()),
            () -> assertSaldo("100.00"),
            () -> assertNull(cuenta.getId())
        );
    }

    private void assertSaldo(String esperado) {
        assertEquals(
            0,
            new BigDecimal(esperado).compareTo(cuenta.getSaldo())
        );
    }
}
