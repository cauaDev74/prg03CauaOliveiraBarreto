package br.com.ifba.infrastructure.exception;

//Lançada pelos DAOs quando uma operação de persistência falha.
//Estende RuntimeException (não verificada), como as demais exceções do domínio:
//a tela decide se captura para avisar o usuário; se ninguém capturar, o erro
//não passa em silêncio. A causa original (erro do banco/Hibernate) vai junto.
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensagem) {
        super(mensagem);
    }

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
