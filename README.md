# Batch Banco para Banco

[![CI](https://github.com/lukinhas1508/Batch-Banco-para-Banco/actions/workflows/ci.yml/badge.svg)](https://github.com/lukinhas1508/Batch-Banco-para-Banco/actions/workflows/ci.yml)

Job **Spring Batch** que faz a **carga full** da tabela `clientes` de um banco de dados de origem para um banco de dados de destino. A cada execução, o destino é esvaziado e recebe uma cópia completa da origem.

## Tecnologias

- Java 21
- Spring Boot 3.5 / Spring Batch 5
- PostgreSQL 17 (dois bancos, via Docker Compose)
- H2 (simulação e testes) + JUnit 5
- Maven

## Como o job funciona

```
migracaoClientesJob
 ├─ 1. limparDestinoStep     TRUNCATE na tabela de destino
 ├─ 2. migrarClientesStep    lê da origem, valida e grava no destino, em chunks
 └─ 3. validarMigracaoStep   compara a quantidade de registros dos dois bancos
```

| Step | Tipo | O que faz |
|------|------|-----------|
| `limparDestinoStep` | Tasklet | Esvazia `clientes` no destino para a carga full não gerar duplicidade. |
| `migrarClientesStep` | Chunk | `JdbcCursorItemReader` lê a origem em streaming e `JdbcBatchItemWriter` insere em lote no destino (100 registros por transação, configurável). |
| `validarMigracaoStep` | Tasklet | Se a contagem da origem e do destino divergir, o job termina como `FAILED`. |

As tabelas de controle do Spring Batch (`BATCH_*`) são criadas automaticamente no banco de destino. O banco de origem é acessado somente para leitura.

### Validação dos dados

O `ValidarClienteProcessor` rejeita registros com:

- algum campo nulo, vazio ou só com espaços;
- número no nome;
- letra no telefone;
- idade acima de 120 anos ou data de nascimento no futuro.

 No primeiro registro inválido, o job termina como `FAILED`. Os chunks já confirmados permanecem no destino até a próxima execução, que o esvazia.

## Modelo de dados

Tabela `clientes` (igual nos dois bancos; o destino tem a coluna extra `migrado_em`):

| Coluna | Tipo | Exemplo |
|--------|------|---------|
| `id` | `BIGINT` (PK) | `1` |
| `nome` | `VARCHAR(120)` | `Diego Ferreira Barbosa` |
| `email` | `VARCHAR(160)` | `diego.barbosa1@exemplo.com` |
| `telefone` | `VARCHAR(20)` | `(48) 94658-7891` |
| `data_nascimento` | `DATE` | `1969-03-17` |
| `cidade` | `VARCHAR(80)` | `Florianópolis` |
| `estado` | `CHAR(2)` | `SC` |
| `migrado_em` *(só no destino)* | `TIMESTAMP` | preenchido pelo banco |

A origem já sobe com **50 clientes fictícios** (`src/main/resources/db/origem/02-dados.sql`).

## Como executar

Pré-requisitos: Java 21, Maven e Docker.

```bash
# 1. Crie o arquivo de variáveis de ambiente e defina as senhas
cp .env.example .env

# 2. Suba os dois bancos (as tabelas e os dados da origem são criados sozinhos)
docker compose up -d

# 3. Execute a migração
mvn spring-boot:run
```

Conferindo o resultado:

```bash
docker exec -it banco-destino psql -U destino_user -d destino -c "SELECT COUNT(*) FROM clientes;"
docker exec -it banco-destino psql -U destino_user -d destino -c "SELECT * FROM clientes LIMIT 5;"
```

Para recomeçar do zero (apaga os volumes dos bancos): `docker compose down -v`.

## Simulação com H2 (sem Docker)

Para ver a migração funcionando sem instalar nada além de Java e Maven, use o perfil `h2`. Ele cria dois bancos **H2 em memória** (origem com os 50 clientes fictícios e destino vazio), executa o job completo e mostra no log a contagem e uma amostra do destino:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Os bancos H2 existem só durante a execução e usam os mesmos scripts SQL do PostgreSQL. Não é necessário criar o `.env`.

## Configuração

| Variável | Descrição |
|----------|-----------|
| `DB_ORIGEM_URL` / `DB_ORIGEM_USER` / `DB_ORIGEM_PASSWORD` | Conexão com o banco de origem |
| `DB_DESTINO_URL` / `DB_DESTINO_USER` / `DB_DESTINO_PASSWORD` | Conexão com o banco de destino |
| `MIGRACAO_TAMANHOCHUNK` | Registros por transação (padrão: `100`) |

As credenciais ficam apenas no `.env`, que está no `.gitignore`. Nenhuma senha é versionada.

## Testes

```bash
mvn test
```

Os testes de integração sobem dois bancos H2 em memória, executam o job completo e verificam que:

- todos os clientes da origem chegam idênticos ao destino;
- um registro vazio ou inválido faz o job falhar;
- registros antigos do destino são substituídos;
- executar o job duas vezes não duplica dados.

## Estrutura do projeto

```
src/main/java/br/com/lucasbernardes/migracao
├── MigracaoClientesApplication.java   ponto de entrada
├── cliente/Cliente.java               registro migrado
├── config/DataSourceConfig.java       conexões de origem e destino
├── config/MigracaoProperties.java     configurações do job
├── simulacao/                         perfil "h2": bancos em memória e resumo no log
└── job/
    ├── MigracaoClientesJobConfig.java job, steps, reader e writer
    ├── ValidarClienteProcessor.java   rejeita registros com dados vazios
    ├── RegistroInvalidoException.java
    ├── LimparDestinoTasklet.java
    └── ValidarMigracaoTasklet.java
src/main/resources/db                  scripts SQL dos dois bancos
```
