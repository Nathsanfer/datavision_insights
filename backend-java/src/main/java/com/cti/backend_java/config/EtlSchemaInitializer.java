package com.cti.backend_java.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Garante que o schema e as tabelas do ETL existam antes de qualquer consulta em /api/lotes ou /api/insights.
 */
@Component
public class EtlSchemaInitializer implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    public EtlSchemaInitializer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbc.execute("CREATE SCHEMA IF NOT EXISTS etl");
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS etl.upload_lote (
                    id BIGSERIAL PRIMARY KEY,
                    arquivo_nome VARCHAR(255),
                    enviado_em TIMESTAMP,
                    status VARCHAR(20),
                    total_linhas INT,
                    linhas_validas INT,
                    linhas_invalidas INT,
                    linhas_com_aviso INT,
                    mensagem TEXT
                )
                """);
        jdbc.execute("CREATE TABLE IF NOT EXISTS etl.consultor (id BIGSERIAL PRIMARY KEY, nome VARCHAR(120) UNIQUE NOT NULL)");
        jdbc.execute("CREATE TABLE IF NOT EXISTS etl.segmento (id BIGSERIAL PRIMARY KEY, nome VARCHAR(80) UNIQUE NOT NULL)");
        jdbc.execute("CREATE TABLE IF NOT EXISTS etl.servico (id BIGSERIAL PRIMARY KEY, nome VARCHAR(120) UNIQUE NOT NULL)");
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS etl.cliente (
                    id BIGSERIAL PRIMARY KEY,
                    lote_id BIGINT REFERENCES etl.upload_lote(id) ON DELETE CASCADE,
                    codigo_cti VARCHAR(60),
                    nome VARCHAR(255),
                    consultor_id BIGINT REFERENCES etl.consultor(id),
                    segmento_id BIGINT REFERENCES etl.segmento(id),
                    nivel VARCHAR(20),
                    faturamento_anual NUMERIC(18,2),
                    cidade VARCHAR(120),
                    uf VARCHAR(10)
                )
                """);
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS etl.contrato (
                    id BIGSERIAL PRIMARY KEY,
                    cliente_id BIGINT REFERENCES etl.cliente(id) ON DELETE CASCADE,
                    servico_id BIGINT REFERENCES etl.servico(id),
                    data_contratacao DATE
                )
                """);
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS etl.estatistica_lote (
                    lote_id BIGINT PRIMARY KEY REFERENCES etl.upload_lote(id) ON DELETE CASCADE,
                    gerado_em TIMESTAMP,
                    resultado JSONB
                )
                """);
    }
}
