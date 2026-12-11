package mx.taller.cuentas_api.repository;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import mx.taller.cuentas_api.model.Cuenta;
import mx.taller.cuentas_api.enums.EstatusCuenta;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class CuentaRepositoryTest {

    private final CuentaRepository repository;
    private final TestEntityManager entityManager;

    @Autowired
    CuentaRepositoryTest(CuentaRepository repository,
                         TestEntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    private Cuenta nuevaCuenta() {
        return new Cuenta("1000000001", "Ana López",
                new BigDecimal("100.00"));
    }

    @Test
    void guardarCuenta() {
        Cuenta guardada = repository.save(nuevaCuenta());
        entityManager.flush();
        assertNotNull(guardada.getId());
    }

    @Test
    void buscarPorId() {
        Cuenta guardada = repository.save(nuevaCuenta());
        Long id = guardada.getId();

        entityManager.flush();
        entityManager.clear();

        Cuenta encontrada = repository.findById(id).orElseThrow();

        assertAll(
            () -> assertEquals("1000000001", encontrada.getNumero()),
            () -> assertEquals("Ana López", encontrada.getTitular()),
            () -> assertEquals(new BigDecimal("100.00"), encontrada.getSaldo()),
            () -> assertEquals(EstatusCuenta.ACTIVA, encontrada.getEstatus())
        );
    }

    @Test
    void buscarPorNumero() {
        repository.save(nuevaCuenta());

        entityManager.flush();
        entityManager.clear();

        assertTrue(repository.findByNumero("1000000001").isPresent());
        assertTrue(repository.findByNumero("9999999999").isEmpty());
    }

    @Test
    void eliminarCuenta() {
        Cuenta guardada = repository.save(nuevaCuenta());
        Long id = guardada.getId();

        repository.deleteById(id);

        entityManager.flush();
        entityManager.clear();

        assertTrue(repository.findById(id).isEmpty());
    }
}
