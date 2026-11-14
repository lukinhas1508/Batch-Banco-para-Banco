package br.com.lucasbernardes.migracao.job;

import br.com.lucasbernardes.migracao.config.DataSourceConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Esvazia a tabela de destino: por ser carga full, cada execução substitui todo o conteúdo anterior. */
@Component
class LimparDestinoTasklet implements Tasklet {

    private static final Logger log = LoggerFactory.getLogger(LimparDestinoTasklet.class);

    private final JdbcTemplate destino;

    LimparDestinoTasklet(@Qualifier(DataSourceConfig.DESTINO) JdbcTemplate destino) {
        this.destino = destino;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        destino.execute("TRUNCATE TABLE clientes");
        log.info("Tabela de destino esvaziada para receber a carga full");
        return RepeatStatus.FINISHED;
    }
}
