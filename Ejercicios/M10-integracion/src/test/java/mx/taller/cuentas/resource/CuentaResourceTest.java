package mx.taller.cuentas.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.core.Response;
import mx.taller.cuentas.dto.CuentaRequestDto;
import mx.taller.cuentas.exception.CuentaConSaldoException;
import mx.taller.cuentas.exception.CuentaNoEncontradaException;
import mx.taller.cuentas.model.Cuenta;
import mx.taller.cuentas.service.CuentaService;

/**
 * Prueba unitaria del recurso (módulo 10): CuentaResource es una clase Java más.
 * El servicio es un mock; no hay servidor, ni HTTP, ni ExceptionMapper.
 */
@ExtendWith(MockitoExtension.class)
class CuentaResourceTest {

    @Mock
    private CuentaService cuentaService;

    @InjectMocks
    private CuentaResource cuentaResource;

    private static Cuenta cuentaGuardada(Long id, String saldo) {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal(saldo));
        cuenta.setId(id);
        return cuenta;
    }

    // --- Demo: consultar ---

    @Test
    @DisplayName("consultar responde 200 con la cuenta que devuelve el servicio")
    void consultarResponde200ConLaCuenta() {
        Cuenta cuenta = cuentaGuardada(1L, "100.00");
        when(cuentaService.consultar(1L)).thenReturn(cuenta);

        Response response = cuentaResource.consultar(1L);

        assertEquals(200, response.getStatus());
        assertSame(cuenta, response.getEntity());
    }

    @Test
    @DisplayName("consultar una cuenta inexistente deja pasar la excepción (el 404 lo pone el mapper)")
    void consultarInexistenteLanzaLaExcepcion() {
        when(cuentaService.consultar(99L)).thenThrow(new CuentaNoEncontradaException(99L));

        assertThrows(CuentaNoEncontradaException.class, () -> cuentaResource.consultar(99L));
    }

    // --- Práctica guiada: abrir y cerrar ---

    @Test
    @DisplayName("abrir responde 201 con Location /cuentas/{id} y llama al servicio")
    void abrirResponde201ConLocation() {
        CuentaRequestDto dto = new CuentaRequestDto();
        dto.setTitular("Ana López");
        dto.setSaldoInicial(new BigDecimal("100.00"));
        when(cuentaService.abrir("Ana López", new BigDecimal("100.00"))).thenReturn(cuentaGuardada(1L, "100.00"));

        Response response = cuentaResource.abrir(dto);

        assertEquals(201, response.getStatus());
        assertEquals(URI.create("/cuentas/1"), response.getLocation());
        verify(cuentaService).abrir("Ana López", new BigDecimal("100.00"));
    }

    @Test
    @DisplayName("cerrar responde 204 sin cuerpo y llama al servicio")
    void cerrarResponde204() {
        Response response = cuentaResource.cerrar(1L);

        assertEquals(204, response.getStatus());
        verify(cuentaService).cerrar(1L);
    }

    // --- Si terminas antes (opcional) ---

    @Test
    @DisplayName("listar devuelve la lista del servicio")
    void listarDevuelveLaListaDelServicio() {
        List<Cuenta> cuentas = List.of(cuentaGuardada(1L, "100.00"), cuentaGuardada(2L, "0.00"));
        when(cuentaService.listar()).thenReturn(cuentas);

        assertSame(cuentas, cuentaResource.listar());
    }

    @Test
    @DisplayName("cerrar una cuenta con saldo deja pasar la excepción (el 409 lo pone el mapper)")
    void cerrarConSaldoLanzaLaExcepcion() {
        doThrow(new CuentaConSaldoException("No se puede cerrar la cuenta 1000000000: tiene saldo"))
                .when(cuentaService).cerrar(1L);

        assertThrows(CuentaConSaldoException.class, () -> cuentaResource.cerrar(1L));
    }
}
