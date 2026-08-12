package com.econstruction.exception;

public class UnauthorizedException extends RuntimeException {

    private final String messageKey;
    private final Object[] arguments;

    public UnauthorizedException(String messageKey, Object... arguments) {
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
