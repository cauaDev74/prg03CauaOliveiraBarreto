package br.com.ifba.infrastructure.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

//Centraliza a criação do EntityManagerFactory (o "restaurante" da aula):
//é caro de montar, então é criado uma única vez, quando a aplicação sobe.
//Nenhuma tela deve criar a fábrica por conta própria.
public class JPAUtil {

    //O nome é o mesmo definido no persistence.xml
    private static final EntityManagerFactory FACTORY =
            Persistence.createEntityManagerFactory("prg03PU");

    //Cada chamada devolve um EntityManager novo (o "garçom"), para ser
    //fechado por quem usou (finally).
    public static EntityManager getEntityManager() {
        return FACTORY.createEntityManager();
    }
}