package br.com.ifba.infrastructure.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

//EntityManager de mentira para testar os DAOs sem banco (e sem biblioteca de mock).
//Registra o que foi chamado e pode ser configurado para falhar numa operação.
class EntityManagerFalso {

    //Nomes dos métodos chamados no EntityManager e na transação, em ordem
    final List<String> chamadas = new ArrayList<>();

    //O que find() devolve (null simula "não existe")
    Object resultadoDoFind;

    //O que getResultList() devolve nas consultas
    List<?> resultadoDaConsulta = new ArrayList<>();

    //Se preenchido, esta operação do EntityManager lança erro (ex.: "persist")
    String falharEm;

    //Se verdadeiro, o commit lança erro (simula, por exemplo, CPF duplicado no banco)
    boolean falharNoCommit;

    private boolean transacaoAtiva = false;

    private final EntityTransaction transacao = (EntityTransaction) Proxy.newProxyInstance(
            EntityTransaction.class.getClassLoader(),
            new Class<?>[]{EntityTransaction.class},
            (proxy, metodo, args) -> {
                String nome = metodo.getName();
                chamadas.add("tx." + nome);
                switch (nome) {
                    case "begin":
                        transacaoAtiva = true;
                        return null;
                    case "commit":
                        if (falharNoCommit) {
                            //a transação continua ativa, como no Hibernate: o DAO precisa dar rollback
                            throw new RuntimeException("falha simulada no commit");
                        }
                        transacaoAtiva = false;
                        return null;
                    case "rollback":
                        transacaoAtiva = false;
                        return null;
                    case "isActive":
                        return transacaoAtiva;
                    default:
                        return valorPadrao(metodo.getReturnType());
                }
            });

    @SuppressWarnings("unchecked")
    private final TypedQuery<Object> consulta = (TypedQuery<Object>) Proxy.newProxyInstance(
            TypedQuery.class.getClassLoader(),
            new Class<?>[]{TypedQuery.class},
            (proxy, metodo, args) -> {
                chamadas.add("query." + metodo.getName());
                switch (metodo.getName()) {
                    case "setParameter":
                    case "setMaxResults":
                        return proxy; //permite encadear .setParameter(...).getResultList()
                    case "getResultList":
                        return resultadoDaConsulta;
                    default:
                        return valorPadrao(metodo.getReturnType());
                }
            });

    //Declarado por último: usa a transação e a consulta acima
    final EntityManager em = (EntityManager) Proxy.newProxyInstance(
            EntityManager.class.getClassLoader(),
            new Class<?>[]{EntityManager.class},
            (proxy, metodo, args) -> {
                String nome = metodo.getName();
                chamadas.add(nome);
                if (nome.equals(falharEm)) {
                    throw new RuntimeException("falha simulada em " + nome);
                }
                switch (nome) {
                    case "getTransaction":
                        return transacao;
                    case "find":
                        return resultadoDoFind;
                    case "merge":
                        return args[0];
                    case "createQuery":
                        return consulta;
                    default:
                        return valorPadrao(metodo.getReturnType());
                }
            });

    boolean chamou(String nome) {
        return chamadas.contains(nome);
    }

    private static Object valorPadrao(Class<?> tipo) {
        if (tipo == boolean.class) return false;
        if (tipo == int.class) return 0;
        if (tipo == long.class) return 0L;
        return null;
    }
}
