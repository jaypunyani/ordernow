package com.shop.inventory.exception;




import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestControllerAdvice
public class ApiErrors {
  record Failure(int status, String message) {}

  @ExceptionHandler(Exception.class)
  @ResponseBody
  public org.springframework.http.ResponseEntity<Failure> handle(Exception ex) {
    int code = 500;
    String message = "Internal server error";
    if (ex instanceof MethodArgumentNotValidException invalid) {
      code = 400;
      var error = invalid.getBindingResult().getFieldError();
      message =
          error == null ? "Invalid input" : error.getField() + " " + error.getDefaultMessage();
    } else if (ex instanceof HttpMessageNotReadableException
        || ex instanceof MethodArgumentTypeMismatchException) {
      code = 400;
      message = "Invalid request value";
    } else if (ex instanceof DataIntegrityViolationException) {
      code = 409;
      message = "Duplicate or conflicting data";
    } else if (ex instanceof ResponseStatusException status) {
      code = status.getStatusCode().value();
      message = status.getReason();
    } else if (ex instanceof ErrorResponse error) {
      code = error.getStatusCode().value();
      message = error.getBody().getDetail();
    } else log.error("Request failed", ex);
    return org.springframework.http.ResponseEntity.status(code).body(new Failure(code, message));
  }
}
