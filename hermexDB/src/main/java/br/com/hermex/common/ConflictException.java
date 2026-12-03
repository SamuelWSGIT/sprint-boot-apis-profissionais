package br.com.hermex.common;

/** Indica uma colisão de negócio, como e-mail duplicado ou veículo ocupado. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}
