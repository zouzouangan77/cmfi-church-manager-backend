package org.cmfi.church.bff.client;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.List;

@RegisterRestClient(configKey = "church-reporting")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ChurchReportingClient {

    @GET @Path("/api/v1/reports") List<Object> listReports();
    @POST @Path("/api/v1/reports") Object createReport(Object request);
}
