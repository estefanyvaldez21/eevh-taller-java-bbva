
package mx.taller.cuentas_api.model;
import mx.taller.cuentas_api.exception.CuentaBloqueadaException;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;
import jakarta.persistence.*;
import mx.taller.cuentas_api.enums.EstatusCuenta;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.MontoInvalidoException;
import mx.taller.cuentas_api.exception.SaldoInsuficienteException;
import mx.taller.cuentas_api.util.MontoUtil;

@Getter
@Entity
@Table(name = "cuentas")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Cuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String numero;
    private String titular;
    @Column(precision = 15, scale = 2)
    private BigDecimal saldo;
    @Enumerated(EnumType.STRING)
    private EstatusCuenta estatus;

    public Cuenta(String numero, String titular, BigDecimal saldoInicial) {

        if (titular == null || titular.isBlank()) {
            throw new DatoInvalidoException("El titular es obligatorio");
        }

        if (saldoInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new MontoInvalidoException(
                "El saldo inicial no puede ser negativo"
            );
        }

        this.numero = numero;
        this.titular = titular;
        this.saldo = saldoInicial;
        this.estatus = EstatusCuenta.ACTIVA;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void abonar(BigDecimal monto) {
    if (estatus == EstatusCuenta.BLOQUEADA) {
        throw new CuentaBloqueadaException(
            "La cuenta está bloqueada"
        );
    }

    MontoUtil.validarPositivo(monto);
    saldo = saldo.add(monto);
}

    public void cargar(BigDecimal monto) {
    if (estatus == EstatusCuenta.BLOQUEADA) {
        throw new CuentaBloqueadaException(
            "La cuenta está bloqueada"
        );
    }

    MontoUtil.validarPositivo(monto);

    if (monto.compareTo(saldo) > 0) {
        throw new SaldoInsuficienteException(
            "El saldo es insuficiente"
        );
    }

    saldo = saldo.subtract(monto);
}

    public void bloquear() {
    this.estatus = EstatusCuenta.BLOQUEADA;
}

public void desbloquear() {
    this.estatus = EstatusCuenta.ACTIVA;
}

public void actualizarTitular(String titular) {
    if (titular == null || titular.isBlank()) {
        throw new DatoInvalidoException(
            "El titular es obligatorio"
        );
    }

    this.titular = titular;
}

}
