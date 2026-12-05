package br.com.mecaniQA.exception;

/**
 * Pedido de pecas inexistente (HTTP 404).
 */
public class PedidoPecasNaoEncontradoException extends RecursoNaoEncontradoException {

    public PedidoPecasNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
