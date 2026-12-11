package mx.taller.cuentas.exception;

public class SaldoInsuficienteException extends ReglaNegocioException {

    public SaldoInsuficienteException(String mensaje) {
        super(mensaje);
    }
}
