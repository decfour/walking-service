package com.kdj.walking.exception;

public class NotEnoughStockException extends BusinessConflictException {
    public NotEnoughStockException(String message) {
        super(message);
    }
}
