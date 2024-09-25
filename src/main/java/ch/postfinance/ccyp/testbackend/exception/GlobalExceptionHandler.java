package ch.postfinance.ccyp.testbackend.exception;

import ch.postfinance.ccyp.testbackend.service.dto.ErrorDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import static ch.postfinance.ccyp.testbackend.service.dto.ErrorDTO.withMessageFrom;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    @ResponseBody
    public ResponseEntity<ErrorDTO> handleCountryNotFoundException(final ResponseStatusException ex) {
        return ResponseEntity
                .status(ex.getStatusCode())
                .body(withMessageFrom(ex));
    }

}
