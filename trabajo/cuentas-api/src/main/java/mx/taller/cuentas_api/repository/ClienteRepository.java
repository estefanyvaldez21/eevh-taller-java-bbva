package mx.taller.cuentas_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import mx.taller.cuentas_api.model.Cliente;

public interface ClienteRepository
        extends JpaRepository<Cliente, Long> {

    boolean existsByCorreo(String correo);
}
