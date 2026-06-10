package com.FinTrack.exception;

public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException() {
        super("No tienes permiso para acceder a este recurso.");
    }

    public UnauthorizedException(String message) {
        super(message);
    }
}