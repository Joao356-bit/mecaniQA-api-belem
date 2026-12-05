package br.com.mecaniQA.exception;

/**
 * Servico inexistente (HTTP 404).
 */
public class ServicoNaoEncontradoException extends RecursoNaoEncontradoException {

    public ServicoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
