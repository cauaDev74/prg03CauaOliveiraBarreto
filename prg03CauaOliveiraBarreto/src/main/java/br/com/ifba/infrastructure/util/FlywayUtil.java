package br.com.ifba.infrastructure.util;

import org.flywaydb.core.Flyway;

//Aplica as migrations pendentes (src/main/resources/db/migration) antes de
//qualquer tela abrir e antes do Hibernate validar o schema.
//
//A conexão vem do application.properties (ConfiguracaoBanco), o mesmo arquivo
//que o JPAUtil usa, então as credenciais ficam em um único lugar e fora do repositório.
public class FlywayUtil {

    //Rodar de novo é seguro (o Flyway ignora o que já foi aplicado), mas não
    //há motivo para abrir duas conexões na mesma execução.
    private static boolean jaExecutou = false;

    public static synchronized void migrar() {
        if (jaExecutou) {
            return;
        }

        //aplica as migrations pendentes (db/migration é o padrão do Flyway)
        Flyway flyway = Flyway.configure()
                .dataSource(ConfiguracaoBanco.url(), ConfiguracaoBanco.usuario(), ConfiguracaoBanco.senha())
                .load();

        flyway.migrate();
        jaExecutou = true;
    }
}
