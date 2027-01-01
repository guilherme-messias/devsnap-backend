package br.com.guilhermemessias.devsnapbackend.exceptions;

public class StackAlreadyExistsException extends IllegalArgumentException {
    public StackAlreadyExistsException(String message) {
        super(message);
    }
}
