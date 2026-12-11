package mx.taller.cuentas_api.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClienteRequestDto {

    private String nombre;
    private String correo;
    private boolean activo;
}
