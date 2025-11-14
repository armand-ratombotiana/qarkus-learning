package com.learning.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler for all REST endpoints
 */
@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionHandler.class);

    @Override
    public Response toResponse(Exception exception) {
        LOG.error("Exception occurred", exception);

        if (exception instanceof UserNotFoundException) {
            return handleUserNotFoundException((UserNotFoundException) exception);
        } else if (exception instanceof DuplicateUserException) {
            return handleDuplicateUserException((DuplicateUserException) exception);
        } else if (exception instanceof ConstraintViolationException) {
            return handleConstraintViolationException((ConstraintViolationException) exception);
        } else {
            return handleGenericException(exception);
        }
    }

    private Response handleUserNotFoundException(UserNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(
            Response.Status.NOT_FOUND.getStatusCode(),
            "Not Found",
            ex.getMessage()
        );
        return Response.status(Response.Status.NOT_FOUND).entity(error).build();
    }

    private Response handleDuplicateUserException(DuplicateUserException ex) {
        ErrorResponse error = new ErrorResponse(
            Response.Status.CONFLICT.getStatusCode(),
            "Conflict",
            ex.getMessage()
        );
        return Response.status(Response.Status.CONFLICT).entity(error).build();
    }

    private Response handleConstraintViolationException(ConstraintViolationException ex) {
        List<ErrorResponse.ValidationError> validationErrors = ex.getConstraintViolations()
            .stream()
            .map(violation -> new ErrorResponse.ValidationError(
                getFieldName(violation),
                violation.getMessage()
            ))
            .collect(Collectors.toList());

        ErrorResponse error = new ErrorResponse(
            422,
            "Validation Failed",
            "Request validation failed",
            validationErrors
        );
        return Response.status(422).entity(error).build();
    }

    private Response handleGenericException(Exception ex) {
        ErrorResponse error = new ErrorResponse(
            Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
            "Internal Server Error",
            "An unexpected error occurred: " + ex.getMessage()
        );
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(error).build();
    }

    private String getFieldName(ConstraintViolation<?> violation) {
        String propertyPath = violation.getPropertyPath().toString();
        String[] parts = propertyPath.split("\\.");
        return parts[parts.length - 1];
    }
}
