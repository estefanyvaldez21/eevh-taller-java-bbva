package mx.taller.cuentas_api.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.taller.cuentas_api.model.Cliente;
import mx.taller.cuentas_api.repository.ClienteRepository;
import mx.taller.cuentas_api.service.ClienteService;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.CorreoDuplicadoException;
import mx.taller.cuentas_api.exception.ClienteNoEncontradoException;

@Service
@Transactional
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteServiceImpl(
            ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Override
    public Cliente crear(String nombre, String correo) {

        if (correo == null || !correo.contains("@")) {
            throw new DatoInvalidoException(
                "El correo debe contener @"
            );
        }

        if (clienteRepository.existsByCorreo(correo)) {
            throw new CorreoDuplicadoException(correo);
        }

        Cliente cliente = new Cliente(nombre, correo);

        return clienteRepository.save(cliente);
    }

    @Override
    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
            .orElseThrow(
                () -> new ClienteNoEncontradoException(id)
            );
    }

    @Override
    public List<Cliente> listar() {
        return clienteRepository.findAll();
    }

    @Override
    public Cliente actualizar(Long id, String nombre,
                              String correo, boolean activo) {

        Cliente cliente = buscarPorId(id);

        if (correo == null || !correo.contains("@")) {
            throw new DatoInvalidoException(
                "El correo debe contener @"
            );
        }

        if (!correo.equals(cliente.getCorreo())
                && clienteRepository.existsByCorreo(correo)) {
            throw new CorreoDuplicadoException(correo);
        }

        cliente.actualizar(nombre, correo, activo);

        return clienteRepository.save(cliente);
    }

    @Override
    public void eliminar(Long id) {
        buscarPorId(id);
        clienteRepository.deleteById(id);
    }
}
