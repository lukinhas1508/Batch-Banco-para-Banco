package br.com.lucasbernardes.migracao.simulacao;

import java.util.List;
import java.util.Map;

import br.com.lucasbernardes.migracao.config.DataSourceConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Como os bancos H2 somem ao fim da execução, mostra no log o resultado da migração
 * logo depois que o job termina.
 */
@Component
@Profile("h2")
@Order(1) // o runner que dispara o job do Spring Batch tem ordem 0
class ResumoSimulacaoRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ResumoSimulacaoRunner.class);
    private static final String CONTAR_CLIENTES = "SELECT COUNT(*) FROM clientes";
    private static final String AMOSTRA_DO_DESTINO =
            "SELECT id, nome, cidade, estado, migrado_em FROM clientes ORDER BY id LIMIT 5";

    private final JdbcTemplate origem;
    private final JdbcTemplate destino;

    ResumoSimulacaoRunner(@Qualifier(DataSourceConfig.ORIGEM) JdbcTemplate origem,
                          @Qualifier(DataSourceConfig.DESTINO) JdbcTemplate destino) {
        this.origem = origem;
        this.destino = destino;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("=== Resumo da simulação (H2) ===");
        log.info("Clientes na origem: {}", origem.queryForObject(CONTAR_CLIENTES, Long.class));
        log.info("Clientes no destino: {}", destino.queryForObject(CONTAR_CLIENTES, Long.class));

        List<Map<String, Object>> amostra = destino.queryForList(AMOSTRA_DO_DESTINO);
        amostra.forEach(cliente -> log.info("Destino -> {}", cliente));
    }
}
