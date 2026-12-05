package br.com.mecaniQA.exception;

/**
 * Base das excecoes de recurso inexistente (HTTP 404).
 */
public abstract class RecursoNaoEncontradoException extends RuntimeException {

    protected RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
