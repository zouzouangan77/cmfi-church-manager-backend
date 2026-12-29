package org.cmfi.church.core.members;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.cmfi.church.core.contract.model.CreateMemberRequest;
import org.cmfi.church.core.contract.model.DiscipleshipHandoverRequest;
import org.cmfi.church.core.contract.model.MemberDto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Path("/api/v1/members")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MemberResource {

    public record MemberPageResult(List<MemberDto> items, long total, int page, int size) {
    }

    @GET
    @Path("/search")
    public MemberPageResult searchMembers(
            @jakarta.ws.rs.QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
            @jakarta.ws.rs.QueryParam("assemblyId") UUID assemblyId,
            @jakarta.ws.rs.QueryParam("cityId") UUID cityId,
            @jakarta.ws.rs.QueryParam("country") String country,
            @jakarta.ws.rs.QueryParam("ministryId") UUID ministryId,
            @jakarta.ws.rs.QueryParam("memberId") UUID memberId,
            @jakarta.ws.rs.QueryParam("q") String q,
            @jakarta.ws.rs.QueryParam("status") String status,
            @jakarta.ws.rs.QueryParam("page") @jakarta.ws.rs.DefaultValue("0") int page,
            @jakarta.ws.rs.QueryParam("size") @jakarta.ws.rs.DefaultValue("10") int size) {
        int safeSize = Math.max(1, Math.min(size, 100));
        int safePage = Math.max(0, page);

        StringBuilder query = new StringBuilder("1 = 1");
        java.util.Map<String, Object> params = new java.util.HashMap<>();

        if (memberId != null) {
            query.append(" and id = :memberId");
            params.put("memberId", memberId);
        }
        List<UUID> assemblyIds = org.cmfi.church.core.organization.HouseAssemblyEntity.scopedIds(pastoralLeadershipId, assemblyId, country);
        if (assemblyIds != null) {
            if (assemblyIds.isEmpty()) {
                return new MemberPageResult(List.of(), 0, safePage, safeSize);
            }
            query.append(" and currentAssemblyId in :assemblyIds");
            params.put("assemblyIds", assemblyIds);
        }
        if (cityId != null) {
            List<UUID> cityAssemblyIds = org.cmfi.church.core.organization.HouseAssemblyEntity
                    .<org.cmfi.church.core.organization.HouseAssemblyEntity>list("cityId", cityId)
                    .stream().map(a -> a.id).toList();
            if (cityAssemblyIds.isEmpty()) {
                return new MemberPageResult(List.of(), 0, safePage, safeSize);
            }
            query.append(" and currentAssemblyId in :cityAssemblyIds");
            params.put("cityAssemblyIds", cityAssemblyIds);
        }
        if (ministryId != null) {
            List<UUID> ministryMemberIds = org.cmfi.church.core.ministries.MemberAssignmentEntity
                    .<org.cmfi.church.core.ministries.MemberAssignmentEntity>list("ministryId", ministryId)
                    .stream().map(a -> a.memberId).distinct().toList();
            if (ministryMemberIds.isEmpty()) {
                return new MemberPageResult(List.of(), 0, safePage, safeSize);
            }
            query.append(" and id in :ministryMemberIds");
            params.put("ministryMemberIds", ministryMemberIds);
        }
        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            query.append(" and ecclesiasticalStatus = :status");
            params.put("status", status.trim());
        }
        if (q != null && !q.isBlank()) {
            query.append(" and (lower(firstName) like :q or lower(lastName) like :q)");
            params.put("q", "%" + q.trim().toLowerCase() + "%");
        }

        io.quarkus.hibernate.orm.panache.PanacheQuery<MemberEntity> panacheQuery =
                MemberEntity.find(query + " order by lastName asc, firstName asc", params);
        long total = panacheQuery.count();
        List<MemberDto> items = panacheQuery.page(io.quarkus.panache.common.Page.of(safePage, safeSize))
                .list().stream().map(this::toDto).toList();
        return new MemberPageResult(items, total, safePage, safeSize);
    }

    @GET
    public List<MemberDto> listMembers(@jakarta.ws.rs.QueryParam("pastoralLeadershipId") UUID pastoralLeadershipId,
                                       @jakarta.ws.rs.QueryParam("assemblyId") UUID assemblyId,
                                       @jakarta.ws.rs.QueryParam("country") String country,
                                       @jakarta.ws.rs.QueryParam("ministryId") UUID ministryId,
                                       @jakarta.ws.rs.QueryParam("memberId") UUID memberId) {
        if (memberId != null) {
            return MemberEntity.<MemberEntity>list("id", memberId).stream().map(this::toDto).toList();
        }
        List<UUID> assemblyIds = org.cmfi.church.core.organization.HouseAssemblyEntity.scopedIds(pastoralLeadershipId, assemblyId, country);
        if (ministryId != null) {
            List<UUID> ministryMemberIds = org.cmfi.church.core.ministries.MemberAssignmentEntity
                    .<org.cmfi.church.core.ministries.MemberAssignmentEntity>list("ministryId", ministryId)
                    .stream().map(a -> a.memberId).distinct().toList();
            if (ministryMemberIds.isEmpty()) {
                return List.of();
            }
            List<MemberEntity> list = assemblyIds == null
                    ? MemberEntity.list("id in ?1", ministryMemberIds)
                    : (assemblyIds.isEmpty() ? List.of() : MemberEntity.list("id in ?1 and currentAssemblyId in ?2", ministryMemberIds, assemblyIds));
            return list.stream().map(this::toDto).toList();
        }
        List<MemberEntity> list;
        if (assemblyIds == null) {
            list = MemberEntity.listAll();
        } else {
            list = assemblyIds.isEmpty() ? List.of() : MemberEntity.list("currentAssemblyId in ?1", assemblyIds);
        }
        return list.stream().map(this::toDto).toList();
    }

    @POST
    @Transactional
    public Response createMember(CreateMemberRequest request) {
        MemberEntity entity = new MemberEntity();
        entity.id = UUID.randomUUID();
        entity.firstName = request.getFirstName();
        entity.lastName = request.getLastName();
        entity.phone = request.getPhone();
        entity.address = request.getAddress();
        entity.currentAssemblyId = request.getCurrentAssemblyId();
        entity.currentDisciplerId = request.getCurrentDisciplerId();
        if (request.getEcclesiasticalStatus() != null) {
            entity.ecclesiasticalStatus = request.getEcclesiasticalStatus();
        }
        entity.persist();

        if (entity.currentDisciplerId != null) {
            MemberDiscipleshipHistoryEntity history = new MemberDiscipleshipHistoryEntity();
            history.id = UUID.randomUUID();
            history.discipleId = entity.id;
            history.disciplerId = entity.currentDisciplerId;
            history.startDate = LocalDate.now();
            history.status = "ACTIVE";
            history.persist();
        }

        return Response.status(Response.Status.CREATED).entity(toDto(entity)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public MemberDto updateMember(@PathParam("id") UUID id, CreateMemberRequest request) {
        MemberEntity entity = MemberEntity.findById(id);
        if (entity == null) {
            throw new NotFoundException("Member not found");
        }
        entity.firstName = request.getFirstName();
        entity.lastName = request.getLastName();
        entity.phone = request.getPhone();
        entity.address = request.getAddress();
        entity.currentAssemblyId = request.getCurrentAssemblyId();
        entity.currentDisciplerId = request.getCurrentDisciplerId();
        if (request.getEcclesiasticalStatus() != null) {
            entity.ecclesiasticalStatus = request.getEcclesiasticalStatus();
        }
        return toDto(entity);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deleteMember(@PathParam("id") UUID id) {
        MemberDiscipleshipHistoryEntity.delete("discipleId = ?1 or disciplerId = ?1", id);
        if (!MemberEntity.deleteById(id)) {
            throw new NotFoundException("Member not found");
        }
    }

    @POST
    @Path("/{memberId}/discipleship/handover")
    @Transactional
    public void handoverDisciple(
            @PathParam("memberId") UUID memberId,
            DiscipleshipHandoverRequest request) {
        if (request == null || request.getNewDisciplerId() == null) {
            throw new BadRequestException("newDisciplerId is required");
        }
        if (memberId.equals(request.getNewDisciplerId())) {
            throw new BadRequestException("A member cannot be their own discipler");
        }

        MemberEntity disciple = MemberEntity.findById(memberId);
        if (disciple == null) {
            throw new NotFoundException("Disciple not found");
        }
        if (MemberEntity.findById(request.getNewDisciplerId()) == null) {
            throw new NotFoundException("New discipler not found");
        }

        LocalDate today = LocalDate.now();
        MemberDiscipleshipHistoryEntity active = MemberDiscipleshipHistoryEntity
                .find("discipleId = ?1 and status = 'ACTIVE'", memberId)
                .firstResult();
        if (active != null) {
            active.status = "HANDED_OVER";
            active.endDate = today;
            active.handoverReason = request.getReason();
        }

        disciple.currentDisciplerId = request.getNewDisciplerId();

        MemberDiscipleshipHistoryEntity next = new MemberDiscipleshipHistoryEntity();
        next.id = UUID.randomUUID();
        next.discipleId = memberId;
        next.disciplerId = request.getNewDisciplerId();
        next.startDate = today;
        next.status = "ACTIVE";
        next.persist();
    }

    private MemberDto toDto(MemberEntity entity) {
        MemberDto dto = new MemberDto();
        dto.setId(entity.id);
        dto.setFirstName(entity.firstName);
        dto.setLastName(entity.lastName);
        dto.setPhone(entity.phone);
        dto.setAddress(entity.address);
        dto.setCurrentAssemblyId(entity.currentAssemblyId);
        dto.setCurrentDisciplerId(entity.currentDisciplerId);
        dto.setEcclesiasticalStatus(entity.ecclesiasticalStatus);
        return dto;
    }
}
