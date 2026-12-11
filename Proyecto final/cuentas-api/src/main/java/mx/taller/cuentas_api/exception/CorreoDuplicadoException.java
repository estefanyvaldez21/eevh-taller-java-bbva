package mx.taller.cuentas_api.exception;

public class CorreoDuplicadoException
        extends ReglaNegocioException {

    public CorreoDuplicadoException(String correo) {
        super("El correo ya existe: " + correo);
    }
}
