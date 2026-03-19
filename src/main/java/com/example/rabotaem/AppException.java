package com.example.rabotaem;

public class AppException extends Exception {
    private final ErrorType errorType;

    public enum ErrorType {
        ACCESS_DENIED,
        DATABASE_ERROR,
        VALIDATION_ERROR,
    }

    public AppException(ErrorType errorType, String message) {
        super(message);
        this.errorType = errorType;
    }

    public AppException(ErrorType errorType, String message, Throwable cause) {
        super(message, cause);
        this.errorType = errorType;
    }

    public ErrorType getErrorType() {
        return errorType;
    }

    @Override
    public String getMessage() {
        return String.format("[%s] %s", errorType, super.getMessage());
    }



    public void logError() {
        Logger.logError(this.getMessage(), this);
    }


    public String getUserMessage() {
        String fullMessage = super.getMessage();
        // Убираем техническую информацию в квадратных скобках
        return fullMessage.replaceAll("\\[.*?\\] ", "");
    }


    public boolean isValidationError() {
        return errorType == ErrorType.VALIDATION_ERROR;
    }


    public boolean isAccessError() {
        return errorType == ErrorType.ACCESS_DENIED;
    }


    public boolean isDatabaseError() {
        return errorType == ErrorType.DATABASE_ERROR;
    }
}