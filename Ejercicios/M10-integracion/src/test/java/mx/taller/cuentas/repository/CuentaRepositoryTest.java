package mx.taller.cuentas.repository;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import mx.taller.cuentas.enums.EstatusCuenta;
import mx.taller.cuentas.model.Cuenta;

@DataJpaTest
class CuentaRepositoryTest {

    private final CuentaRepository cuentaRepository;
    private final TestEntityManager entityManager;

    @Autowired
    CuentaRepositoryTest(CuentaRepository cuentaRepository, TestEntityManager entityManager) {
        this.cuentaRepository = cuentaRepository;
        this.entityManager = entityManager;
    }

    private Cuenta cuentaDeEjemplo(String numero, String titular) {
        return new Cuenta(numero, titular, new BigDecimal("100.00"));
    }

    /** Fuerza el SQL y vacía la memoria de JPA: lo que se lea después viene de la base de datos. */
    private void sincronizarConLaBase() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @DisplayName("guardar asigna el id que genera la base de datos")
    void guardarAsignaId() {
        Cuenta cuenta = cuentaDeEjemplo("1000000001", "Ana López");

        Cuenta guardada = cuentaRepository.save(cuenta);

        assertNotNull(guardada.getId());
    }

    @Test
    @DisplayName("buscar por id devuelve la cuenta con todos sus datos")
    void buscarPorId() {
        Cuenta guardada = cuentaRepository.save(cuentaDeEjemplo("1000000001", "Ana López"));
        sincronizarConLaBase();

        Optional<Cuenta> encontrada = cuentaRepository.findById(guardada.getId());

        assertTrue(encontrada.isPresent());
        Cuenta cuenta = encontrada.get();
        assertAll(
                () -> assertEquals("1000000001", cuenta.getNumero()),
                () -> assertEquals("Ana López", cuenta.getTitular()),
                () -> assertEquals(0, new BigDecimal("100.00").compareTo(cuenta.getSaldo())),
                () -> assertEquals(EstatusCuenta.ACTIVA, cuenta.getEstatus()));
    }

    @Test
    @DisplayName("buscar por número (método derivado) devuelve la cuenta, o vacío si no existe")
    void buscarPorNumero() {
        cuentaRepository.save(cuentaDeEjemplo("1000000001", "Ana López"));
        sincronizarConLaBase();

        assertTrue(cuentaRepository.findByNumero("1000000001").isPresent());
        assertTrue(cuentaRepository.findByNumero("9999999999").isEmpty());
    }

    @Test
    @DisplayName("eliminar por id borra la cuenta de la base de datos")
    void eliminarPorId() {
        Cuenta guardada = cuentaRepository.save(cuentaDeEjemplo("1000000001", "Ana López"));
        sincronizarConLaBase();

        cuentaRepository.deleteById(guardada.getId());
        sincronizarConLaBase();

        assertTrue(cuentaRepository.findById(guardada.getId()).isEmpty());
    }

    @Test
    @DisplayName("buscar por parte del titular ignora mayúsculas (extensión)")
    void buscarPorParteDelTitular() {
        cuentaRepository.save(cuentaDeEjemplo("1000000001", "Ana López"));
        cuentaRepository.save(cuentaDeEjemplo("1000000002", "Bea Ruiz"));
        cuentaRepository.save(cuentaDeEjemplo("1000000003", "Joana Díaz"));
        sincronizarConLaBase();

        List<Cuenta> encontradas = cuentaRepository.findByTitularContainingIgnoreCase("ANA");

        Set<String> numeros = encontradas.stream().map(Cuenta::getNumero).collect(Collectors.toSet());
        assertEquals(Set.of("1000000001", "1000000003"), numeros);
    }

    @Test
    @DisplayName("dos cuentas con el mismo número no caben en la base de datos (extensión)")
    void numeroDuplicadoLoRechazaLaBase() {
        cuentaRepository.save(cuentaDeEjemplo("1000000001", "Ana López"));

        assertThrows(DataIntegrityViolationException.class,
                () -> cuentaRepository.saveAndFlush(cuentaDeEjemplo("1000000001", "Bea Ruiz")));
    }
}
