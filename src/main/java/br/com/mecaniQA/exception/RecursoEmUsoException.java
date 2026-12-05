package br.com.mecaniQA.exception;

/**
 * Exclusao bloqueada porque o registro esta vinculado a outro (HTTP 409).
 */
public class RecursoEmUsoException extends RuntimeException {

    public RecursoEmUsoException(String mensagem) {
        super(mensagem);
    }
}
