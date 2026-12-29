package org.cmfi.church.bff.client;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.List;
import java.util.UUID;

@RegisterRestClient(configKey = "church-identity")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ChurchIdentityClient {

    record UserAccessDto(
            String id,
            String username,
            String email,
            String firstName,
            String lastName,
            boolean enabled,
            List<String> roles,
            String pastoralLeadershipId,
            String assemblyId,
            String ministryId,
            String countryId) {
    }

    record CreateUserAccessRequest(
            String email,
            String firstName,
            String lastName,
            String password,
            boolean temporaryPassword,
            List<String> roles,
            String pastoralLeadershipId,
            String assemblyId,
            String ministryId,
            String countryId,
            String cityId,
            String organizationId) {
    }

    record UpdateUserAccessRequest(
            String firstName,
            String lastName,
            List<String> roles,
            String pastoralLeadershipId,
            String assemblyId,
            String ministryId,
            String countryId,
            String cityId,
            String organizationId) {
    }

    record ResetPasswordRequest(String password, boolean temporaryPassword) {
    }

    record PageResult<T>(List<T> items, long total, int page, int size) {
    }

    @GET @Path("/api/v1/users")
    List<UserAccessDto> listUsers(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId);

    @GET @Path("/api/v1/users/search")
    PageResult<UserAccessDto> searchUsers(
            @QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
            @QueryParam("q") String q,
            @QueryParam("role") String role,
            @QueryParam("page") int page,
            @QueryParam("size") int size);

    @POST @Path("/api/v1/users")
    UserAccessDto createUser(CreateUserAccessRequest request);

    @PUT @Path("/api/v1/users/{id}")
    UserAccessDto updateUser(@PathParam("id") String id, UpdateUserAccessRequest request);

    @POST @Path("/api/v1/users/{id}/reset-password")
    void resetPassword(@PathParam("id") String id, ResetPasswordRequest request);

    @DELETE @Path("/api/v1/users/{id}")
    void deleteUser(@PathParam("id") String id);
}
