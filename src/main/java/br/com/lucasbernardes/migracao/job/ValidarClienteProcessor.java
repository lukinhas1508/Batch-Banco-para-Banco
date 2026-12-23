package br.com.lucasbernardes.migracao.job;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import br.com.lucasbernardes.migracao.cliente.Cliente;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

/**
 * Rejeita clientes com dados vazios (nulo, texto vazio ou só espaços) ou inválidos:
 * nome com número, telefone com letra, idade acima de 120 anos ou nascimento no futuro.
 */
@Component
class ValidarClienteProcessor implements ItemProcessor<Cliente, Cliente> {

    private static final int IDADE_MAXIMA = 120;
    private static final Pattern NUMERO = Pattern.compile("\\p{N}");
    private static final Pattern LETRA = Pattern.compile("\\p{L}");

    @Override
    public Cliente process(Cliente cliente) {
        List<String> camposVazios = new ArrayList<>();
        verificar(camposVazios, "id", cliente.id());
        verificar(camposVazios, "nome", cliente.nome());
        verificar(camposVazios, "email", cliente.email());
        verificar(camposVazios, "telefone", cliente.telefone());
        verificar(camposVazios, "data_nascimento", cliente.dataNascimento());
        verificar(camposVazios, "cidade", cliente.cidade());
        verificar(camposVazios, "estado", cliente.estado());

        rejeitarSeHouver(cliente, "campos vazios", camposVazios);
        rejeitarSeHouver(cliente, "dados inválidos", validarConteudo(cliente));
        return cliente;
    }

    /** Só é chamado depois de garantir que nenhum campo está vazio. */
    private static List<String> validarConteudo(Cliente cliente) {
        List<String> erros = new ArrayList<>();
        if (NUMERO.matcher(cliente.nome()).find()) {
            erros.add("nome contém número");
        }
        if (LETRA.matcher(cliente.telefone()).find()) {
            erros.add("telefone contém letra");
        }
        LocalDate hoje = LocalDate.now();
        if (cliente.dataNascimento().isAfter(hoje)) {
            erros.add("data_nascimento no futuro");
        } else if (Period.between(cliente.dataNascimento(), hoje).getYears() > IDADE_MAXIMA) {
            erros.add("idade acima de %d anos".formatted(IDADE_MAXIMA));
        }
        return erros;
    }

    private static void rejeitarSeHouver(Cliente cliente, String problema, List<String> detalhes) {
        if (!detalhes.isEmpty()) {
            // Só o id e a descrição do problema: dados pessoais não vão para o log.
            throw new RegistroInvalidoException(
                    "Cliente id=%s com %s: %s".formatted(cliente.id(), problema, String.join(", ", detalhes)));
        }
    }

    private static void verificar(List<String> camposVazios, String campo, Object valor) {
        if (valor == null || (valor instanceof String texto && texto.isBlank())) {
            camposVazios.add(campo);
        }
    }
}
