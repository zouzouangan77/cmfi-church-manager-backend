package org.cmfi.church.core.evangelism;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Path("/api/v1/evangelism")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EvangelismResource {

    @GET
    @Path("/actions")
    public List<EvangelismActionEntity> listActions(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
                                                    @QueryParam("assemblyId") UUID assemblyId,
                                                    @QueryParam("country") String country) {
        List<UUID> assemblyIds = org.cmfi.church.core.organization.HouseAssemblyEntity.scopedIds(pastoralLeadershipId, assemblyId, country);
        if (assemblyIds == null) {
            return EvangelismActionEntity.listAll();
        }
        return assemblyIds.isEmpty() ? List.of() : EvangelismActionEntity.list("organizingAssemblyId in ?1", assemblyIds);
    }

    @POST
    @Path("/actions")
    @Transactional
    public Response createAction(EvangelismActionEntity request) {
        EvangelismActionEntity entity = new EvangelismActionEntity();
        entity.id = UUID.randomUUID();
        entity.organizingAssemblyId = request.organizingAssemblyId;
        entity.leaderMemberId = request.leaderMemberId;
        entity.actionDate = request.actionDate != null ? request.actionDate : java.time.LocalDate.now();
        entity.location = request.location;
        entity.actionType = request.actionType != null ? request.actionType : "EBL";
        entity.peopleMetCount = request.peopleMetCount;
        entity.newContactsCount = request.newContactsCount;
        entity.summary = request.summary;
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(entity).build();
    }

    @GET
    @Path("/contacts")
    public List<EvangelismContactEntity> listContacts(@QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
                                                      @QueryParam("assemblyId") UUID assemblyId,
                                                      @QueryParam("country") String country) {
        List<UUID> assemblyIds = org.cmfi.church.core.organization.HouseAssemblyEntity.scopedIds(pastoralLeadershipId, assemblyId, country);
        if (assemblyIds == null) {
            return EvangelismContactEntity.listAll();
        }
        if (assemblyIds.isEmpty()) {
            return List.of();
        }
        List<UUID> actionIds = EvangelismActionEntity.<EvangelismActionEntity>list("organizingAssemblyId in ?1", assemblyIds)
                .stream().map(a -> a.id).toList();
        return actionIds.isEmpty() ? List.of() : EvangelismContactEntity.list("actionId in ?1", actionIds);
    }

    @POST
    @Path("/contacts")
    @Transactional
    public Response createContact(EvangelismContactEntity request) {
        EvangelismContactEntity entity = new EvangelismContactEntity();
        entity.id = UUID.randomUUID();
        entity.actionId = request.actionId;
        entity.firstName = request.firstName;
        entity.lastName = request.lastName != null ? request.lastName : "";
        entity.phone = request.phone;
        entity.consentRecorded = request.consentRecorded;
        entity.status = request.status != null ? request.status : "TO_CONTACT";
        entity.notes = request.notes;
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(entity).build();
    }

    @POST
    @Path("/contacts/{id}/status")
    @Transactional
    public EvangelismContactEntity updateStatus(@PathParam("id") UUID id, Map<String, String> body) {
        EvangelismContactEntity entity = EvangelismContactEntity.findById(id);
        if (entity == null) throw new NotFoundException("Contact not found");
        String status = body.get("status");
        if (status != null && !status.isBlank()) {
            entity.status = status;
        }
        return entity;
    }
}
