package br.com.lucasbernardes.migracao.simulacao;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.lucasbernardes.migracao.config.DataSourceConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** Garante que o perfil "h2" migra os dados sozinho, apenas ao iniciar a aplicação. */
@SpringBootTest
@ActiveProfiles("h2")
class SimulacaoH2Test {

    private static final String CONTAR_CLIENTES = "SELECT COUNT(*) FROM clientes";

    @Autowired
    @Qualifier(DataSourceConfig.ORIGEM)
    private JdbcTemplate origem;

    @Autowired
    @Qualifier(DataSourceConfig.DESTINO)
    private JdbcTemplate destino;

    @Test
    void deveMigrarTodosOsClientesAoSubirComOPerfilH2() {
        Long totalOrigem = origem.queryForObject(CONTAR_CLIENTES, Long.class);
        Long totalDestino = destino.queryForObject(CONTAR_CLIENTES, Long.class);

        assertThat(totalOrigem).isEqualTo(50);
        assertThat(totalDestino).isEqualTo(totalOrigem);
    }
}
