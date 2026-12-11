package mx.taller.cuentas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import mx.taller.cuentas.model.Cuenta;

/**
 * Desde el módulo 9, Spring Data crea la implementación. Los métodos save, findById,
 * findAll y deleteById ya vienen en JpaRepository; aquí solo se agrega lo propio.
 */
public interface CuentaRepository extends JpaRepository<Cuenta, Long> {

    Optional<Cuenta> findByNumero(String numero);

    List<Cuenta> findByTitularContainingIgnoreCase(String texto);
}
