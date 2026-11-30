package br.com.ifba.infrastructure.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

//Centraliza a criação do EntityManagerFactory (o "restaurante" da aula):
//é caro de montar, então é criado uma única vez, quando a aplicação sobe.
//Nenhuma tela deve criar a fábrica por conta própria.
public class JPAUtil {

    //O nome é o mesmo definido no persistence.xml
    private static final EntityManagerFactory FACTORY;

    //Com hbm2ddl.auto=validate o Hibernate confere o schema assim que a fábrica
    //nasce, então as migrations precisam ter rodado antes. A classe de entrada já
    //chama o Flyway; aqui garante a ordem mesmo quando uma tela é executada direto
    //(o Flyway ignora o que já foi aplicado, então chamar de novo é seguro).
    //
    //A conexão e as opções do Hibernate vêm do application.properties; o
    //persistence.xml ficou só com o provider e as entidades.
    static {
        FlywayUtil.migrar();
        FACTORY = Persistence.createEntityManagerFactory("prg03PU", ConfiguracaoBanco.propriedadesJpa());
    }

    //Cada chamada devolve um EntityManager novo (o "garçom"), para ser
    //fechado por quem usou (finally).
    public static EntityManager getEntityManager() {
        return FACTORY.createEntityManager();
    }
}