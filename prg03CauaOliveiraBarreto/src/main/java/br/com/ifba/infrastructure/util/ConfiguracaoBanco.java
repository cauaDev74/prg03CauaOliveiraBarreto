package br.com.ifba.infrastructure.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

//Lê as configurações de banco do application.properties (o arquivo padrão do
//Spring Boot), que substituiu a conexão que ficava no persistence.xml.
//
//As chaves são as mesmas do Spring (spring.datasource.*, spring.jpa.*), então o
//arquivo continua valendo quando o projeto passar a usar o Spring Data.
//O application.properties real não é versionado (credenciais): o que vai para o
//repositório é o application.properties.exemplo.
public final class ConfiguracaoBanco {

    private static final String ARQUIVO = "application.properties";
    private static final String PREFIXO_HIBERNATE = "spring.jpa.properties.";

    private static Properties propriedades;

    private ConfiguracaoBanco() {
    }

    public static String url() {
        return obrigatoria("spring.datasource.url");
    }

    public static String usuario() {
        return obrigatoria("spring.datasource.username");
    }

    public static String senha() {
        return obrigatoria("spring.datasource.password");
    }

    //Traduz as chaves do Spring para as que o Hibernate entende. O que for passado
    //aqui tem prioridade sobre o persistence.xml, que ficou só com provider e entidades.
    public static Map<String, Object> propriedadesJpa() {
        Map<String, Object> jpa = new HashMap<>();

        jpa.put("jakarta.persistence.jdbc.url", url());
        jpa.put("jakarta.persistence.jdbc.user", usuario());
        jpa.put("jakarta.persistence.jdbc.password", senha());

        copiarSeExistir("spring.datasource.driver-class-name", "jakarta.persistence.jdbc.driver", jpa);
        copiarSeExistir("spring.jpa.hibernate.ddl-auto", "hibernate.hbm2ddl.auto", jpa);
        copiarSeExistir("spring.jpa.show-sql", "hibernate.show_sql", jpa);

        //spring.jpa.properties.hibernate.format_sql -> hibernate.format_sql (e assim por diante)
        for (String chave : lerArquivo().stringPropertyNames()) {
            if (chave.startsWith(PREFIXO_HIBERNATE)) {
                jpa.put(chave.substring(PREFIXO_HIBERNATE.length()), lerArquivo().getProperty(chave).trim());
            }
        }
        return jpa;
    }

    private static void copiarSeExistir(String chaveSpring, String chaveJpa, Map<String, Object> destino) {
        String valor = lerArquivo().getProperty(chaveSpring);
        if (valor != null && !valor.isBlank()) {
            destino.put(chaveJpa, valor.trim());
        }
    }

    private static String obrigatoria(String chave) {
        String valor = lerArquivo().getProperty(chave);
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Propriedade " + chave + " ausente ou vazia no " + ARQUIVO + ".");
        }
        return valor.trim();
    }

    //O arquivo é lido uma vez só
    private static synchronized Properties lerArquivo() {
        if (propriedades == null) {
            propriedades = carregar();
        }
        return propriedades;
    }

    private static Properties carregar() {
        try (InputStream entrada = ConfiguracaoBanco.class.getClassLoader().getResourceAsStream(ARQUIVO)) {
            if (entrada == null) {
                throw new IllegalStateException(
                        ARQUIVO + " não encontrado. Copie o application.properties.exemplo "
                        + "para src/main/resources/application.properties e preencha a conexão.");
            }
            Properties lidas = new Properties();
            lidas.load(new InputStreamReader(entrada, StandardCharsets.UTF_8));
            return lidas;
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler o " + ARQUIVO, e);
        }
    }
}
