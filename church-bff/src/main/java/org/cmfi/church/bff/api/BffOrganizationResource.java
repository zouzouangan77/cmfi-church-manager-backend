package org.cmfi.church.bff.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchCoreClient;
import org.cmfi.church.core.contract.model.*;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.UUID;

@Path("/api/v1")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BffOrganizationResource {

    @Inject
    @RestClient
    ChurchCoreClient coreClient;

    @Inject
    JwtScopeHelper scopeHelper;

    @GET @Path("/organizations") public List<OrganizationDto> listOrganizations() { return coreClient.listOrganizations(); }
    @GET @Path("/organizations/{id}") public OrganizationDto getOrganization(@PathParam("id") UUID id) { return coreClient.getOrganization(id); }
    @POST @Path("/organizations") public OrganizationDto createOrganization(CreateOrganizationRequest req) { return coreClient.createOrganization(req); }
    @PUT @Path("/organizations/{id}") public OrganizationDto updateOrganization(@PathParam("id") UUID id, CreateOrganizationRequest req) { return coreClient.updateOrganization(id, req); }
    @DELETE @Path("/organizations/{id}") public void deleteOrganization(@PathParam("id") UUID id) { coreClient.deleteOrganization(id); }

    @GET @Path("/cities") public List<CityDto> listCities() { return coreClient.listCities(); }
    @GET @Path("/cities/{id}") public CityDto getCity(@PathParam("id") UUID id) { return coreClient.getCity(id); }
    @POST @Path("/cities") public CityDto createCity(CreateCityRequest req) { return coreClient.createCity(req); }
    @PUT @Path("/cities/{id}") public CityDto updateCity(@PathParam("id") UUID id, CreateCityRequest req) { return coreClient.updateCity(id, req); }
    @DELETE @Path("/cities/{id}") public void deleteCity(@PathParam("id") UUID id) { coreClient.deleteCity(id); }

    @GET @Path("/pastoral-leaderships") public List<PastoralLeadershipDto> listPastoralLeaderships() { return coreClient.listPastoralLeaderships(); }
    @GET @Path("/pastoral-leaderships/{id}") public PastoralLeadershipDto getPastoralLeadership(@PathParam("id") UUID id) { return coreClient.getPastoralLeadership(id); }
    @POST @Path("/pastoral-leaderships") public PastoralLeadershipDto createPastoralLeadership(CreatePastoralLeadershipRequest req) { return coreClient.createPastoralLeadership(req); }
    @PUT @Path("/pastoral-leaderships/{id}") public PastoralLeadershipDto updatePastoralLeadership(@PathParam("id") UUID id, CreatePastoralLeadershipRequest req) { return coreClient.updatePastoralLeadership(id, req); }
    @DELETE @Path("/pastoral-leaderships/{id}") public void deletePastoralLeadership(@PathParam("id") UUID id) { coreClient.deletePastoralLeadership(id); }

    @GET @Path("/assemblies") public List<HouseAssemblyDto> listAssemblies(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId) { return coreClient.listAssemblies(scopeHelper.resolvePastoralLeadershipId(pastoralLeadershipId)); }
    @POST @Path("/assemblies") public HouseAssemblyDto createAssembly(CreateHouseAssemblyRequest req) { return coreClient.createAssembly(req); }
}
