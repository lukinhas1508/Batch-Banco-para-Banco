package br.com.lucasbernardes.migracao.simulacao;

import javax.sql.DataSource;

import br.com.lucasbernardes.migracao.config.DataSourceConfig;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

/**
 * Cria as tabelas (e os dados fictícios da origem) nos bancos H2 em memória.
 * Reaproveita os mesmos scripts SQL que o Docker Compose usa com o PostgreSQL.
 */
@Configuration
@Profile("h2")
class SimulacaoH2Config {

    @Bean
    DataSourceInitializer origemInitializer(@Qualifier(DataSourceConfig.ORIGEM) DataSource origem) {
        return inicializador(origem, "db/origem/01-schema.sql", "db/origem/02-dados.sql");
    }

    @Bean
    DataSourceInitializer destinoInitializer(@Qualifier(DataSourceConfig.DESTINO) DataSource destino) {
        return inicializador(destino, "db/destino/01-schema.sql");
    }

    private static DataSourceInitializer inicializador(DataSource dataSource, String... scripts) {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.setSqlScriptEncoding("UTF-8");
        for (String script : scripts) {
            populator.addScript(new ClassPathResource(script));
        }
        DataSourceInitializer initializer = new DataSourceInitializer();
        initializer.setDataSource(dataSource);
        initializer.setDatabasePopulator(populator);
        return initializer;
    }
}
