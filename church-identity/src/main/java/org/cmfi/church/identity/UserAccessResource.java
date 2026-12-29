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

    @GET
    @Path("/search")
    public KeycloakAdminClient.PageResult<KeycloakAdminClient.UserAccessDto> searchUsers(
            @QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
            @QueryParam("q") String q,
            @QueryParam("role") String role,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        return keycloak.searchUsers(pastoralLeadershipId, q, role, page, size);
    }

    @POST
    public Response createUser(KeycloakAdminClient.CreateUserAccessRequest request) {
        return Response.status(Response.Status.CREATED).entity(keycloak.createUser(request)).build();
    }

    @PUT
    @Path("/{id}")
    public KeycloakAdminClient.UserAccessDto updateUser(@PathParam("id") String id, KeycloakAdminClient.UpdateUserAccessRequest request) {
        return keycloak.updateUser(id, request);
    }

    @POST
    @Path("/{id}/reset-password")
    public void resetPassword(@PathParam("id") String id, KeycloakAdminClient.ResetPasswordRequest request) {
        keycloak.resetPassword(id, request);
    }

    @DELETE
    @Path("/{id}")
    public void deleteUser(@PathParam("id") String id) {
        keycloak.deleteUser(id);
    }
}
