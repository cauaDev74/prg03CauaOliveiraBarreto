package br.com.ifba.infrastructure.exception;

/**
 * Lançada pelo Service quando uma regra de negócio é violada
 * (ex.: login repetido, senha curta). A View captura e mostra a mensagem.
 * Não verificada: o compilador não obriga a tratar, mas ninguém passa por ela em silêncio.
 */
public class NegocioException extends RuntimeException {

    public NegocioException(String mensagem) {
        super(mensagem);
    }
}
