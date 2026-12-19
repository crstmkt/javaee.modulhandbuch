package de.javaee.modulhandbuch.backend;

import static org.assertj.core.api.Assertions.assertThat;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BackendApplicationTests {

    @Autowired
    Flyway flyway;

    @Test
    void contextLoads() {
    }

    @Test
    void baselineMigrationIstAusgefuehrt() {
        assertThat(flyway.info().applied())
                .anySatisfy(m -> assertThat(m.getVersion().getVersion()).isEqualTo("1"));
    }

}
