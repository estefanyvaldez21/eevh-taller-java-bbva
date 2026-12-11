
package mx.taller.cuentas_api.model;
import mx.taller.cuentas_api.exception.SaldoInsuficienteException;
import mx.taller.cuentas_api.exception.MontoInvalidoException;
import java.math.BigDecimal;
import mx.taller.cuentas_api.enums.EstatusCuenta;
import mx.taller.cuentas_api.enums.EstatusCuenta;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import mx.taller.cuentas_api.exception.CuentaBloqueadaException;

import static org.junit.jupiter.api.Assertions.*;

class CuentaTest {

    private Cuenta cuenta;

    @BeforeEach
    void preparar() {
        cuenta = new Cuenta(
            "1000000000",
            "Ana López",
            new BigDecimal("100.00")
        );
    }

    @Test
    @DisplayName("Una cuenta nueva guarda sus datos y tiene id nulo")
    void crearCuenta() {
        assertAll(
            () -> assertEquals("1000000000", cuenta.getNumero()),
            () -> assertEquals("Ana López", cuenta.getTitular()),
            () -> assertSaldo("100.00"),
            () -> assertNull(cuenta.getId())
        );
    }


@Test
@DisplayName("El titular no puede estar vacío ni ser nulo")
void titularInvalido() {
    assertAll(
        () -> assertThrows(
            DatoInvalidoException.class,
            () -> new Cuenta(
                "1000000000",
                "  ",
                new BigDecimal("100.00")
            )
        ),
        () -> assertThrows(
            DatoInvalidoException.class,
            () -> new Cuenta(
                "1000000000",
                null,
                new BigDecimal("100.00")
            )
        )
    );
}


@Test
@DisplayName("El saldo inicial no puede ser negativo")
void saldoInicialNegativo() {
    assertThrows(
        MontoInvalidoException.class,
        () -> new Cuenta(
            "1000000000",
            "Ana López",
            new BigDecimal("-100.00")
        )
    );
}


@Test
@DisplayName("Abonar dinero incrementa el saldo de la cuenta")
void abonarIncrementaSaldo() {
    cuenta.abonar(new BigDecimal("50.00"));

    assertSaldo("150.00");
}


@Test
@DisplayName("Abonar cero o un monto negativo no está permitido")
void abonarMontoInvalido() {
    assertAll(
        () -> assertThrows(
            MontoInvalidoException.class,
            () -> cuenta.abonar(new BigDecimal("0.00"))
        ),
        () -> assertThrows(
            MontoInvalidoException.class,
            () -> cuenta.abonar(new BigDecimal("-50.00"))
        )
    );

    assertSaldo("100.00");
}


@Test
@DisplayName("Cargar dinero disminuye el saldo de la cuenta")
void cargarDisminuyeSaldo() {
    cuenta.cargar(new BigDecimal("30.00"));

    assertSaldo("70.00");
}


@Test
@DisplayName("Cargar cero o un monto negativo no está permitido")
void cargarMontoInvalido() {
    assertAll(
        () -> assertThrows(
            MontoInvalidoException.class,
            () -> cuenta.cargar(new BigDecimal("0.00"))
        ),
        () -> assertThrows(
            MontoInvalidoException.class,
            () -> cuenta.cargar(new BigDecimal("-30.00"))
        )
    );

    assertSaldo("100.00");
}


@Test
@DisplayName("Cargar más del saldo disponible no está permitido")
void cargarSaldoInsuficiente() {
    assertThrows(
        SaldoInsuficienteException.class,
        () -> cuenta.cargar(new BigDecimal("100.01"))
    );

    assertSaldo("100.00");
}


@Test
@DisplayName("Toda cuenta nueva nace activa")
void cuentaNuevaActiva() {
    assertEquals(
        EstatusCuenta.ACTIVA,
        cuenta.getEstatus()
    );
}


@Test
@DisplayName("Bloquear una cuenta cambia su estatus a BLOQUEADA")
void bloquearCuenta() {
    cuenta.bloquear();

    assertEquals(
        EstatusCuenta.BLOQUEADA,
        cuenta.getEstatus()
    );
}


@Test
@DisplayName("Desbloquear una cuenta cambia su estatus a ACTIVA")
void desbloquearCuenta() {
    cuenta.bloquear();

    cuenta.desbloquear();

    assertEquals(
        EstatusCuenta.ACTIVA,
        cuenta.getEstatus()
    );
}


@Test
@DisplayName("Una cuenta bloqueada no acepta abonos")
void abonarCuentaBloqueada() {
    cuenta.bloquear();

    assertThrows(
        CuentaBloqueadaException.class,
        () -> cuenta.abonar(new BigDecimal("50.00"))
    );

    assertSaldo("100.00");
}


@Test
@DisplayName("Una cuenta bloqueada no acepta cargos")
void cargarCuentaBloqueada() {
    cuenta.bloquear();

    assertThrows(
        CuentaBloqueadaException.class,
        () -> cuenta.cargar(new BigDecimal("30.00"))
    );

    assertSaldo("100.00");
}


@Test
@DisplayName("Actualizar el titular de una cuenta")
void actualizarTitular() {
    cuenta.actualizarTitular("María García");

    assertEquals("María García", cuenta.getTitular());
}


@Test
@DisplayName("Actualizar con un titular invalido no esta permitido")
void actualizarTitularInvalido() {

    assertAll(
        () -> assertThrows(
            DatoInvalidoException.class,
            () -> cuenta.actualizarTitular(null)
        ),

        () -> assertThrows(
            DatoInvalidoException.class,
            () -> cuenta.actualizarTitular("")
        ),

        () -> assertThrows(
            DatoInvalidoException.class,
            () -> cuenta.actualizarTitular("   ")
        )
    );

    assertEquals("Ana López", cuenta.getTitular());
}


    private void assertSaldo(String esperado) {
        assertEquals(
            0,
            new BigDecimal(esperado).compareTo(cuenta.getSaldo())
        );
    }
}
