package mx.taller.cuentas.util;

import java.math.BigDecimal;
import mx.taller.cuentas.exception.MontoInvalidoException;

public final class MontoUtil {

    private MontoUtil() {
    }

    public static void validarPositivo(BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new MontoInvalidoException("El monto debe ser mayor que cero");
        }
    }
}
