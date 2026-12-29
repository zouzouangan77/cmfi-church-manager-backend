package org.cmfi.church.bff.api;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchCoreClient;
import org.cmfi.church.bff.client.ChurchIdentityClient;
import org.cmfi.church.core.contract.model.*;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.UUID;

import static org.cmfi.church.bff.api.Roles.*;

@Path("/api/v1")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BffOrganizationResource {

    @Inject
    @RestClient
    ChurchCoreClient coreClient;

    @Inject
    @RestClient
    ChurchIdentityClient identityClient;

    @Inject
    JwtScopeHelper scopeHelper;

    @Inject
    io.quarkus.security.identity.SecurityIdentity identity;

    // Organizations: global administration, scoped read for COUNTRY_MISSIONARY
    @GET @Path("/organizations") @RolesAllowed({ADMIN, MISSIONARY})
    public List<OrganizationDto> listOrganizations() {
        List<OrganizationDto> all = coreClient.listOrganizations();
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (!identity.hasRole(ADMIN) && identity.hasRole(MISSIONARY) && scope.country() != null) {
            return all.stream()
                    .filter(o -> matchesCountry(o, scope.country()))
                    .toList();
        }
        return all;
    }

    private static boolean matchesCountry(OrganizationDto o, String country) {
        if (o.getCountry() != null && !o.getCountry().isBlank()) {
            return country.equalsIgnoreCase(o.getCountry());
        }
        return o.getName() != null && o.getName().toUpperCase().contains(country.toUpperCase());
    }

    @GET @Path("/organizations/{id}") @RolesAllowed({ADMIN, MISSIONARY})
    public OrganizationDto getOrganization(@PathParam("id") UUID id) { return coreClient.getOrganization(id); }

    @POST @Path("/organizations") @RolesAllowed(ADMIN)
    public OrganizationDto createOrganization(CreateOrganizationRequest req) { return coreClient.createOrganization(req); }

    @PUT @Path("/organizations/{id}") @RolesAllowed(ADMIN)
    public OrganizationDto updateOrganization(@PathParam("id") UUID id, CreateOrganizationRequest req) { return coreClient.updateOrganization(id, req); }

    @DELETE @Path("/organizations/{id}") @RolesAllowed(ADMIN)
    public void deleteOrganization(@PathParam("id") UUID id) { coreClient.deleteOrganization(id); }

    // Cities: reference data needed by every form, scoped by country for COUNTRY_MISSIONARY
    @GET @Path("/cities") @RolesAllowed("**")
    public List<CityDto> listCities() {
        List<CityDto> all = coreClient.listCities();
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (!identity.hasRole(ADMIN) && identity.hasRole(MISSIONARY) && scope.country() != null) {
            return all.stream()
                    .filter(c -> scope.country().equalsIgnoreCase(c.getCountry()))
                    .toList();
        }
        return all;
    }

    @GET @Path("/cities/{id}") @RolesAllowed("**")
    public CityDto getCity(@PathParam("id") UUID id) { return coreClient.getCity(id); }

    @POST @Path("/cities") @RolesAllowed({ADMIN, MISSIONARY})
    public CityDto createCity(CreateCityRequest req) {
        if (!identity.hasRole(ADMIN)) {
            JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
            if (scope.country() == null) {
                throw new ForbiddenException("Périmètre pays manquant.");
            }
            req.setCountry(scope.country());
            coreClient.listOrganizations().stream()
                    .filter(o -> matchesCountry(o, scope.country()))
                    .findFirst()
                    .ifPresent(o -> req.setOrganizationId(o.getId()));
        }
        return coreClient.createCity(req);
    }

    @PUT @Path("/cities/{id}") @RolesAllowed({ADMIN, MISSIONARY})
    public CityDto updateCity(@PathParam("id") UUID id, CreateCityRequest req) {
        if (!identity.hasRole(ADMIN)) {
            JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
            CityDto existing = coreClient.getCity(id);
            if (scope.country() == null || !scope.country().equalsIgnoreCase(existing.getCountry())) {
                throw new ForbiddenException("Ville hors de votre périmètre pays.");
            }
            req.setCountry(scope.country());
        }
        return coreClient.updateCity(id, req);
    }

    @DELETE @Path("/cities/{id}") @RolesAllowed({ADMIN, MISSIONARY})
    public void deleteCity(@PathParam("id") UUID id) {
        if (!identity.hasRole(ADMIN)) {
            JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
            CityDto existing = coreClient.getCity(id);
            if (scope.country() == null || !scope.country().equalsIgnoreCase(existing.getCountry())) {
                throw new ForbiddenException("Ville hors de votre périmètre pays.");
            }
        }
        coreClient.deleteCity(id);
    }

    // Locality leaders
    @GET @Path("/pastoral-leaderships/search") @RolesAllowed({ADMIN, MISSIONARY, PASTOR})
    public ChurchCoreClient.PastoralLeadershipPageResult searchPastoralLeaderships(
            @QueryParam("q") String q,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (scope.denied()) {
            return new ChurchCoreClient.PastoralLeadershipPageResult(List.of(), 0, page, size);
        }
        return coreClient.searchPastoralLeaderships(scope.country(), q, page, size);
    }

    @GET @Path("/pastoral-leaderships") @RolesAllowed({ADMIN, MISSIONARY, PASTOR})
    public List<PastoralLeadershipDto> listPastoralLeaderships() {
        List<PastoralLeadershipDto> all = coreClient.listPastoralLeaderships();
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (scope.denied()) {
            return List.of();
        }
        // A locality leader only sees himself
        if (scope.pastoralLeadershipId() != null) {
            return all.stream().filter(l -> scope.pastoralLeadershipId().equals(l.getId())).toList();
        }
        if (!identity.hasRole(ADMIN) && identity.hasRole(MISSIONARY) && scope.country() != null) {
            var cityIds = coreClient.listCities().stream()
                    .filter(c -> scope.country().equalsIgnoreCase(c.getCountry()))
                    .map(CityDto::getId)
                    .collect(java.util.stream.Collectors.toSet());
            return all.stream().filter(l -> cityIds.contains(l.getCityId())).toList();
        }
        return all;
    }

    @GET @Path("/pastoral-leaderships/{id}") @RolesAllowed({ADMIN, MISSIONARY, PASTOR})
    public PastoralLeadershipDto getPastoralLeadership(@PathParam("id") UUID id) { return coreClient.getPastoralLeadership(id); }

    @POST @Path("/pastoral-leaderships") @RolesAllowed({ADMIN, MISSIONARY})
    public PastoralLeadershipDto createPastoralLeadership(CreatePastoralLeadershipRequest req) { return coreClient.createPastoralLeadership(req); }

    @PUT @Path("/pastoral-leaderships/{id}") @RolesAllowed({ADMIN, MISSIONARY})
    public PastoralLeadershipDto updatePastoralLeadership(@PathParam("id") UUID id, CreatePastoralLeadershipRequest req) { return coreClient.updatePastoralLeadership(id, req); }

    @DELETE @Path("/pastoral-leaderships/{id}") @RolesAllowed({ADMIN, MISSIONARY})
    public void deletePastoralLeadership(@PathParam("id") UUID id) { coreClient.deletePastoralLeadership(id); }

    // House assemblies
    public record AssemblyStaffDto(String name, String email, List<String> roles) {
    }

    @GET @Path("/assemblies/{id}/staff") @RolesAllowed({MISSIONARY, PASTOR, SECRETARY, ASSEMBLY, REPORTER})
    public List<AssemblyStaffDto> listAssemblyStaff(@PathParam("id") UUID id) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (scope.denied()) {
            return List.of();
        }
        String targetAssemblyId = id.toString();
        return identityClient.listUsers(scope.pastoralLeadershipId()).stream()
                .filter(u -> targetAssemblyId.equals(u.assemblyId()))
                .filter(u -> u.roles() != null && (u.roles().contains(ASSEMBLY) || u.roles().contains(REPORTER)))
                .map(u -> {
                    String fullName = ((u.firstName() != null ? u.firstName() : "") + " " + (u.lastName() != null ? u.lastName() : "")).trim();
                    return new AssemblyStaffDto(fullName.isEmpty() ? u.username() : fullName, u.email(), u.roles());
                })
                .toList();
    }

    @GET @Path("/assemblies/search") @RolesAllowed({MISSIONARY, PASTOR, SECRETARY, ASSEMBLY, REPORTER, MINISTRY})
    public ChurchCoreClient.HouseAssemblyPageResult searchAssemblies(
            @QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
            @QueryParam("cityId") UUID cityId,
            @QueryParam("status") String status,
            @QueryParam("q") String q,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(pastoralLeadershipId);
        if (scope.denied()) {
            return new ChurchCoreClient.HouseAssemblyPageResult(List.of(), 0, page, size);
        }
        return coreClient.searchAssemblies(scope.pastoralLeadershipId(), scope.assemblyId(), scope.country(), cityId, status, q, page, size);
    }

    @GET @Path("/assemblies") @RolesAllowed({ADMIN, MISSIONARY, PASTOR, SECRETARY, ASSEMBLY, REPORTER, MINISTRY})
    public List<HouseAssemblyDto> listAssemblies(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(pastoralLeadershipId);
        if (scope.denied()) {
            return List.of();
        }
        return coreClient.listAssemblies(scope.pastoralLeadershipId(), scope.assemblyId(), scope.country());
    }

    @POST @Path("/assemblies") @RolesAllowed({ADMIN, PASTOR})
    public HouseAssemblyDto createAssembly(CreateHouseAssemblyRequest req) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        // A locality leader can only create assemblies within his own scope
        if (scope.pastoralLeadershipId() != null && !identity.hasRole(ADMIN)) {
            req.setPastoralLeadershipId(scope.pastoralLeadershipId());
        }
        return coreClient.createAssembly(req);
    }
}
