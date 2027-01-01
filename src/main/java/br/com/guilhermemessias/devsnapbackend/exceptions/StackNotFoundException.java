package br.com.guilhermemessias.devsnapbackend.exceptions;

public class StackNotFoundException extends RuntimeException {
    public StackNotFoundException(String message) {
        super(message);
    }
}
