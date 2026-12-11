package mx.taller.cuentas_api.resource;

import java.net.URI;

import org.springframework.stereotype.Component;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import mx.taller.cuentas_api.dto.ClienteRequestDto;
import mx.taller.cuentas_api.model.Cliente;
import mx.taller.cuentas_api.service.ClienteService;

@Component
@Path("/clientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClienteResource {

    private final ClienteService clienteService;

    public ClienteResource(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GET
    public Response listar() {
        return Response.ok(clienteService.listar()).build();
    }

    @GET
    @Path("/{id}")
    public Response consultar(@PathParam("id") Long id) {
        return Response.ok(
            clienteService.buscarPorId(id)
        ).build();
    }

    @POST
    public Response crear(ClienteRequestDto dto) {

        Cliente cliente = clienteService.crear(
            dto.getNombre(),
            dto.getCorreo()
        );

        return Response.created(
            URI.create("/clientes/" + cliente.getId())
        )
        .entity(cliente)
        .build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(
            @PathParam("id") Long id,
            ClienteRequestDto dto) {

        Cliente cliente = clienteService.actualizar(
            id,
            dto.getNombre(),
            dto.getCorreo(),
            dto.isActivo()
        );

        return Response.ok(cliente).build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") Long id) {

        clienteService.eliminar(id);

        return Response.noContent().build();
    }
}
