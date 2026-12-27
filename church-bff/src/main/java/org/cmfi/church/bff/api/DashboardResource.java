package org.cmfi.church.bff.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchCoreClient;
import org.cmfi.church.bff.contract.model.DashboardSummaryDto;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@Path("/api/v1/dashboard")
@Produces(MediaType.APPLICATION_JSON)
public class DashboardResource {

    @Inject
    @RestClient
    ChurchCoreClient coreClient;

    @Inject
    JwtScopeHelper scopeHelper;

    @GET
    @Path("/summary")
    @jakarta.annotation.security.RolesAllowed({Roles.ADMIN, Roles.MISSIONARY, Roles.PASTOR, Roles.SECRETARY, Roles.ASSEMBLY, Roles.REPORTER, Roles.TREASURER, Roles.MINISTRY, Roles.EVENTS, Roles.MEMBER})
    public DashboardSummaryDto getSummary() {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        int membersCount = scope.denied()
                ? 0
                : coreClient.listMembers(scope.pastoralLeadershipId(), scope.assemblyId(), scope.country(), scope.ministryId(), scope.memberId()).size();
        DashboardSummaryDto dto = new DashboardSummaryDto();
        dto.setActiveMembersCount(membersCount);
        dto.setPendingReportsCount(0);
        dto.setActivePrayerRequestsCount(0);
        dto.setAverageAttendanceRate(0.0);
        return dto;
    }
}
