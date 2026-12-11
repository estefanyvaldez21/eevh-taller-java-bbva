package mx.taller.cuentas_api.service.impl;

import java.util.List;
import mx.taller.cuentas_api.model.Cliente;
import mx.taller.cuentas_api.repository.ClienteRepository;
import mx.taller.cuentas_api.service.ClienteService;

public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteServiceImpl(
            ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public Cliente crear(String nombre, String correo) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Cliente buscarPorId(Long id) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<Cliente> listar() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Cliente actualizar(Long id, String nombre,
                              String correo, boolean activo) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void eliminar(Long id) {
        throw new UnsupportedOperationException();
    }
}
