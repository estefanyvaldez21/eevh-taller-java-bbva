package mx.taller.cuentas_api.service;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import mx.taller.cuentas_api.service.impl.NumeroCuentaServiceImpl;

@SpringBootTest
class NumeroCuentaServiceContextTest {

    private final NumeroCuentaService numeroCuentaService;

    @Autowired
    NumeroCuentaServiceContextTest(NumeroCuentaService numeroCuentaService) {
        this.numeroCuentaService = numeroCuentaService;
    }

    @Test
    @DisplayName("Spring crea el bean y lo entrega por su interfaz")
    void elBeanExiste() {
        assertNotNull(numeroCuentaService);
        assertInstanceOf(NumeroCuentaServiceImpl.class, numeroCuentaService);
    }

    @Test
    @DisplayName("El bean que creó Spring genera números de 10 dígitos")
    void elBeanGeneraDiezDigitos() {
        String numero = numeroCuentaService.siguiente();

        assertTrue(numero.matches("\\d{10}"), "Se esperaban 10 dígitos y llegó: " + numero);
    }
}
