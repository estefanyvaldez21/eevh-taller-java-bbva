package mx.taller.cuentas_api.resource;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mx.taller.cuentas_api.dto.CuentaRequestDto;
import mx.taller.cuentas_api.model.Cuenta;
import mx.taller.cuentas_api.service.CuentaService;
import mx.taller.cuentas_api.exception.CuentaNoEncontradaException;
import mx.taller.cuentas_api.exception.CuentaConSaldoException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CuentaResourceTest {

    @Mock
    private CuentaService cuentaService;

    @InjectMocks
    private CuentaResource cuentaResource;

    @Test
    void consultarCuentaExistente() {
        Cuenta cuenta = mock(Cuenta.class);

        when(cuentaService.consultar(1L)).thenReturn(cuenta);

        Response respuesta = cuentaResource.consultar(1L);

        assertEquals(200, respuesta.getStatus());
        assertSame(cuenta, respuesta.getEntity());

        verify(cuentaService).consultar(1L);
    }

    @Test
    void consultarCuentaInexistente() {
        when(cuentaService.consultar(99L))
            .thenThrow(new CuentaNoEncontradaException(99L));

        assertThrows(
            CuentaNoEncontradaException.class,
            () -> cuentaResource.consultar(99L)
        );
    }

    @Test
    void abrirCuenta() {
        Cuenta cuenta = mock(Cuenta.class);
        when(cuenta.getId()).thenReturn(1L);

        CuentaRequestDto dto = new CuentaRequestDto();
        dto.setTitular("Ana López");
        dto.setSaldoInicial(new BigDecimal("100.00"));

        when(cuentaService.abrir(
            "Ana López", new BigDecimal("100.00")
        )).thenReturn(cuenta);

        Response respuesta = cuentaResource.abrir(dto);

        assertEquals(201, respuesta.getStatus());
        assertEquals(URI.create("/cuentas/1"),
                     respuesta.getLocation());
        assertSame(cuenta, respuesta.getEntity());

        verify(cuentaService).abrir(
            "Ana López", new BigDecimal("100.00")
        );
    }

    @Test
    void cerrarCuentaSinSaldo() {
        Response respuesta = cuentaResource.cerrar(1L);

        assertEquals(204, respuesta.getStatus());

        verify(cuentaService).cerrar(1L);
    }

    @Test
    void listarCuentas() {
        Cuenta cuenta = mock(Cuenta.class);
        List<Cuenta> cuentas = List.of(cuenta);

        when(cuentaService.listar()).thenReturn(cuentas);

        Response respuesta = cuentaResource.listar();

        assertEquals(200, respuesta.getStatus());
        assertSame(cuentas, respuesta.getEntity());

        verify(cuentaService).listar();
    }

    @Test
    void cerrarCuentaConSaldo() {
        doThrow(new CuentaConSaldoException(
            "No se puede cerrar una cuenta con saldo"
        )).when(cuentaService).cerrar(1L);

        assertThrows(
            CuentaConSaldoException.class,
            () -> cuentaResource.cerrar(1L)
        );

        verify(cuentaService).cerrar(1L);
    }
}
