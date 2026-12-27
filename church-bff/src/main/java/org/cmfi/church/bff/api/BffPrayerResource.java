package org.cmfi.church.bff.api;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchCoreClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.UUID;

import static org.cmfi.church.bff.api.Roles.*;

@Path("/api/v1")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({ADMIN, MISSIONARY, PASTOR, SECRETARY, ASSEMBLY, MEMBER})
public class BffPrayerResource {

    @Inject
    @RestClient
    ChurchCoreClient coreClient;

    @GET @Path("/prayer-requests")
    public List<Object> listPrayerRequests() { return coreClient.listPrayerRequests(); }

    @POST @Path("/prayer-requests") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY, MEMBER})
    public Object createPrayerRequest(Object req) { return coreClient.createPrayerRequest(req); }

    @GET @Path("/prayer-requests/{id}/updates")
    public List<Object> listUpdates(@PathParam("id") UUID id) { return coreClient.listPrayerUpdates(id); }

    @POST @Path("/prayer-requests/{id}/updates") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY})
    public Object addUpdate(@PathParam("id") UUID id, Object req) { return coreClient.addPrayerUpdate(id, req); }

    @GET @Path("/testimonies")
    public List<Object> listTestimonies() { return coreClient.listTestimonies(); }

    @POST @Path("/testimonies") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY, MEMBER})
    public Object createTestimony(Object req) { return coreClient.createTestimony(req); }

    @GET @Path("/thanksgivings")
    public List<Object> listThanksgivings() { return coreClient.listThanksgivings(); }

    @POST @Path("/thanksgivings") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY, MEMBER})
    public Object createThanksgiving(Object req) { return coreClient.createThanksgiving(req); }

    @GET @Path("/prayer-slots")
    public List<Object> listPrayerSlots() { return coreClient.listPrayerSlots(); }

    @POST @Path("/prayer-slots") @RolesAllowed({PASTOR, SECRETARY, ASSEMBLY, MEMBER})
    public Object createPrayerSlot(Object req) { return coreClient.createPrayerSlot(req); }
}
