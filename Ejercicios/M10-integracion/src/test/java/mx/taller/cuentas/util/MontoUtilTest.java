package mx.taller.cuentas.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import mx.taller.cuentas.exception.DatoInvalidoException;
import mx.taller.cuentas.exception.MontoInvalidoException;

class MontoUtilTest {

    @Test
    @DisplayName("Refactor: un monto mayor que cero es válido")
    void montoPositivoEsValido() {
        assertDoesNotThrow(() -> MontoUtil.validarPositivo(new BigDecimal("0.01")));
    }

    @Test
    @DisplayName("Refactor: cero, un monto negativo o nulo son inválidos")
    void montoNoPositivoEsInvalido() {
        assertThrows(MontoInvalidoException.class, () -> MontoUtil.validarPositivo(BigDecimal.ZERO));
        assertThrows(MontoInvalidoException.class, () -> MontoUtil.validarPositivo(new BigDecimal("-5")));
        assertThrows(MontoInvalidoException.class, () -> MontoUtil.validarPositivo(null));
    }

    @Test
    @DisplayName("Refactor: un monto inválido también es un dato inválido (jerarquía)")
    void montoInvalidoEsUnDatoInvalido() {
        assertThrows(DatoInvalidoException.class, () -> MontoUtil.validarPositivo(BigDecimal.ZERO));
    }
}
