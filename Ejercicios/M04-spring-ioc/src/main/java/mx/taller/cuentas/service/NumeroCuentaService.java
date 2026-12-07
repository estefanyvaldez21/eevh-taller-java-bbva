package mx.taller.cuentas.service;

public interface NumeroCuentaService {

    /**
     * Genera el siguiente número de cuenta: 10 dígitos, consecutivo al anterior.
     */
    String siguiente();
}
