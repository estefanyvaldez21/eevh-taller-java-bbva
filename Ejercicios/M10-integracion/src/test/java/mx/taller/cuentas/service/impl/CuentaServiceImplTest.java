package mx.taller.cuentas.service.impl;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mx.taller.cuentas.exception.CuentaConSaldoException;
import mx.taller.cuentas.exception.CuentaNoEncontradaException;
import mx.taller.cuentas.model.Cuenta;
import mx.taller.cuentas.repository.CuentaRepository;
import mx.taller.cuentas.service.NumeroCuentaService;

@ExtendWith(MockitoExtension.class)
class CuentaServiceImplTest {

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private NumeroCuentaService numeroCuentaService;

    @InjectMocks
    private CuentaServiceImpl cuentaService;

    private static Cuenta cuentaGuardada(Long id, String saldo) {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal(saldo));
        cuenta.setId(id);
        return cuenta;
    }

    // --- Demo y práctica guiada: abrir, consultar y listar ---

    @Test
    @DisplayName("P1: abrir pide el número, crea la cuenta y la guarda")
    void abrirGuardaLaCuentaConElNumeroGenerado() {
        when(numeroCuentaService.siguiente()).thenReturn("1000000000");
        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(invocacion -> {
            Cuenta cuenta = invocacion.getArgument(0);
            cuenta.setId(1L);
            return cuenta;
        });

        Cuenta cuenta = cuentaService.abrir("Ana López", new BigDecimal("100.00"));

        assertAll(
                () -> assertEquals(1L, cuenta.getId()),
                () -> assertEquals("1000000000", cuenta.getNumero()),
                () -> assertEquals("Ana López", cuenta.getTitular()));
        verify(numeroCuentaService, times(1)).siguiente();
        verify(cuentaRepository).save(any(Cuenta.class));
    }

    @Test
    @DisplayName("P2: consultar devuelve la cuenta que encuentra el repositorio")
    void consultarDevuelveLaCuentaExistente() {
        Cuenta guardada = cuentaGuardada(1L, "100.00");
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(guardada));

        assertSame(guardada, cuentaService.consultar(1L));
    }

    @Test
    @DisplayName("P3 (R5): consultar una cuenta inexistente lanza CuentaNoEncontradaException")
    void consultarCuentaInexistenteLanzaNoEncontrada() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CuentaNoEncontradaException.class, () -> cuentaService.consultar(99L));
    }

    @Test
    @DisplayName("P4: listar devuelve todas las cuentas del repositorio")
    void listarDevuelveTodasLasCuentas() {
        when(cuentaRepository.findAll()).thenReturn(List.of(cuentaGuardada(1L, "100.00"), cuentaGuardada(2L, "0.00")));

        assertEquals(2, cuentaService.listar().size());
    }

    // --- Práctica autónoma: actualizarTitular y cerrar ---

    @Test
    @DisplayName("P5 (R5): actualizarTitular de una cuenta inexistente no guarda nada")
    void actualizarTitularCuentaInexistenteNoGuarda() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CuentaNoEncontradaException.class,
                () -> cuentaService.actualizarTitular(99L, "Ana María López"));
        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }

    @Test
    @DisplayName("P6: actualizarTitular cambia el titular y guarda la cuenta")
    void actualizarTitularCambiaYGuarda() {
        Cuenta guardada = cuentaGuardada(1L, "100.00");
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(guardada));
        when(cuentaRepository.save(guardada)).thenReturn(guardada);

        Cuenta actualizada = cuentaService.actualizarTitular(1L, "Ana María López");

        assertEquals("Ana María López", actualizada.getTitular());
        verify(cuentaRepository).save(guardada);
    }

    @Test
    @DisplayName("P7 (R5): cerrar una cuenta inexistente no borra nada")
    void cerrarCuentaInexistenteNoBorra() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CuentaNoEncontradaException.class, () -> cuentaService.cerrar(99L));
        verify(cuentaRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("P8: cerrar una cuenta con saldo cero la borra")
    void cerrarCuentaSinSaldoLaBorra() {
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuentaGuardada(1L, "0.00")));

        cuentaService.cerrar(1L);

        verify(cuentaRepository).deleteById(1L);
    }

    @Test
    @DisplayName("P9 (R6): cerrar una cuenta con saldo lanza CuentaConSaldoException y no la borra")
    void cerrarCuentaConSaldoNoLaBorra() {
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuentaGuardada(1L, "100.00")));

        assertThrows(CuentaConSaldoException.class, () -> cuentaService.cerrar(1L));
        verify(cuentaRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("P10: si el repositorio falla al borrar, la excepción llega a quien llamó (nace en verde: protege)")
    void cerrarPropagaLaFallaDelRepositorio() {
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuentaGuardada(1L, "0.00")));
        doThrow(new IllegalStateException("Falla del almacenamiento")).when(cuentaRepository).deleteById(1L);

        assertThrows(IllegalStateException.class, () -> cuentaService.cerrar(1L));
    }
}
