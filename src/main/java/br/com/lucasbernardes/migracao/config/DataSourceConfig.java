package br.com.lucasbernardes.migracao.config;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Declara as conexões com os dois bancos.
 *
 * <p>O banco de destino é o {@link Primary}: é nele que o Spring Batch grava suas
 * tabelas de controle e é sobre ele que as transações dos steps são abertas.
 * O banco de origem é usado somente para leitura.
 */
@Configuration
public class DataSourceConfig {

    public static final String ORIGEM = "origem";
    public static final String DESTINO = "destino";

    @Bean
    @Qualifier(ORIGEM)
    @ConfigurationProperties("migracao.datasource.origem")
    DataSourceProperties origemDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    @Qualifier(DESTINO)
    @ConfigurationProperties("migracao.datasource.destino")
    DataSourceProperties destinoDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Qualifier(ORIGEM)
    DataSource origemDataSource(@Qualifier(ORIGEM) DataSourceProperties properties) {
        HikariDataSource dataSource = criarDataSource(properties, "pool-origem");
        dataSource.setReadOnly(true);
        return dataSource;
    }

    @Bean
    @Primary
    @Qualifier(DESTINO)
    DataSource destinoDataSource(@Qualifier(DESTINO) DataSourceProperties properties) {
        return criarDataSource(properties, "pool-destino");
    }

    @Bean
    @Qualifier(ORIGEM)
    JdbcTemplate origemJdbcTemplate(@Qualifier(ORIGEM) DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    @Primary
    @Qualifier(DESTINO)
    JdbcTemplate destinoJdbcTemplate(@Qualifier(DESTINO) DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    private static HikariDataSource criarDataSource(DataSourceProperties properties, String nomeDoPool) {
        HikariDataSource dataSource = properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
        dataSource.setPoolName(nomeDoPool);
        return dataSource;
    }
}
