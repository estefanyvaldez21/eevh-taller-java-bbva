package mx.taller.cuentas_api.service.impl;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mx.taller.cuentas_api.model.Cliente;
import mx.taller.cuentas_api.repository.ClienteRepository;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.CorreoDuplicadoException;
import mx.taller.cuentas_api.exception.ClienteNoEncontradoException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    @Test
    void crearClienteCorrectamente() {
        when(clienteRepository.existsByCorreo("ana@ejemplo.com"))
            .thenReturn(false);

        when(clienteRepository.save(any(Cliente.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        Cliente cliente = clienteService.crear(
            "Ana", "ana@ejemplo.com"
        );

        assertEquals("Ana", cliente.getNombre());
        assertEquals("ana@ejemplo.com", cliente.getCorreo());
        assertTrue(cliente.isActivo());

        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    void crearClienteConCorreoInvalido() {
        assertThrows(
            DatoInvalidoException.class,
            () -> clienteService.crear("Ana", "correo-invalido")
        );

        verify(clienteRepository, never())
            .save(any(Cliente.class));
    }

    @Test
    void crearClienteConCorreoDuplicado() {
        when(clienteRepository.existsByCorreo("ana@ejemplo.com"))
            .thenReturn(true);

        assertThrows(
            CorreoDuplicadoException.class,
            () -> clienteService.crear("Ana", "ana@ejemplo.com")
        );

        verify(clienteRepository, never())
            .save(any(Cliente.class));
    }

    @Test
    void buscarPorIdCorrectamente() {
        Cliente cliente = new Cliente(
            "Ana", "ana@ejemplo.com"
        );

        when(clienteRepository.findById(1L))
            .thenReturn(Optional.of(cliente));

        assertSame(cliente, clienteService.buscarPorId(1L));

        verify(clienteRepository).findById(1L);
    }

    @Test
    void buscarPorIdNoEncontrado() {
        when(clienteRepository.findById(99L))
            .thenReturn(Optional.empty());

        assertThrows(
            ClienteNoEncontradoException.class,
            () -> clienteService.buscarPorId(99L)
        );
    }
}
