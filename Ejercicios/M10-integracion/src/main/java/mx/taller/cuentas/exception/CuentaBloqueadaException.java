package mx.taller.cuentas.exception;

public class CuentaBloqueadaException extends ReglaNegocioException {

    public CuentaBloqueadaException(String mensaje) {
        super(mensaje);
    }
}
