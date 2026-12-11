package mx.taller.cuentas.resource;

import java.net.URI;
import java.util.List;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.springframework.stereotype.Component;

import mx.taller.cuentas.dto.CuentaRequestDto;
import mx.taller.cuentas.model.Cuenta;
import mx.taller.cuentas.service.CuentaService;

@Component
@Path("/cuentas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CuentaResource {

    private final CuentaService cuentaService;

    public CuentaResource(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @GET
    public List<Cuenta> listar() {
        return cuentaService.listar();
    }

    @GET
    @Path("/{id}")
    public Response consultar(@PathParam("id") Long id) {
        return Response.ok(cuentaService.consultar(id)).build();
    }

    @POST
    public Response abrir(CuentaRequestDto dto) {
        Cuenta cuenta = cuentaService.abrir(dto.getTitular(), dto.getSaldoInicial());
        return Response.created(URI.create("/cuentas/" + cuenta.getId()))
                .entity(cuenta)
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizarTitular(@PathParam("id") Long id, CuentaRequestDto dto) {
        return Response.ok(cuentaService.actualizarTitular(id, dto.getTitular())).build();
    }

    @DELETE
    @Path("/{id}")
    public Response cerrar(@PathParam("id") Long id) {
        cuentaService.cerrar(id);
        return Response.noContent().build();
    }
}
