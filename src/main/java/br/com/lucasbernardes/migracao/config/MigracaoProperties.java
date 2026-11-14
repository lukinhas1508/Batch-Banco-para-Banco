package br.com.lucasbernardes.migracao.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * @param tamanhoChunk quantidade de registros lidos e gravados por transação
 */
@ConfigurationProperties("migracao")
public record MigracaoProperties(@DefaultValue("100") int tamanhoChunk) {

    public MigracaoProperties {
        if (tamanhoChunk <= 0) {
            throw new IllegalArgumentException("migracao.tamanho-chunk deve ser maior que zero");
        }
    }
}
