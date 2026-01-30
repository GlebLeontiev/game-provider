package com.gameprovider.exception;

import com.gameprovider.model.ErrorResponse;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class GameExceptionMapper implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception exception) {
        if (exception instanceof UnauthorizedException) {
            return buildResponse(Status.UNAUTHORIZED, exception.getMessage());
        }

        if (exception instanceof ForbiddenException) {
            return buildResponse(Status.FORBIDDEN, exception.getMessage());
        }

        return buildResponse(Status.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }

    private Response buildResponse(Status status, String message) {
        ErrorResponse error = new ErrorResponse(
                status.getStatusCode(),
                status.getReasonPhrase(),
                message
        );
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(error)
                .build();
    }
}
