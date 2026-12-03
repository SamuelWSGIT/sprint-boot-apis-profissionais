package br.com.hermex.common;

/** Resposta uniforme para credenciais inválidas sem revelar qual campo falhou. */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message){super(message);}
}
