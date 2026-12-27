package org.cmfi.church.bff.api;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchReportingClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;

import static org.cmfi.church.bff.api.Roles.*;

@Path("/api/v1/reports")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BffReportingResource {

    @Inject
    @RestClient
    ChurchReportingClient reportingClient;

    @GET @RolesAllowed({ADMIN, MISSIONARY, PASTOR, TREASURER})
    public List<Object> listReports() { return reportingClient.listReports(); }

    @POST @RolesAllowed({PASTOR, TREASURER})
    public Object createReport(Object req) { return reportingClient.createReport(req); }
}
