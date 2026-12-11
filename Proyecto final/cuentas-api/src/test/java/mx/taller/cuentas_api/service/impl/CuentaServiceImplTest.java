package mx.taller.cuentas_api.service.impl;
import mx.taller.cuentas_api.exception.CuentaNoEncontradaException;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.List;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import mx.taller.cuentas_api.exception.CuentaConSaldoException;
import mx.taller.cuentas_api.model.Cuenta;
import mx.taller.cuentas_api.repository.CuentaRepository;
import mx.taller.cuentas_api.service.NumeroCuentaService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class CuentaServiceImplTest {

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private NumeroCuentaService numeroCuentaService;

    @InjectMocks
    private CuentaServiceImpl cuentaService;

    @Test
    @DisplayName("P1 - Abrir una cuenta genera su numero y la guarda")
    void abrirCuenta() {

        when(numeroCuentaService.siguiente())
            .thenReturn("1000000000");

        when(cuentaRepository.save(any(Cuenta.class)))
            .thenAnswer(invocacion -> {
                Cuenta cuenta = invocacion.getArgument(0);
                cuenta.setId(1L);
                return cuenta;
            });

        Cuenta resultado = cuentaService.abrir(
            "Ana López",
            new BigDecimal("100.00")
        );

        assertAll(
            () -> assertEquals(1L, resultado.getId()),
            () -> assertEquals("1000000000", resultado.getNumero()),
            () -> assertEquals("Ana López", resultado.getTitular())
        );

        verify(numeroCuentaService).siguiente();
        verify(cuentaRepository).save(any(Cuenta.class));
    }


@Test
@DisplayName("P2 - Consultar una cuenta existente")
void consultarCuentaExistente() {

    Cuenta cuenta = new Cuenta(
        "1000000000",
        "Ana López",
        new BigDecimal("100.00")
    );

    cuenta.setId(1L);

    when(cuentaRepository.findById(1L))
        .thenReturn(Optional.of(cuenta));

    Cuenta resultado = cuentaService.consultar(1L);

    assertSame(cuenta, resultado);
}


@Test
@DisplayName("P3 - Consultar una cuenta inexistente lanza excepcion")
void consultarCuentaInexistente() {

    when(cuentaRepository.findById(99L))
        .thenReturn(Optional.empty());

    assertThrows(
        CuentaNoEncontradaException.class,
        () -> cuentaService.consultar(99L)
    );
}


@Test
@DisplayName("P4 - Listar todas las cuentas")
void listarCuentas() {

    Cuenta cuenta1 = new Cuenta(
        "1000000000",
        "Ana López",
        new BigDecimal("100.00")
    );

    Cuenta cuenta2 = new Cuenta(
        "1000000001",
        "Carlos Pérez",
        new BigDecimal("200.00")
    );

    cuenta1.setId(1L);
    cuenta2.setId(2L);

    when(cuentaRepository.findAll())
        .thenReturn(List.of(cuenta1, cuenta2));

    List<Cuenta> resultado = cuentaService.listar();

    assertEquals(2, resultado.size());

    assertSame(cuenta1, resultado.get(0));
    assertSame(cuenta2, resultado.get(1));

    verify(cuentaRepository).findAll();
}


@Test
@DisplayName("P5 - Actualizar una cuenta inexistente lanza excepcion")
void actualizarCuentaInexistente() {

    when(cuentaRepository.findById(99L))
        .thenReturn(Optional.empty());

    assertThrows(
        CuentaNoEncontradaException.class,
        () -> cuentaService.actualizarTitular(
            99L,
            "María García"
        )
    );

    verify(cuentaRepository, never())
        .save(any(Cuenta.class));
}

@Test
@DisplayName("P6 - Actualizar el titular de una cuenta y guardar")
void actualizarCuentaExistente() {

    Cuenta cuenta = new Cuenta(
        "1000000000",
        "Ana López",
        new BigDecimal("100.00")
    );

    cuenta.setId(1L);

    when(cuentaRepository.findById(1L))
        .thenReturn(Optional.of(cuenta));

    when(cuentaRepository.save(any(Cuenta.class)))
        .thenAnswer(invocacion -> invocacion.getArgument(0));

    Cuenta resultado = cuentaService.actualizarTitular(
        1L,
        "María García"
    );

    assertEquals("María García", resultado.getTitular());

    assertSame(cuenta, resultado);

    verify(cuentaRepository).save(cuenta);
}


@Test
@DisplayName("P7 - Cerrar una cuenta inexistente lanza excepcion")
void cerrarCuentaInexistente() {

    when(cuentaRepository.findById(99L))
        .thenReturn(Optional.empty());

    assertThrows(
        CuentaNoEncontradaException.class,
        () -> cuentaService.cerrar(99L)
    );

    verify(cuentaRepository, never())
        .deleteById(anyLong());
}


@Test
@DisplayName("P8 - Cerrar una cuenta sin saldo")
void cerrarCuentaSinSaldo() {

    Cuenta cuenta = new Cuenta(
        "1000000000",
        "Ana López",
        BigDecimal.ZERO
    );

    cuenta.setId(1L);

    when(cuentaRepository.findById(1L))
        .thenReturn(Optional.of(cuenta));

    cuentaService.cerrar(1L);

    verify(cuentaRepository, times(1))
        .deleteById(1L);
}


@Test
@DisplayName("P9 - No se puede cerrar una cuenta con saldo")
void cerrarCuentaConSaldo() {

    Cuenta cuenta = new Cuenta(
        "1000000000",
        "Ana López",
        new BigDecimal("100.00")
    );

    cuenta.setId(1L);

    when(cuentaRepository.findById(1L))
        .thenReturn(Optional.of(cuenta));

    assertThrows(
        CuentaConSaldoException.class,
        () -> cuentaService.cerrar(1L)
    );

    verify(cuentaRepository, never())
        .deleteById(anyLong());
}


@Test
@DisplayName("P10 - Propagar fallo del repositorio al cerrar cuenta")
void cerrarCuentaFalloRepositorio() {

    Cuenta cuenta = new Cuenta(
        "1000000000",
        "Ana López",
        BigDecimal.ZERO
    );

    cuenta.setId(1L);

    when(cuentaRepository.findById(1L))
        .thenReturn(Optional.of(cuenta));

    RuntimeException fallo =
        new RuntimeException("Fallo del repositorio");

    doThrow(fallo)
        .when(cuentaRepository)
        .deleteById(1L);

    RuntimeException resultado = assertThrows(
        RuntimeException.class,
        () -> cuentaService.cerrar(1L)
    );

    assertSame(fallo, resultado);

    verify(cuentaRepository).deleteById(1L);
}


}
