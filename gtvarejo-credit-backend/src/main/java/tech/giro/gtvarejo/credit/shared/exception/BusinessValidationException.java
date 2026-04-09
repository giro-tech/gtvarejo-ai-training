package tech.giro.gtvarejo.credit.shared.exception;

public class BusinessValidationException extends RuntimeException {
    private final String errorCode;

    public BusinessValidationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
