package com.inventario.sistemaDeInventario.Exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> methodArgumentNotValid(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .toList();

        ApiError apiError = new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                "Error de validacion",
                errors
        );

        return ResponseEntity.badRequest().body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> roleNotFound(RoleNotFoundException ex){
        ApiError apiError = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(apiError));

    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> userAlreadyExists(UserAlreadyExistsException ex) {
        ApiError apiError = new ApiError(
                HttpStatus.CONFLICT.value(), // Request valida pero viola regla de unicidad
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(PasswordsDoNotMatchException.class)
    public ResponseEntity<ApiErrorResponse> passwordsDoNotMatch(PasswordsDoNotMatchException ex) {
        ApiError apiError = new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.badRequest().body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> userNotFound(UserNotFoundException ex) {
        ApiError apiError = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorResponse(apiError));
    }

    // Excepciones de login
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> badCredential() {
        ApiError apiError = new ApiError(
                HttpStatus.UNAUTHORIZED.value(),
                "Credenciales invalidas",
                List.of()
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiErrorResponse> disable(){
        ApiError apiError = new ApiError(
                HttpStatus.FORBIDDEN.value(),
                "El usuario ha sido deshabilitado",
                List.of()
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ApiErrorResponse> locked(){
        ApiError apiError = new ApiError(
                HttpStatus.FORBIDDEN.value(),
                "El usuario ha sido bloqueado",
                List.of()
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiErrorResponse(apiError));
    }

    // Excepciones del jwt
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ApiErrorResponse> jwtException(){
        ApiError apiError = new ApiError(
                HttpStatus.UNAUTHORIZED.value(),
                "El jwt no es valido",
                List.of()
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ApiErrorResponse> expiredJwtException(){
        ApiError apiError = new ApiError(
                HttpStatus.UNAUTHORIZED.value(),
                "El jwt ha expirado",
                List.of()
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(PlanNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> planNotFound(PlanNotFoundException ex){
        ApiError apiError = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(InventoryNameAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> inventoryNameAlreadyExist(InventoryNameAlreadyExistsException ex){
        ApiError apiError = new ApiError(
                HttpStatus.CONFLICT.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(InventoryLimitExceededException.class)
    public ResponseEntity<ApiErrorResponse> inventoryLimit(InventoryLimitExceededException ex){
        ApiError apiError = new ApiError(
                HttpStatus.CONFLICT.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(InventoryNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> inventoryNotFound(InventoryNotFoundException ex){
        ApiError apiError = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(ItemAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> itemAlreadyExist(ItemAlreadyExistsException ex){
        ApiError apiError = new ApiError(
                HttpStatus.CONFLICT.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(ItemNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> itemNotFound(ItemNotFoundException ex){
        ApiError apiError = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(ItemAlreadyInInventoryException.class)
    public ResponseEntity<ApiErrorResponse> itemAlreadyInInventory(ItemAlreadyInInventoryException ex){
        ApiError apiError = new ApiError(
                HttpStatus.CONFLICT.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(InventoryFullException.class)
    public ResponseEntity<ApiErrorResponse> inventoryFull(InventoryFullException ex){
        ApiError apiError = new ApiError(
                HttpStatus.CONFLICT.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(StackOverflowException.class)
    public ResponseEntity<ApiErrorResponse> stackOverflow(StackOverflowException ex){
        ApiError apiError = new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(StackNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> stackNotFound(StackNotFoundException ex){
        ApiError apiError = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> accessDenied(AccessDeniedException ex){
        ApiError apiError = new ApiError(
                HttpStatus.FORBIDDEN.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiErrorResponse(apiError));
    }

    @ExceptionHandler(StackNotInInventoryException.class)
    public ResponseEntity<ApiErrorResponse> stackNotInInventory(StackNotInInventoryException ex){
        ApiError apiError = new ApiError(
                HttpStatus.CONFLICT.value(),
                ex.getMessage(),
                List.of()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(apiError));
    }
}


