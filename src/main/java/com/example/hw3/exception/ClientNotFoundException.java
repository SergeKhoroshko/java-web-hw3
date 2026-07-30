package com.example.hw3.exception;

/** Thrown when no client with the requested identifier exists. */
public class ClientNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ClientNotFoundException(long id) {
        super("Client with id " + id + " does not exist");
    }
}
