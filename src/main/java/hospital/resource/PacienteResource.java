package hospital.resource;

import hospital.dao.PacienteDao;
import hospital.dao.PacienteDaoImpl;
import hospital.model.Paciente;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.Context;

import java.net.URI;
import java.util.List;

@Path("/pacientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PacienteResource {

    private final PacienteDao dao = new PacienteDaoImpl();

    // -----------------------------------------
    // GET /pacientes  --> listar todos
    // -----------------------------------------
    @GET
    public List<Paciente> getAll() throws Exception {
        return dao.findAll();
    }

    // -----------------------------------------
    // GET /pacientes/{id} --> obtener 1 paciente
    // -----------------------------------------
    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Integer id) throws Exception {
        Paciente p = dao.findById(id);

        if (p == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Paciente con id " + id + " no encontrado")
                    .build();
        }

        return Response.ok(p).build();
    }

    // -----------------------------------------
    // POST /pacientes  --> crear paciente
    // -----------------------------------------
    @POST
    public Response create(Paciente p, @Context UriInfo uriInfo) throws Exception {

        // Validación del nombre: solo debe contener letras
        if (!p.getNombre().matches("[A-Za-z]+") || !p.getApellido().matches("[A-Za-z]+")) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("El nombre y el apellido solo deben contener letras.")
                    .build();
        }

        // Validación de la cédula: debe ser numérica y tener máximo 11 dígitos
        if (p.getCedula().length() > 11 || !p.getCedula().matches("\\d+")) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("La cédula debe ser un número con un máximo de 11 dígitos y solo números.")
                    .build();
        }

        // si no envían activo, por defecto true
        if (p.getActivo() == null) {
            p.setActivo(true);
        }

        dao.create(p); // aquí se le asigna el id generado

        // construimos la URL del recurso creado: /api/pacientes/{id}
        URI uri = uriInfo.getAbsolutePathBuilder()
                .path(String.valueOf(p.getId()))
                .build();

        return Response.created(uri).entity(p).build();
    }

    // -----------------------------------------
    // PUT /pacientes/{id}  --> actualizar datos
    // -----------------------------------------
    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Integer id, Paciente p) throws Exception {

        // Validación del nombre: solo debe contener letras
        if (!p.getNombre().matches("[A-Za-z]+") || !p.getApellido().matches("[A-Za-z]+")) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("El nombre y el apellido solo deben contener letras.")
                    .build();
        }

        // Validación de la cédula: debe ser numérica y tener máximo 11 dígitos
        if (p.getCedula().length() > 11 || !p.getCedula().matches("\\d+")) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("La cédula debe ser un número con un máximo de 11 dígitos y solo números.")
                    .build();
        }

        Paciente existente = dao.findById(id);
        if (existente == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Paciente con id " + id + " no encontrado")
                    .build();
        }

        p.setId(id);
        dao.update(id, p);

        return Response.ok().entity("Paciente actualizado correctamente").build();
    }

    // -----------------------------------------
    // PUT /pacientes/{id}/estado
    // Cambiar estado (activar / desactivar)
    // -----------------------------------------
    @PUT
    @Path("/{id}/estado")
    public Response changeEstado(@PathParam("id") Integer id,
                                 @QueryParam("activo") boolean activo) throws Exception {

        Paciente existente = dao.findById(id);
        if (existente == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Paciente con id " + id + " no encontrado")
                    .build();
        }

        dao.changeEstado(id, activo);

        String msg = activo
                ? "Paciente activado correctamente"
                : "Paciente desactivado correctamente";

        return Response.ok().entity(msg).build();
    }

    // -----------------------------------------
    // DELETE /pacientes/{id} --> Eliminar paciente
    // -----------------------------------------
    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Integer id) throws Exception {

        Paciente existente = dao.findById(id);
        if (existente == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Paciente con id " + id + " no encontrado")
                    .build();
        }

        dao.delete(id);  // Eliminar físicamente al paciente de la base de datos

        return Response.ok().entity("Paciente eliminado correctamente").build();
    }
}
