package br.com.lucasbernardes.migracao.job;

/** Registro da origem com dado vazio ou inválido. */
public class RegistroInvalidoException extends RuntimeException {

    RegistroInvalidoException(String mensagem) {
        super(mensagem);
    }
}
