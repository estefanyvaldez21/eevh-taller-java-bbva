package mx.taller.cuentas.exception.mapper;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import mx.taller.cuentas.dto.ErrorDto;
import mx.taller.cuentas.exception.RecursoNoEncontradoException;

/** Traduce cualquier "no encontrado" (CuentaNoEncontradaException incluida) a 404. */
@Provider
public class RecursoNoEncontradoExceptionMapper implements ExceptionMapper<RecursoNoEncontradoException> {

    @Override
    public Response toResponse(RecursoNoEncontradoException ex) {
        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDto("NO_ENCONTRADO", ex.getMessage()))
                .build();
    }
}
