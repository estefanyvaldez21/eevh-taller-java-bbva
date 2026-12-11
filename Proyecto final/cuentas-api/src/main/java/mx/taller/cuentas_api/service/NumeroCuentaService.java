package mx.taller.cuentas_api.service;

public interface NumeroCuentaService {

    /**
     * Genera el siguiente número de cuenta: 10 dígitos, consecutivo al anterior.
     */
    String siguiente();
}
