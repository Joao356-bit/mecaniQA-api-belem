package br.com.mecaniQA.exception;

/**
 * Ordem de servico inexistente (HTTP 404).
 */
public class OrdemServicoNaoEncontradaException extends RecursoNaoEncontradoException {

    public OrdemServicoNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}
