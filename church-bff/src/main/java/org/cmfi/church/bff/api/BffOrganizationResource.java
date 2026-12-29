package org.cmfi.church.bff.api;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchCoreClient;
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
    JwtScopeHelper scopeHelper;

    @Inject
    io.quarkus.security.identity.SecurityIdentity identity;

    // Organizations: global administration
    @GET @Path("/organizations") @RolesAllowed({ADMIN, MISSIONARY})
    public List<OrganizationDto> listOrganizations() { return coreClient.listOrganizations(); }

    @GET @Path("/organizations/{id}") @RolesAllowed({ADMIN, MISSIONARY})
    public OrganizationDto getOrganization(@PathParam("id") UUID id) { return coreClient.getOrganization(id); }

    @POST @Path("/organizations") @RolesAllowed(ADMIN)
    public OrganizationDto createOrganization(CreateOrganizationRequest req) { return coreClient.createOrganization(req); }

    @PUT @Path("/organizations/{id}") @RolesAllowed(ADMIN)
    public OrganizationDto updateOrganization(@PathParam("id") UUID id, CreateOrganizationRequest req) { return coreClient.updateOrganization(id, req); }

    @DELETE @Path("/organizations/{id}") @RolesAllowed(ADMIN)
    public void deleteOrganization(@PathParam("id") UUID id) { coreClient.deleteOrganization(id); }

    // Cities: reference data needed by every form (assemblies, activities...), read open to authenticated users
    @GET @Path("/cities") @RolesAllowed("**")
    public List<CityDto> listCities() { return coreClient.listCities(); }

    @GET @Path("/cities/{id}") @RolesAllowed("**")
    public CityDto getCity(@PathParam("id") UUID id) { return coreClient.getCity(id); }

    @POST @Path("/cities") @RolesAllowed(ADMIN)
    public CityDto createCity(CreateCityRequest req) { return coreClient.createCity(req); }

    @PUT @Path("/cities/{id}") @RolesAllowed(ADMIN)
    public CityDto updateCity(@PathParam("id") UUID id, CreateCityRequest req) { return coreClient.updateCity(id, req); }

    @DELETE @Path("/cities/{id}") @RolesAllowed(ADMIN)
    public void deleteCity(@PathParam("id") UUID id) { coreClient.deleteCity(id); }

    // Locality leaders
    @GET @Path("/pastoral-leaderships/search") @RolesAllowed({ADMIN, MISSIONARY, PASTOR})
    public ChurchCoreClient.PastoralLeadershipPageResult searchPastoralLeaderships(
            @QueryParam("q") String q,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        return coreClient.searchPastoralLeaderships(q, page, size);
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
    @GET @Path("/assemblies/search") @RolesAllowed({MISSIONARY, PASTOR, SECRETARY, ASSEMBLY, REPORTER, MINISTRY})
    public ChurchCoreClient.HouseAssemblyPageResult searchAssemblies(
            @QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
            @QueryParam("q") String q,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size) {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(pastoralLeadershipId);
        if (scope.denied()) {
            return new ChurchCoreClient.HouseAssemblyPageResult(List.of(), 0, page, size);
        }
        return coreClient.searchAssemblies(scope.pastoralLeadershipId(), scope.assemblyId(), scope.country(), q, page, size);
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
