package br.com.lucasbernardes.migracao.cliente;

import java.time.LocalDate;

/** Linha da tabela {@code clientes}, igual nos bancos de origem e de destino. */
public record Cliente(
        Long id,
        String nome,
        String email,
        String telefone,
        LocalDate dataNascimento,
        String cidade,
        String estado) {
}
