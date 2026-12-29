package org.cmfi.church.bff.client;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.core.contract.model.*;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.List;
import java.util.UUID;

@RegisterRestClient(configKey = "church-core")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ChurchCoreClient {

    // Organizations
    @GET @Path("/api/v1/organizations") List<OrganizationDto> listOrganizations();
    @GET @Path("/api/v1/organizations/{id}") OrganizationDto getOrganization(@PathParam("id") UUID id);
    @POST @Path("/api/v1/organizations") OrganizationDto createOrganization(CreateOrganizationRequest request);
    @PUT @Path("/api/v1/organizations/{id}") OrganizationDto updateOrganization(@PathParam("id") UUID id, CreateOrganizationRequest request);
    @DELETE @Path("/api/v1/organizations/{id}") void deleteOrganization(@PathParam("id") UUID id);

    // Cities
    @GET @Path("/api/v1/cities") List<CityDto> listCities();
    @GET @Path("/api/v1/cities/{id}") CityDto getCity(@PathParam("id") UUID id);
    @POST @Path("/api/v1/cities") CityDto createCity(CreateCityRequest request);
    @PUT @Path("/api/v1/cities/{id}") CityDto updateCity(@PathParam("id") UUID id, CreateCityRequest request);
    @DELETE @Path("/api/v1/cities/{id}") void deleteCity(@PathParam("id") UUID id);

    // Pastoral Leaderships
    record PastoralLeadershipPageResult(List<PastoralLeadershipDto> items, long total, int page, int size) {
    }

    @GET @Path("/api/v1/pastoral-leaderships/search")
    PastoralLeadershipPageResult searchPastoralLeaderships(@QueryParam("country") String country, @QueryParam("q") String q, @QueryParam("page") int page, @QueryParam("size") int size);

    @GET @Path("/api/v1/pastoral-leaderships") List<PastoralLeadershipDto> listPastoralLeaderships();
    @GET @Path("/api/v1/pastoral-leaderships/{id}") PastoralLeadershipDto getPastoralLeadership(@PathParam("id") UUID id);
    @POST @Path("/api/v1/pastoral-leaderships") PastoralLeadershipDto createPastoralLeadership(CreatePastoralLeadershipRequest request);
    @PUT @Path("/api/v1/pastoral-leaderships/{id}") PastoralLeadershipDto updatePastoralLeadership(@PathParam("id") UUID id, CreatePastoralLeadershipRequest request);
    @DELETE @Path("/api/v1/pastoral-leaderships/{id}") void deletePastoralLeadership(@PathParam("id") UUID id);

    // House Assemblies
    record HouseAssemblyPageResult(List<HouseAssemblyDto> items, long total, int page, int size) {
    }

    @GET @Path("/api/v1/assemblies/search")
    HouseAssemblyPageResult searchAssemblies(
            @QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
            @QueryParam("assemblyId") UUID assemblyId,
            @QueryParam("country") String country,
            @QueryParam("cityId") UUID cityId,
            @QueryParam("status") String status,
            @QueryParam("q") String q,
            @QueryParam("page") int page,
            @QueryParam("size") int size);

    @GET @Path("/api/v1/assemblies") List<HouseAssemblyDto> listAssemblies(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId, @QueryParam("assemblyId") UUID assemblyId, @QueryParam("country") String country);
    @POST @Path("/api/v1/assemblies") HouseAssemblyDto createAssembly(CreateHouseAssemblyRequest request);

    // Members & Discipleship
    record MemberPageResult(List<MemberDto> items, long total, int page, int size) {
    }

    @GET @Path("/api/v1/members/search")
    MemberPageResult searchMembers(
            @QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
            @QueryParam("assemblyId") UUID assemblyId,
            @QueryParam("cityId") UUID cityId,
            @QueryParam("country") String country,
            @QueryParam("ministryId") UUID ministryId,
            @QueryParam("memberId") UUID memberId,
            @QueryParam("q") String q,
            @QueryParam("status") String status,
            @QueryParam("page") int page,
            @QueryParam("size") int size);

    @GET @Path("/api/v1/members") List<MemberDto> listMembers(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId, @QueryParam("assemblyId") UUID assemblyId, @QueryParam("country") String country, @QueryParam("ministryId") UUID ministryId, @QueryParam("memberId") UUID memberId);
    @POST @Path("/api/v1/members") MemberDto createMember(CreateMemberRequest request);
    @PUT @Path("/api/v1/members/{id}") MemberDto updateMember(@PathParam("id") UUID id, CreateMemberRequest request);
    @DELETE @Path("/api/v1/members/{id}") void deleteMember(@PathParam("id") UUID id);
    @POST @Path("/api/v1/members/{memberId}/discipleship/handover") void handoverDisciple(@PathParam("memberId") UUID memberId, DiscipleshipHandoverRequest request);

    // Ministries
    @GET @Path("/api/v1/ministries") List<MinistryDto> listMinistries();
    @GET @Path("/api/v1/ministries/{id}") MinistryDto getMinistry(@PathParam("id") UUID id);
    @POST @Path("/api/v1/ministries") MinistryDto createMinistry(CreateMinistryRequest request);
    @PUT @Path("/api/v1/ministries/{id}") MinistryDto updateMinistry(@PathParam("id") UUID id, CreateMinistryRequest request);
    @DELETE @Path("/api/v1/ministries/{id}") void deleteMinistry(@PathParam("id") UUID id);

    // Assignments
    @GET @Path("/api/v1/assignments") List<MemberAssignmentDto> listAssignments(@QueryParam("ministryId") UUID ministryId);
    @POST @Path("/api/v1/assignments") MemberAssignmentDto createAssignment(CreateMemberAssignmentRequest request);
    @POST @Path("/api/v1/assignments/{id}/approve") MemberAssignmentDto approveAssignment(@PathParam("id") UUID id);
    @DELETE @Path("/api/v1/assignments/{id}") void deleteAssignment(@PathParam("id") UUID id);

    // Activities & Reports
    @GET @Path("/api/v1/activities") List<ActivityDto> listActivities(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId, @QueryParam("assemblyId") UUID assemblyId, @QueryParam("country") String country);
    @POST @Path("/api/v1/activities") ActivityDto createActivity(CreateActivityRequest request);
    @POST @Path("/api/v1/activities/{id}/report/submit") ActivityDto submitActivityReport(@PathParam("id") UUID id);
    @POST @Path("/api/v1/activities/{id}/report/validate") ActivityDto validateActivityReport(@PathParam("id") UUID id);

    // Absence Alerts & Pastoral Visits
    @GET @Path("/api/v1/absence-alerts") List<Object> listAbsenceAlerts(@QueryParam("memberId") UUID memberId, @QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId, @QueryParam("assemblyId") UUID assemblyId, @QueryParam("country") String country);
    @POST @Path("/api/v1/absence-alerts/{id}/resolve") Object resolveAbsenceAlert(@PathParam("id") UUID id);
    @GET @Path("/api/v1/pastoral-visits") List<Object> listPastoralVisits(@QueryParam("memberId") UUID memberId, @QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId, @QueryParam("assemblyId") UUID assemblyId, @QueryParam("country") String country);
    @POST @Path("/api/v1/pastoral-visits") Object createPastoralVisit(Object request);

    // Prayer, Testimonies & Thanksgivings
    @GET @Path("/api/v1/prayer-requests") List<Object> listPrayerRequests(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId, @QueryParam("assemblyId") UUID assemblyId, @QueryParam("country") String country);
    @POST @Path("/api/v1/prayer-requests") Object createPrayerRequest(Object request);
    @GET @Path("/api/v1/prayer-requests/{id}/updates") List<Object> listPrayerUpdates(@PathParam("id") UUID id);
    @POST @Path("/api/v1/prayer-requests/{id}/updates") Object addPrayerUpdate(@PathParam("id") UUID id, Object request);
    @GET @Path("/api/v1/testimonies") List<Object> listTestimonies(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId, @QueryParam("assemblyId") UUID assemblyId, @QueryParam("country") String country);
    @POST @Path("/api/v1/testimonies") Object createTestimony(Object request);
    @GET @Path("/api/v1/thanksgivings") List<Object> listThanksgivings(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId, @QueryParam("assemblyId") UUID assemblyId, @QueryParam("country") String country);
    @POST @Path("/api/v1/thanksgivings") Object createThanksgiving(Object request);
    @GET @Path("/api/v1/prayer-slots") List<Object> listPrayerSlots(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId, @QueryParam("assemblyId") UUID assemblyId, @QueryParam("country") String country);
    @POST @Path("/api/v1/prayer-slots") Object createPrayerSlot(Object request);

    // Events
    @GET @Path("/api/v1/events") List<Object> listEvents();
    @POST @Path("/api/v1/events") Object createEvent(Object request);
    @GET @Path("/api/v1/events/{eventId}/teams") List<Object> listEventTeams(@PathParam("eventId") UUID eventId);
    @POST @Path("/api/v1/events/{eventId}/teams") Object createEventTeam(@PathParam("eventId") UUID eventId, Object request);

    // Evangelism
    @GET @Path("/api/v1/evangelism/actions") List<Object> listEvangelismActions(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId, @QueryParam("assemblyId") UUID assemblyId, @QueryParam("country") String country);
    @POST @Path("/api/v1/evangelism/actions") Object createEvangelismAction(Object request);
    @GET @Path("/api/v1/evangelism/contacts") List<Object> listEvangelismContacts(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId, @QueryParam("assemblyId") UUID assemblyId, @QueryParam("country") String country);
    @POST @Path("/api/v1/evangelism/contacts") Object createEvangelismContact(Object request);
    @POST @Path("/api/v1/evangelism/contacts/{id}/status") Object updateEvangelismStatus(@PathParam("id") UUID id, Object body);
}
