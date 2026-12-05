package br.com.mecaniQA.exception;

/**
 * Peca inexistente (HTTP 404).
 */
public class PecaNaoEncontradaException extends RecursoNaoEncontradoException {

    public PecaNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}
