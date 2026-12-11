package mx.taller.cuentas_api.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NumeroCuentaServiceImplTest {

    private NumeroCuentaServiceImpl servicio;

    @BeforeEach
    void preparar() {
        servicio = new NumeroCuentaServiceImpl();
    }

    @Test
    @DisplayName("El número tiene exactamente 10 dígitos")
    void siguienteTieneDiezDigitos() {
        String numero = servicio.siguiente();

        assertTrue(numero.matches("\\d{10}"), "Se esperaban 10 dígitos y llegó: " + numero);
    }

    @Test
    @DisplayName("Dos llamadas seguidas dan números distintos y consecutivos")
    void siguienteDaNumerosConsecutivos() {
        long primero = Long.parseLong(servicio.siguiente());
        long segundo = Long.parseLong(servicio.siguiente());

        assertNotEquals(primero, segundo);
        assertEquals(primero + 1, segundo);
    }
}
