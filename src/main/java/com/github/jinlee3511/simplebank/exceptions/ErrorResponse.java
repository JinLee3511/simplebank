package com.github.jinlee3511.simplebank.exceptions;

public record ErrorResponse (
    ErrorCode code, // private final (in record)
    String message
) {
    public static ErrorResponse of(ErrorCode errorCode, String message) {
        return new ErrorResponse(errorCode, message);
    }
}
