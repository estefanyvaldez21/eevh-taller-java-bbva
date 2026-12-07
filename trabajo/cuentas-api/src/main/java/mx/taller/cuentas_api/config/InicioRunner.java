
package mx.taller.cuentas_api.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class InicioRunner implements CommandLineRunner {

    @Override
    public void run(String... args) {
        log.info("cuentas-api iniciada");
    }
}
