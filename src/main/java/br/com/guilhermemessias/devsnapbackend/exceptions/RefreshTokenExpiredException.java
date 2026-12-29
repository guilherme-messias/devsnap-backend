package br.com.guilhermemessias.devsnapbackend.exceptions;

public class RefreshTokenExpiredException extends RuntimeException {
    public RefreshTokenExpiredException(String message, Throwable cause) {
        super(message, cause);
    }
}
