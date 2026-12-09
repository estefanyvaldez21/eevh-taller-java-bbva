
package mx.taller.cuentas_api.mapper;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import mx.taller.cuentas_api.dto.ErrorDto;
import mx.taller.cuentas_api.exception.RecursoNoEncontradoException;

@Provider
public class RecursoNoEncontradoExceptionMapper
        implements ExceptionMapper<RecursoNoEncontradoException> {

    @Override
    public Response toResponse(RecursoNoEncontradoException ex) {

        ErrorDto error = new ErrorDto(
            ErrorDto.codigoDe(ex),
            ex.getMessage()
        );

        return Response.status(Response.Status.NOT_FOUND)
            .type(MediaType.APPLICATION_JSON)
            .entity(error)
            .build();
    }
}
