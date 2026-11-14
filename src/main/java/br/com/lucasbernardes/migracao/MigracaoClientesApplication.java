package br.com.lucasbernardes.migracao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MigracaoClientesApplication {

    public static void main(String[] args) {
        // Propaga o resultado do job como código de saída (0 = sucesso), útil para agendadores.
        System.exit(SpringApplication.exit(SpringApplication.run(MigracaoClientesApplication.class, args)));
    }
}
