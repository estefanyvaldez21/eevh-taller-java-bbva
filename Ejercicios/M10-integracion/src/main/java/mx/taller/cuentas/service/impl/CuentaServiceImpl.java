package mx.taller.cuentas.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import mx.taller.cuentas.exception.CuentaConSaldoException;
import mx.taller.cuentas.exception.CuentaNoEncontradaException;
import mx.taller.cuentas.model.Cuenta;
import mx.taller.cuentas.repository.CuentaRepository;
import mx.taller.cuentas.service.CuentaService;
import mx.taller.cuentas.service.NumeroCuentaService;

@Service
public class CuentaServiceImpl implements CuentaService {

    private final CuentaRepository cuentaRepository;
    private final NumeroCuentaService numeroCuentaService;

    public CuentaServiceImpl(CuentaRepository cuentaRepository, NumeroCuentaService numeroCuentaService) {
        this.cuentaRepository = cuentaRepository;
        this.numeroCuentaService = numeroCuentaService;
    }

    @Override
    public Cuenta abrir(String titular, BigDecimal saldoInicial) {
        Cuenta cuenta = new Cuenta(numeroCuentaService.siguiente(), titular, saldoInicial);
        return cuentaRepository.save(cuenta);
    }

    @Override
    public Cuenta consultar(Long id) {
        return cuentaRepository.findById(id)
                .orElseThrow(() -> new CuentaNoEncontradaException(id));
    }

    @Override
    public List<Cuenta> listar() {
        return cuentaRepository.findAll();
    }

    @Override
    public Cuenta actualizarTitular(Long id, String titular) {
        Cuenta cuenta = consultar(id);
        cuenta.actualizarTitular(titular);
        return cuentaRepository.save(cuenta);
    }

    @Override
    public void cerrar(Long id) {
        Cuenta cuenta = consultar(id);
        if (cuenta.getSaldo().compareTo(BigDecimal.ZERO) > 0) {
            throw new CuentaConSaldoException("No se puede cerrar la cuenta " + cuenta.getNumero() + ": tiene saldo");
        }
        cuentaRepository.deleteById(id);
    }
}
