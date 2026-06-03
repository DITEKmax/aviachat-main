package ru.rutmiit.aviachat.web;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import ru.rutmiit.aviachat.dto.error.ErrorResponse;
import ru.rutmiit.aviachat.model.exception.BrainUnavailableException;
import ru.rutmiit.aviachat.model.exception.FileProcessingException;
import ru.rutmiit.aviachat.model.exception.SessionNotFoundException;

import java.time.Instant;
import java.util.stream.Collectors;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(SessionNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleSessionNotFound(SessionNotFoundException ex, HttpServletRequest req) {
        log.warn("{}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(
                        404, "SESSION_NOT_FOUND",
                        "Сессия не найдена", ex.getMessage(),
                        req.getRequestURI(), Instant.now()
                ));
    }

    @ExceptionHandler(BrainUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleBrainUnavailable(BrainUnavailableException ex, HttpServletRequest req) {
        log.error("AI-сервис недоступен: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse(
                        503, "BRAIN_UNAVAILABLE",
                        "AI-сервис временно недоступен", ex.getMessage(),
                        req.getRequestURI(), Instant.now()
                ));
    }

    @ExceptionHandler(FileProcessingException.class)
    public ResponseEntity<ErrorResponse> handleFileProcessing(FileProcessingException ex, HttpServletRequest req) {
        log.error("Ошибка обработки файла: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(
                        400, "FILE_PROCESSING_ERROR",
                        "Ошибка обработки файла", ex.getMessage(),
                        req.getRequestURI(), Instant.now()
                ));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex, HttpServletRequest req) {
        log.warn("Некорректное тело запроса: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(
                        400, "MALFORMED_REQUEST",
                        "Некорректное тело запроса", "Тело запроса отсутствует или невалидно",
                        req.getRequestURI(), Instant.now()
                ));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException ex, HttpServletRequest req) {
        log.warn("Ресурс не найден: {}", req.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(
                        404, "NOT_FOUND",
                        "Ресурс не найден", ex.getMessage(),
                        req.getRequestURI(), Instant.now()
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("Невалидный запрос: {}", detail);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(
                        400, "VALIDATION_ERROR",
                        "Невалидные параметры запроса", detail,
                        req.getRequestURI(), Instant.now()
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, HttpServletRequest req) {
        log.error("Внутренняя ошибка сервера", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(
                        500, "INTERNAL_ERROR",
                        "Внутренняя ошибка сервера", ex.getMessage(),
                        req.getRequestURI(), Instant.now()
                ));
    }
}
