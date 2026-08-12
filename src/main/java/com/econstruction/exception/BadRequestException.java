package com.econstruction.exception;

public class BadRequestException extends RuntimeException {

    private final String messageKey;
    private final Object[] arguments;

    public BadRequestException(String messageKey, Object... arguments) {
        super(messageKey);
        this.messageKey = messageKey;
        this.arguments = arguments;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public Object[] getArguments() {
        return arguments;
    }
}
