
package mx.taller.cuentas_api.util;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.MontoInvalidoException;

import static org.junit.jupiter.api.Assertions.*;

class MontoUtilTest {

    @Test
    @DisplayName("Un monto positivo es válido")
    void montoPositivoValido() {
        assertDoesNotThrow(
            () -> MontoUtil.validarPositivo(new BigDecimal("50.00"))
        );
    }

    @Test
    @DisplayName("Los montos cero, negativos y nulos son inválidos")
    void montosInvalidos() {
        assertAll(
            () -> assertThrows(
                MontoInvalidoException.class,
                () -> MontoUtil.validarPositivo(BigDecimal.ZERO)
            ),
            () -> assertThrows(
                MontoInvalidoException.class,
                () -> MontoUtil.validarPositivo(new BigDecimal("-50.00"))
            ),
            () -> assertThrows(
                MontoInvalidoException.class,
                () -> MontoUtil.validarPositivo(null)
            )
        );
    }

    @Test
    @DisplayName("MontoInvalidoException pertenece a DatoInvalidoException")
    void montoInvalidoEsDatoInvalido() {
        assertThrows(
            DatoInvalidoException.class,
            () -> MontoUtil.validarPositivo(BigDecimal.ZERO)
        );
    }
}
