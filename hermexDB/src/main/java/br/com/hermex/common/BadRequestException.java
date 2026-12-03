package br.com.hermex.common;

/** Indica uma solicitação bem formada que viola uma regra do domínio. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}
