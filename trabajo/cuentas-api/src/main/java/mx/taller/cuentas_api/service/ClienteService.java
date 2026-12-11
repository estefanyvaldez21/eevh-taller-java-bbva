package mx.taller.cuentas_api.service;

import java.util.List;
import mx.taller.cuentas_api.model.Cliente;

public interface ClienteService {

    Cliente crear(String nombre, String correo);

    Cliente buscarPorId(Long id);

    List<Cliente> listar();

    Cliente actualizar(Long id, String nombre,
                       String correo, boolean activo);

    void eliminar(Long id);
}
