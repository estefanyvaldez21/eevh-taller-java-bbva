package mx.taller.cuentas.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import mx.taller.cuentas.enums.EstatusCuenta;
import mx.taller.cuentas.exception.CuentaBloqueadaException;
import mx.taller.cuentas.exception.DatoInvalidoException;
import mx.taller.cuentas.exception.MontoInvalidoException;
import mx.taller.cuentas.exception.SaldoInsuficienteException;
import mx.taller.cuentas.util.MontoUtil;

@Entity
@Table(name = "cuentas")
@Getter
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
        validarTitular(titular);
        if (saldoInicial == null || saldoInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new MontoInvalidoException("El saldo inicial no puede ser negativo");
        }
        this.numero = numero;
        this.titular = titular;
        this.saldo = saldoInicial;
        this.estatus = EstatusCuenta.ACTIVA;
    }

    /** Lo asigna la base de datos al guardar (desde el módulo 9); vale null hasta entonces. Los tests del servicio lo usan para preparar datos. */
    public void setId(Long id) {
        this.id = id;
    }

    public void abonar(BigDecimal monto) {
        MontoUtil.validarPositivo(monto);
        validarActiva();
        saldo = saldo.add(monto);
    }

    public void cargar(BigDecimal monto) {
        MontoUtil.validarPositivo(monto);
        validarActiva();
        if (saldo.compareTo(monto) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente para cargar " + monto);
        }
        saldo = saldo.subtract(monto);
    }

    public void actualizarTitular(String titular) {
        validarTitular(titular);
        this.titular = titular;
    }

    public void bloquear() {
        estatus = EstatusCuenta.BLOQUEADA;
    }

    public void desbloquear() {
        estatus = EstatusCuenta.ACTIVA;
    }

    private void validarActiva() {
        if (estatus == EstatusCuenta.BLOQUEADA) {
            throw new CuentaBloqueadaException("La cuenta " + numero + " está bloqueada");
        }
    }

    private static void validarTitular(String titular) {
        if (titular == null || titular.isBlank()) {
            throw new DatoInvalidoException("El titular es obligatorio");
        }
    }
}
