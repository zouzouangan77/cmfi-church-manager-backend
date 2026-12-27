package org.cmfi.church.identity;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.UUID;

@Path("/api/v1/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserAccessResource {

    @Inject
    KeycloakAdminClient keycloak;

    @GET
    public List<KeycloakAdminClient.UserAccessDto> listUsers(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId) {
        return keycloak.listUsers(pastoralLeadershipId);
    }

    @POST
    public Response createUser(KeycloakAdminClient.CreateUserAccessRequest request) {
        return Response.status(Response.Status.CREATED).entity(keycloak.createUser(request)).build();
    }

    @DELETE
    @Path("/{id}")
    public void deleteUser(@PathParam("id") String id) {
        keycloak.deleteUser(id);
    }
}
