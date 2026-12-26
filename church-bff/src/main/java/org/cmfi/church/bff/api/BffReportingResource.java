package org.cmfi.church.bff.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchReportingClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;

@Path("/api/v1/reports")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BffReportingResource {

    @Inject
    @RestClient
    ChurchReportingClient reportingClient;

    @GET public List<Object> listReports() { return reportingClient.listReports(); }
    @POST public Object createReport(Object req) { return reportingClient.createReport(req); }
}
