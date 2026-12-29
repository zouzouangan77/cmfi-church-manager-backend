package org.cmfi.church.bff.api;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchCoreClient;
import org.cmfi.church.bff.client.ChurchIdentityClient;
import org.cmfi.church.bff.client.ChurchIdentityClient.CreateUserAccessRequest;
import org.cmfi.church.bff.client.ChurchIdentityClient.ResetPasswordRequest;
import org.cmfi.church.bff.client.ChurchIdentityClient.UpdateUserAccessRequest;
import org.cmfi.church.bff.client.ChurchIdentityClient.UserAccessDto;
import org.cmfi.church.core.contract.model.CreatePastoralLeadershipRequest;
import org.cmfi.church.core.contract.model.PastoralLeadershipDto;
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
    @RestClient
    ChurchCoreClient coreClient;

    @Inject
    JwtScopeHelper scopeHelper;

    @Inject
    SecurityIdentity identity;

    private record EffectiveTargetScope(List<String> roles, String pastoralLeadershipId, String countryId) {
    }

    @GET
    public List<UserAccessDto> listUsers(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(pastoralLeadershipId);
        if (scope.denied()) {
            return List.of();
        }
        return identityClient.listUsers(scope.pastoralLeadershipId());
    }

    @GET
    @Path("/search")
    public ChurchIdentityClient.PageResult<UserAccessDto> searchUsers(
            @QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
            @QueryParam("q") String q,
            @QueryParam("role") String role,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(pastoralLeadershipId);
        if (scope.denied()) {
            return new ChurchIdentityClient.PageResult<>(List.of(), 0, page, size);
        }
        return identityClient.searchUsers(scope.pastoralLeadershipId(), q, role, page, size);
    }

    @POST
    public UserAccessDto createUser(CreateUserAccessRequest req) {
        EffectiveTargetScope target = validateAndScope(req.roles(), req.pastoralLeadershipId(), req.countryId());
        String leadershipId = target.pastoralLeadershipId();

        // When creating a PASTORAL_COUPLE with a city and no existing leadershipId,
        // automatically create the PastoralLeadership record in church-core and link it.
        if (target.roles().contains(PASTOR)
                && (leadershipId == null || leadershipId.isBlank())
                && req.cityId() != null && !req.cityId().isBlank()) {
            CreatePastoralLeadershipRequest plReq = new CreatePastoralLeadershipRequest();
            plReq.setCityId(UUID.fromString(req.cityId()));
            String fullName = ((req.firstName() != null ? req.firstName() : "") + " " + (req.lastName() != null ? req.lastName() : "")).trim();
            plReq.setRoleLabel(fullName.isEmpty() ? req.email() : fullName);
            PastoralLeadershipDto created = coreClient.createPastoralLeadership(plReq);
            leadershipId = created.getId().toString();
        }

        return identityClient.createUser(new CreateUserAccessRequest(
                req.email(),
                req.firstName(),
                req.lastName(),
                req.password(),
                req.temporaryPassword(),
                target.roles(),
                leadershipId,
                req.assemblyId(),
                req.ministryId(),
                target.countryId(),
                req.cityId()));
    }

    @PUT
    @Path("/{id}")
    public UserAccessDto updateUser(@PathParam("id") String id, UpdateUserAccessRequest req) {
        EffectiveTargetScope target = validateAndScope(req.roles(), req.pastoralLeadershipId(), req.countryId());
        String leadershipId = target.pastoralLeadershipId();

        if (target.roles().contains(PASTOR) && req.cityId() != null && !req.cityId().isBlank()) {
            UUID cityUuid = UUID.fromString(req.cityId());
            String fullName = ((req.firstName() != null ? req.firstName() : "") + " " + (req.lastName() != null ? req.lastName() : "")).trim();
            CreatePastoralLeadershipRequest plReq = new CreatePastoralLeadershipRequest();
            plReq.setCityId(cityUuid);
            plReq.setRoleLabel(fullName.isEmpty() ? id : fullName);

            final String currentLeadershipId = leadershipId;
            boolean exists = currentLeadershipId != null && !currentLeadershipId.isBlank()
                    && coreClient.listPastoralLeaderships().stream()
                            .anyMatch(l -> currentLeadershipId.equals(l.getId().toString()));
            if (exists) {
                coreClient.updatePastoralLeadership(UUID.fromString(currentLeadershipId), plReq);
            } else {
                leadershipId = coreClient.createPastoralLeadership(plReq).getId().toString();
            }
        }

        return identityClient.updateUser(id, new UpdateUserAccessRequest(
                req.firstName(),
                req.lastName(),
                target.roles(),
                leadershipId,
                req.assemblyId(),
                req.ministryId(),
                target.countryId(),
                req.cityId()));
    }

    @POST
    @Path("/{id}/reset-password")
    public void resetPassword(@PathParam("id") String id, ResetPasswordRequest req) {
        identityClient.resetPassword(id, req);
    }

    @DELETE
    @Path("/{id}")
    public void deleteUser(@PathParam("id") String id) {
        identityClient.deleteUser(id);
    }

    private EffectiveTargetScope validateAndScope(List<String> roles, String requestedLeadershipId, String requestedCountryId) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        List<String> requestedRoles = roles != null ? roles : List.of();
        String leadershipId = requestedLeadershipId;
        String countryId = requestedCountryId;

        if (identity.hasRole(ADMIN)) {
            boolean allowedForAdmin = !requestedRoles.isEmpty()
                    && requestedRoles.stream().allMatch(r -> ADMIN.equals(r) || MISSIONARY.equals(r) || PASTOR.equals(r));
            if (!allowedForAdmin) {
                throw new ForbiddenException("L'administrateur général ne crée que les missionnaires pays et les dirigeants de localité.");
            }
        } else {
            if (identity.hasRole(MISSIONARY)) {
                if (requestedRoles.contains(ADMIN) || requestedRoles.contains(MISSIONARY)) {
                    throw new ForbiddenException("Un missionnaire ne peut pas attribuer ce rôle.");
                }
                countryId = scope.country();
            } else {
                if (scope.denied() || scope.pastoralLeadershipId() == null) {
                    throw new ForbiddenException("Périmètre dirigeant manquant.");
                }
                boolean hasForbiddenRole = requestedRoles.stream().anyMatch(LEADERSHIP_ROLES::contains);
                if (hasForbiddenRole) {
                    throw new ForbiddenException("Un dirigeant de localité ne peut attribuer que des rôles d'équipe.");
                }
                leadershipId = scope.pastoralLeadershipId().toString();
            }
        }
        return new EffectiveTargetScope(requestedRoles, leadershipId, countryId);
    }
}
