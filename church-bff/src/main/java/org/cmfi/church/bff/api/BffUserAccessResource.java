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
import org.eclipse.microprofile.jwt.JsonWebToken;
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

    @Inject
    JsonWebToken jwt;

    private record EffectiveTargetScope(List<String> roles, String pastoralLeadershipId, String countryId) {
    }

    @GET
    public List<UserAccessDto> listUsers(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(pastoralLeadershipId);
        if (scope.denied()) {
            return List.of();
        }
        List<UserAccessDto> users = identityClient.listUsers(scope.pastoralLeadershipId());
        return filterForMissionary(users, scope);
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
        if (!identity.hasRole(ADMIN) && identity.hasRole(MISSIONARY)) {
            List<UserAccessDto> scoped = filterForMissionary(identityClient.listUsers(null), scope);
            String query = q != null ? q.trim().toLowerCase() : "";
            String r = role != null ? role.trim() : "";
            List<UserAccessDto> filtered = scoped.stream()
                    .filter(u -> r.isEmpty() || (u.roles() != null && u.roles().contains(r)))
                    .filter(u -> query.isEmpty()
                            || (u.firstName() != null && u.firstName().toLowerCase().contains(query))
                            || (u.lastName() != null && u.lastName().toLowerCase().contains(query))
                            || (u.email() != null && u.email().toLowerCase().contains(query)))
                    .toList();
            int safeSize = Math.max(1, Math.min(size, 100));
            int safePage = Math.max(0, page);
            int from = Math.min(safePage * safeSize, filtered.size());
            int to = Math.min(from + safeSize, filtered.size());
            return new ChurchIdentityClient.PageResult<>(filtered.subList(from, to), filtered.size(), safePage, safeSize);
        }
        return identityClient.searchUsers(scope.pastoralLeadershipId(), q, role, page, size);
    }

    @POST
    public UserAccessDto createUser(CreateUserAccessRequest req) {
        EffectiveTargetScope target = validateAndScope(req.roles(), req.pastoralLeadershipId(), req.countryId());
        String leadershipId = target.pastoralLeadershipId();
        String countryId = resolveCountryFromOrg(target.roles(), req.organizationId(), target.countryId());

        // When creating a PASTORAL_COUPLE with a city and no existing leadershipId,
        // automatically create the PastoralLeadership record in church-core and link it.
        if (target.roles().contains(PASTOR)
                && (leadershipId == null || leadershipId.isBlank())
                && req.cityId() != null && !req.cityId().isBlank()) {
            UUID cityUuid = UUID.fromString(req.cityId());
            verifyCityInMissionaryCountry(cityUuid, target.countryId());
            CreatePastoralLeadershipRequest plReq = new CreatePastoralLeadershipRequest();
            plReq.setCityId(cityUuid);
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
                countryId,
                req.cityId(),
                req.organizationId()));
    }

    @PUT
    @Path("/{id}")
    public UserAccessDto updateUser(@PathParam("id") String id, UpdateUserAccessRequest req) {
        if (!identity.hasRole(ADMIN) && identity.hasRole(MISSIONARY)) {
            UserAccessDto existing = findUserOrThrow(id);
            boolean targetIsMissionary = existing.roles() != null && existing.roles().contains(MISSIONARY);
            boolean targetIsAdmin = existing.roles() != null && existing.roles().contains(ADMIN);
            boolean isSelf = jwt != null && id.equals(jwt.getSubject());
            if (targetIsAdmin || (targetIsMissionary && !isSelf)) {
                throw new ForbiddenException("Vous ne pouvez pas modifier l'accès d'un autre missionnaire.");
            }
            if (targetIsMissionary && isSelf) {
                // Self-update for a missionary: keep their own MISSIONARY role and country scope intact
                return identityClient.updateUser(id, new UpdateUserAccessRequest(
                        req.firstName(),
                        req.lastName(),
                        existing.roles(),
                        existing.pastoralLeadershipId(),
                        existing.assemblyId(),
                        existing.ministryId(),
                        existing.countryId(),
                        null,
                        null));
            }
        }
        EffectiveTargetScope target = validateAndScope(req.roles(), req.pastoralLeadershipId(), req.countryId());
        String leadershipId = target.pastoralLeadershipId();
        String countryId = resolveCountryFromOrg(target.roles(), req.organizationId(), target.countryId());

        if (target.roles().contains(PASTOR) && req.cityId() != null && !req.cityId().isBlank()) {
            UUID cityUuid = UUID.fromString(req.cityId());
            verifyCityInMissionaryCountry(cityUuid, target.countryId());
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
                countryId,
                req.cityId(),
                req.organizationId()));
    }

    @POST
    @Path("/{id}/reset-password")
    public void resetPassword(@PathParam("id") String id, ResetPasswordRequest req) {
        if (!identity.hasRole(ADMIN) && identity.hasRole(MISSIONARY)) {
            UserAccessDto existing = findUserOrThrow(id);
            boolean targetIsMissionary = existing.roles() != null && existing.roles().contains(MISSIONARY);
            boolean targetIsAdmin = existing.roles() != null && existing.roles().contains(ADMIN);
            boolean isSelf = jwt != null && id.equals(jwt.getSubject());
            if (targetIsAdmin || (targetIsMissionary && !isSelf)) {
                throw new ForbiddenException("Vous ne pouvez pas réinitialiser le mot de passe d'un autre missionnaire.");
            }
        }
        identityClient.resetPassword(id, req);
    }

    @DELETE
    @Path("/{id}")
    public void deleteUser(@PathParam("id") String id) {
        if (!identity.hasRole(ADMIN) && identity.hasRole(MISSIONARY)) {
            UserAccessDto existing = findUserOrThrow(id);
            boolean targetIsMissionaryOrAdmin = existing.roles() != null
                    && (existing.roles().contains(MISSIONARY) || existing.roles().contains(ADMIN));
            if (targetIsMissionaryOrAdmin) {
                throw new ForbiddenException("Un missionnaire ne peut pas supprimer un compte missionnaire.");
            }
        }
        identityClient.deleteUser(id);
    }

    private UserAccessDto findUserOrThrow(String id) {
        return identityClient.listUsers(null).stream()
                .filter(u -> id.equals(u.id()))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable."));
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

    private String resolveCountryFromOrg(List<String> roles, String organizationId, String fallbackCountry) {
        if (roles.contains(MISSIONARY) && organizationId != null && !organizationId.isBlank()) {
            var org = coreClient.getOrganization(UUID.fromString(organizationId));
            if (org.getCountry() != null && !org.getCountry().isBlank()) {
                return org.getCountry();
            }
        }
        return fallbackCountry;
    }

    private void verifyCityInMissionaryCountry(UUID cityId, String country) {
        if (!identity.hasRole(ADMIN) && identity.hasRole(MISSIONARY)) {
            var city = coreClient.getCity(cityId);
            if (country == null || !country.equalsIgnoreCase(city.getCountry())) {
                throw new ForbiddenException("Ville hors de votre périmètre pays.");
            }
        }
    }

    private List<UserAccessDto> filterForMissionary(List<UserAccessDto> users, JwtScopeHelper.Scope scope) {
        if (identity.hasRole(ADMIN) || !identity.hasRole(MISSIONARY) || scope.country() == null) {
            return users;
        }
        Set<String> countryLeadershipIds = coreClient.listCities().stream()
                .filter(c -> scope.country().equalsIgnoreCase(c.getCountry()))
                .map(c -> c.getId())
                .collect(java.util.stream.Collectors.toSet())
                .isEmpty()
                ? Set.of()
                : coreClient.listPastoralLeaderships().stream()
                        .filter(l -> coreClient.listCities().stream()
                                .anyMatch(c -> c.getId().equals(l.getCityId()) && scope.country().equalsIgnoreCase(c.getCountry())))
                        .map(l -> l.getId().toString())
                        .collect(java.util.stream.Collectors.toSet());
        return users.stream()
                .filter(u -> {
                    boolean isCountryMissionary = u.roles() != null && u.roles().contains(MISSIONARY)
                            && u.countryId() != null && scope.country().equalsIgnoreCase(u.countryId());
                    boolean isCountryLeader = u.pastoralLeadershipId() != null
                            && countryLeadershipIds.contains(u.pastoralLeadershipId());
                    return isCountryMissionary || isCountryLeader;
                })
                .toList();
    }
}
