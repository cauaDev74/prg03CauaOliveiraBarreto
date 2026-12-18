package br.com.ifba;

import br.com.ifba.prg03cauaoliveirabarreto.view.LoginView;
import java.awt.EventQueue;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Classe de entrada: sobe o contêiner do Spring e pede a tela inicial.
 * Nenhum {@code new} de repositório, Service ou Controller: o Spring lê os construtores,
 * descobre quem precisa de quem e monta tudo antes da primeira tela abrir.
 */
@SpringBootApplication
public class Prg03CauaOliveiraBarretoApplication {

    public static void main(String[] args) {
        //Não há mais FlywayUtil nem JPAUtil: ao subir, o Spring Boot roda as migrations
        //do Flyway e só depois cria o EntityManagerFactory (que valida o schema).

        //headless(false): é uma aplicação desktop, o Spring precisa saber que haverá interface gráfica
        ConfigurableApplicationContext context =
                new SpringApplicationBuilder(Prg03CauaOliveiraBarretoApplication.class)
                        .headless(false)
                        .run(args);

        //A tela vem pronta do contêiner, com controller, service e repositório já dentro
        LoginView login = context.getBean(LoginView.class);
        EventQueue.invokeLater(() -> login.setVisible(true));
    }
}
