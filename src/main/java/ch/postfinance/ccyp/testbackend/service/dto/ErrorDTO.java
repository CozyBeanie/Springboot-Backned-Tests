package ch.postfinance.ccyp.testbackend.service.dto;

public record ErrorDTO(String message) {
    public static ErrorDTO withMessageFrom(RuntimeException exception) {return new ErrorDTO(exception.getMessage());}
}
