
package mx.taller.cuentas_api.exception.mapper;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import mx.taller.cuentas_api.dto.ErrorDto;
import mx.taller.cuentas_api.exception.DatoInvalidoException;
import mx.taller.cuentas_api.exception.ReglaNegocioException;

@Provider
public class ReglaNegocioExceptionMapper
        implements ExceptionMapper<ReglaNegocioException> {

    @Override
    public Response toResponse(ReglaNegocioException ex) {

        Response.Status status =
            ex instanceof DatoInvalidoException
                ? Response.Status.BAD_REQUEST
                : Response.Status.CONFLICT;

        ErrorDto error = new ErrorDto(
            ErrorDto.codigoDe(ex),
            ex.getMessage()
        );

        return Response.status(status)
            .type(MediaType.APPLICATION_JSON)
            .entity(error)
            .build();
    }
}
