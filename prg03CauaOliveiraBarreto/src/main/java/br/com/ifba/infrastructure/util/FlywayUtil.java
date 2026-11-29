package br.com.ifba.infrastructure.util;

import java.io.InputStream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.flywaydb.core.Flyway;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

//Aplica as migrations pendentes (src/main/resources/db/migration) antes de
//qualquer tela abrir e antes do Hibernate validar o schema.
//
//A conexão é lida do próprio persistence.xml (o que fica no .gitignore), então
//as credenciais continuam em um único lugar e fora do repositório.
public class FlywayUtil {

    //Rodar de novo é seguro (o Flyway ignora o que já foi aplicado), mas não
    //há motivo para abrir duas conexões na mesma execução.
    private static boolean jaExecutou = false;

    public static synchronized void migrar() {
        if (jaExecutou) {
            return;
        }

        String url = lerPropriedade("jakarta.persistence.jdbc.url");
        String usuario = lerPropriedade("jakarta.persistence.jdbc.user");
        String senha = lerPropriedade("jakarta.persistence.jdbc.password");

        //1º: aplica as migrations pendentes (db/migration é o padrão do Flyway)
        Flyway flyway = Flyway.configure()
                .dataSource(url, usuario, senha)
                .load();

        flyway.migrate();
        jaExecutou = true;
    }

    //Lê uma <property> do persistence.xml que está no classpath
    private static String lerPropriedade(String nome) {
        try (InputStream entrada = FlywayUtil.class.getClassLoader()
                .getResourceAsStream("META-INF/persistence.xml")) {

            if (entrada == null) {
                throw new IllegalStateException(
                        "META-INF/persistence.xml não encontrado. Copie o persistence.xml.exemplo "
                        + "para src/main/resources/META-INF/persistence.xml e preencha a conexão.");
            }

            Document documento = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder().parse(entrada);
            NodeList propriedades = documento.getElementsByTagName("property");

            for (int i = 0; i < propriedades.getLength(); i++) {
                Element propriedade = (Element) propriedades.item(i);
                if (nome.equals(propriedade.getAttribute("name"))) {
                    return propriedade.getAttribute("value");
                }
            }
            throw new IllegalStateException("Propriedade " + nome + " ausente no persistence.xml");

        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Não foi possível ler o persistence.xml", e);
        }
    }
}
