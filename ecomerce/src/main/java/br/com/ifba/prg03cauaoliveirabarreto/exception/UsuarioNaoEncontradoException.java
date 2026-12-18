package br.com.ifba.prg03cauaoliveirabarreto.exception;

//Lançada quando um usuário é procurado e não existe.
//Estende RuntimeException (não verificada): o compilador não obriga a tratar,
//mas, se ninguém capturar, o programa para e o erro não passa em silêncio.
//O nome da classe já conta o que aconteceu.
public class UsuarioNaoEncontradoException extends RuntimeException {

    //Recebe o dado que explica o problema (o login procurado) e monta a mensagem
    public UsuarioNaoEncontradoException(String login) {
        super("Usuário não encontrado: " + login);
    }
}
