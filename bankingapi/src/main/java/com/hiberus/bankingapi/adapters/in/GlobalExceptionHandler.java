package com.hiberus.bankingapi.adapters.in;

import com.hiberus.bankingapi.domain.model.PaymentOrderNotFoundException;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(WebExchangeBindException.class)
  public ResponseEntity<ProblemDetail> handleValidationException(
      WebExchangeBindException ex, ServerWebExchange exchange) {

    ProblemDetail problem =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed");
    problem.setTitle("Invalid request");
    problem.setInstance(instanceUri(exchange));

    Map<String, String> errors = new HashMap<>();
    ex.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
    problem.setProperty("errors", errors);

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
        .body(problem);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ProblemDetail> handleIllegalArgumentException(
      IllegalArgumentException ex, ServerWebExchange exchange) {

    ProblemDetail problem =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    problem.setTitle("Invalid request");
    problem.setInstance(instanceUri(exchange));

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
        .body(problem);
  }

  @ExceptionHandler(PaymentOrderNotFoundException.class)
  public ResponseEntity<ProblemDetail> handlePaymentOrderNotFound(
      PaymentOrderNotFoundException ex, ServerWebExchange exchange) {

    ProblemDetail problem =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    problem.setTitle("Payment order not found");
    problem.setInstance(instanceUri(exchange));
    problem.setProperty("paymentOrderId", ex.getPaymentOrderId());

    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
        .body(problem);
  }

  @ExceptionHandler(Throwable.class)
  public ResponseEntity<ProblemDetail> handleGenericException(
      Throwable ex, ServerWebExchange exchange) {

    ProblemDetail problem =
        ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");
    problem.setTitle("Internal Server Error");
    problem.setInstance(instanceUri(exchange));

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
        .body(problem);
  }

  private URI instanceUri(ServerWebExchange exchange) {
    return exchange != null
        ? URI.create(exchange.getRequest().getURI().getPath())
        : URI.create("/");
  }
}
