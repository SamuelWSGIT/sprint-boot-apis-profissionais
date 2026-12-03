package br.com.hermex.common;

/** Indica que o recurso solicitado não existe ou não pertence ao usuário autenticado. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}
