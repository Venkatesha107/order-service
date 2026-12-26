package com.venkat.orders;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.*;

import java.time.Instant;

/**
 * ============================================================
 *  LAB — turning a 500 into a truthful 400
 * ============================================================
 *
 * @RestControllerAdvice = @ControllerAdvice + @ResponseBody.
 *
 *   @ControllerAdvice : "this class contains cross-cutting behaviour that
 *                        applies to EVERY @Controller in the application"
 *   @ResponseBody     : "whatever the methods return IS the response body,
 *                        serialised to JSON" — exactly as in @RestController
 *
 * It is a bean like any other (it is a @Component underneath), so component
 * scanning picks it up. You write no wiring.
 *
 * ------------------------------------------------------------
 * TODO 1: annotate this class with @RestControllerAdvice.
 *
 * TODO 2: finish handleInvalidOrder below.
 *         - annotate it with @ExceptionHandler(InvalidOrderException.class)
 *         - build an ApiError with: Instant.now(),
 *                                   400,
 *                                   "Bad Request",
 *                                   the exception's message,
 *                                   request.getRequestURI()
 *         - return it with status 400
 *
 *         PREDICT first: where does `ex` come from? Nobody calls this method
 *         in your code. Who does?
 *
 * TODO 3: add a SECOND handler for IllegalArgumentException that returns 400
 *         the same way. Two handlers, one class.
 *
 *         Then ask yourself: what happens if an exception matches NEITHER?
 *         (Run it and find out — there is a question at the bottom.)
 * ------------------------------------------------------------
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    // TODO 2
     @ExceptionHandler(InvalidOrderException.class)
    public ResponseEntity<ApiError> handleInvalidOrder(InvalidOrderException ex,
                                                       HttpServletRequest request) {
        ApiError body = new ApiError(
        Instant.now(),              // timestamp
        HttpStatus.BAD_REQUEST.value(),   // .value() gives the int 400
        HttpStatus.BAD_REQUEST.getReasonPhrase(),  // gives "Bad Request"
        ex.getMessage(),            // message  ← "quantity must be positive, got -5"
        request.getRequestURI()     // path     ← "/orders"
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex,
                                                      HttpServletRequest request) {
    ApiError body = new ApiError(
            Instant.now(),
            HttpStatus.BAD_REQUEST.value(),   // .value() gives the int 400
            HttpStatus.BAD_REQUEST.getReasonPhrase(),  // gives "Bad Request"
            ex.getMessage(),
            request.getRequestURI()
    );
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
}
    // TODO 3: second handler here

        @ExceptionHandler(OrderConflictException.class)
    public ResponseEntity<ApiError> handleConflictOrder(OrderConflictException ex,
                                                       HttpServletRequest request) {
        ApiError body = new ApiError(
        Instant.now(),              // timestamp
        HttpStatus.CONFLICT.value(),   // .value() gives the int 400
        HttpStatus.CONFLICT.getReasonPhrase(),  // gives "Bad Request"
        ex.getMessage(),            // message  ← "quantity must be positive, got -5"
        request.getRequestURI()     // path     ← "/orders"
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ApiError> handleOrderNotFound(OrderNotFoundException ex,
                                                        HttpServletRequest request) {
        ApiError body = new ApiError(
                Instant.now(),              // timestamp
                HttpStatus.NOT_FOUND.value(),   // .value() gives the int 400
                HttpStatus.NOT_FOUND.getReasonPhrase(),  // gives "Bad Request"
                ex.getMessage(),            // message  ← "quantity must be positive, got -5"
                request.getRequestURI()     // path     ← "/orders"
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }


    @ExceptionHandler(RuntimeException.class)
public ResponseEntity<ApiError> handleRuntimeException(RuntimeException ex, HttpServletRequest request) {
    log.error("Unhandled exception on {}", request.getRequestURI(), ex);   // full detail, in YOUR logs
    ApiError body = new ApiError(
            Instant.now(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
            "unexpected error",                                            // generic, for THEM
            request.getRequestURI());
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
}

@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req){
    List<ApiError.FieldIssue> errors=ex.getBindingResult().getFieldErrors().stream().map(fx -> new ApiError.FieldIssue(fx.getField(),fx.getDefaultMessage())).toList();
    ApiError body = new ApiError(
        Instant.now(),
        HttpStatus.BAD_REQUEST.value(),
        HttpStatus.BAD_REQUEST.getReasonPhrase()
        , "request validation failed",
         req.getRequestURI(), errors);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
}

@ExceptionHandler(HttpMessageNotReadableException.class)
public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex,
                                                 HttpServletRequest request) {
    log.warn("Malformed request body on {}: {}", request.getRequestURI(), ex.getMessage());
    ApiError body = new ApiError(Instant.now(),
            HttpStatus.BAD_REQUEST.value(),
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            "malformed request body",          // generic — Jackson's message names your classes
            request.getRequestURI());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
}
    /*
     * ============================================================
     *  QUESTIONS — answer in chat, do not look them up
     * ============================================================
     *
     * Q1. You never call handleInvalidOrder. Trace who does, and at what moment.
     *     Hint: the exception leaves OrderService, passes through OrderController,
     *     and then hits something. What?
     *
     * Q2. The default 500 body hid your message. Your handler shows it.
     *     Name one case where echoing an exception message to the caller is a
     *     real security problem.
     *
     * Q3. Add a handler for RuntimeException as well, ALSO returning 400.
     *     InvalidOrderException extends RuntimeException, so two handlers now
     *     match a thrown InvalidOrderException. Does Spring fail to start the
     *     way it did with the two repositories? Predict, then try it.
     *
     * Q4. POST a body with "qty": "abc" instead of a number. That never reaches
     *     your service at all. What status comes back, and which component
     *     produced it
     */
}
