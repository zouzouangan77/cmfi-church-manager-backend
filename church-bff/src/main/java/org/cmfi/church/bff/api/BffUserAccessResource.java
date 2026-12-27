package org.cmfi.church.bff.api;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchIdentityClient;
import org.cmfi.church.bff.client.ChurchIdentityClient.CreateUserAccessRequest;
import org.cmfi.church.bff.client.ChurchIdentityClient.UserAccessDto;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.cmfi.church.bff.api.Roles.*;

@Path("/api/v1/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({ADMIN, MISSIONARY, PASTOR})
public class BffUserAccessResource {

    private static final Set<String> LEADERSHIP_ROLES = Set.of(ADMIN, MISSIONARY, PASTOR);

    @Inject
    @RestClient
    ChurchIdentityClient identityClient;

    @Inject
    JwtScopeHelper scopeHelper;

    @Inject
    SecurityIdentity identity;

    @GET
    public List<UserAccessDto> listUsers(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(pastoralLeadershipId);
        if (scope.denied()) {
            return List.of();
        }
        return identityClient.listUsers(scope.pastoralLeadershipId());
    }

    @POST
    public UserAccessDto createUser(CreateUserAccessRequest req) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        List<String> requestedRoles = req.roles() != null ? req.roles() : List.of();

        String leadershipId = req.pastoralLeadershipId();
        String countryId = req.countryId();

        if (!identity.hasRole(ADMIN)) {
            if (identity.hasRole(MISSIONARY)) {
                if (requestedRoles.contains(ADMIN) || requestedRoles.contains(MISSIONARY)) {
                    throw new ForbiddenException("Un missionnaire ne peut pas attribuer ce rôle.");
                }
                countryId = scope.country();
            } else {
                // PASTORAL_COUPLE: can only create team accounts within their own locality leadership
                if (scope.denied() || scope.pastoralLeadershipId() == null) {
                    throw new ForbiddenException("Périmètre dirigeant manquant.");
                }
                boolean hasForbiddenRole = requestedRoles.stream().anyMatch(LEADERSHIP_ROLES::contains);
                if (hasForbiddenRole) {
                    throw new ForbiddenException("Un dirigeant de localité ne peut créer que des comptes d'équipe.");
                }
                leadershipId = scope.pastoralLeadershipId().toString();
            }
        }

        return identityClient.createUser(new CreateUserAccessRequest(
                req.email(),
                req.firstName(),
                req.lastName(),
                req.password(),
                req.temporaryPassword(),
                requestedRoles,
                leadershipId,
                req.assemblyId(),
                req.ministryId(),
                countryId));
    }

    @DELETE
    @Path("/{id}")
    public void deleteUser(@PathParam("id") String id) {
        identityClient.deleteUser(id);
    }
}
