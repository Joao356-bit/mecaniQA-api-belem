package br.com.mecaniQA.exception;

/**
 * Dados que violam uma regra de negocio (HTTP 400).
 */
public class DadosInvalidosException extends RuntimeException {

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}
