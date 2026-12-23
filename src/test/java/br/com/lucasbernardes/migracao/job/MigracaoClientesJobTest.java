package br.com.lucasbernardes.migracao.job;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import br.com.lucasbernardes.migracao.config.DataSourceConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@SpringBatchTest
@ActiveProfiles("test")
class MigracaoClientesJobTest {

    private static final String CLIENTES_ORDENADOS =
            "SELECT id, nome, email, telefone, data_nascimento, cidade, estado FROM clientes ORDER BY id";

    @Autowired
    private JobLauncherTestUtils jobLauncher;

    @Autowired
    @Qualifier(DataSourceConfig.ORIGEM)
    private JdbcTemplate origem;

    @Autowired
    @Qualifier(DataSourceConfig.DESTINO)
    private JdbcTemplate destino;

    @BeforeEach
    void recriarTabelas() {
        recriarTabela(origem, "db/origem/01-schema.sql", "db/origem/02-dados.sql");
        recriarTabela(destino, "db/destino/01-schema.sql");
    }

    @Test
    void deveCopiarTodosOsClientesDaOrigemParaODestino() throws Exception {
        JobExecution execucao = jobLauncher.launchJob();

        assertThat(execucao.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        List<Map<String, Object>> clientesDaOrigem = origem.queryForList(CLIENTES_ORDENADOS);
        assertThat(clientesDaOrigem).hasSize(50);
        assertThat(destino.queryForList(CLIENTES_ORDENADOS)).isEqualTo(clientesDaOrigem);
    }

    @Test
    void deveSubstituirOConteudoAnteriorDoDestino() throws Exception {
        destino.update("""
                INSERT INTO clientes (id, nome, email, telefone, data_nascimento, cidade, estado)
                VALUES (999, 'Registro Antigo', 'antigo@exemplo.com', '(11) 90000-0000', '1990-01-01', 'São Paulo', 'SP')
                """);

        JobExecution execucao = jobLauncher.launchJob();

        assertThat(execucao.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(destino.queryForList(CLIENTES_ORDENADOS)).isEqualTo(origem.queryForList(CLIENTES_ORDENADOS));
    }

    @Test
    void deveManterODestinoIdenticoAOrigemAoExecutarDuasVezes() throws Exception {
        jobLauncher.launchJob();
        JobExecution segundaExecucao = jobLauncher.launchJob();

        assertThat(segundaExecucao.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(destino.queryForList(CLIENTES_ORDENADOS)).isEqualTo(origem.queryForList(CLIENTES_ORDENADOS));
    }

    @Test
    void deveFalharQuandoHouverCampoVazio() throws Exception {
        verificarFalha("UPDATE clientes SET nome = '   ' WHERE id = 5");
    }

    @Test
    void deveFalharQuandoONomeTiverNumero() throws Exception {
        verificarFalha("UPDATE clientes SET nome = 'Maria 2' WHERE id = 5");
    }

    @Test
    void deveFalharQuandoOTelefoneTiverLetra() throws Exception {
        verificarFalha("UPDATE clientes SET telefone = '(11) 9ABCD-0000' WHERE id = 5");
    }

    @Test
    void deveFalharQuandoAIdadePassarDe120Anos() throws Exception {
        verificarFalha("UPDATE clientes SET data_nascimento = '1800-01-01' WHERE id = 5");
    }

    private void verificarFalha(String sqlQueInvalidaUmCliente) throws Exception {
        origem.update(sqlQueInvalidaUmCliente);

        JobExecution execucao = jobLauncher.launchJob();

        assertThat(execucao.getStatus()).isEqualTo(BatchStatus.FAILED);
    }

    private static void recriarTabela(JdbcTemplate banco, String... scripts) {
        banco.execute("DROP TABLE IF EXISTS clientes");
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.setSqlScriptEncoding("UTF-8");
        for (String script : scripts) {
            populator.addScript(new ClassPathResource(script));
        }
        populator.execute(banco.getDataSource());
    }
}
