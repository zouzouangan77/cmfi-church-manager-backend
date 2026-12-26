package org.cmfi.church.bff.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchCoreClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.UUID;

@Path("/api/v1/evangelism")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BffEvangelismResource {

    @Inject
    @RestClient
    ChurchCoreClient coreClient;

    @GET @Path("/actions") public List<Object> listActions() { return coreClient.listEvangelismActions(); }
    @POST @Path("/actions") public Object createAction(Object req) { return coreClient.createEvangelismAction(req); }
    @GET @Path("/contacts") public List<Object> listContacts() { return coreClient.listEvangelismContacts(); }
    @POST @Path("/contacts") public Object createContact(Object req) { return coreClient.createEvangelismContact(req); }
    @POST @Path("/contacts/{id}/status") public Object updateStatus(@PathParam("id") UUID id, Object body) { return coreClient.updateEvangelismStatus(id, body); }
}
