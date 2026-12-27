package org.cmfi.church.finance;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Path("/api/v1/finance")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FinanceResource {

    private static final UUID SYSTEM_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @GET
    @Path("/categories")
    public List<FinancialCategoryEntity> listCategories() {
        return FinancialCategoryEntity.listAll();
    }

    @GET
    @Path("/transactions")
    public List<FinancialTransactionEntity> listTransactions(@QueryParam("scopeId") UUID scopeId) {
        if (scopeId != null) {
            return FinancialTransactionEntity.list("scopeId", scopeId);
        }
        return FinancialTransactionEntity.listAll();
    }

    @POST
    @Path("/transactions")
    @Transactional
    public Response createTransaction(FinancialTransactionEntity request) {
        FinancialTransactionEntity entity = new FinancialTransactionEntity();
        entity.id = UUID.randomUUID();
        entity.scopeType = request.scopeType != null ? request.scopeType : "ASSEMBLY";
        entity.scopeId = request.scopeId != null ? request.scopeId : SYSTEM_USER_ID;
        entity.categoryId = request.categoryId;
        entity.transactionType = request.transactionType;
        entity.amount = request.amount;
        entity.currency = request.currency != null ? request.currency : "EUR";
        entity.transactionDate = request.transactionDate != null ? request.transactionDate : LocalDate.now();
        entity.receiptUrl = request.receiptUrl;
        entity.description = request.description;
        entity.recordedByUserId = request.recordedByUserId != null ? request.recordedByUserId : SYSTEM_USER_ID;
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(entity).build();
    }

    @DELETE
    @Path("/transactions/{id}")
    @Transactional
    public void deleteTransaction(@PathParam("id") UUID id) {
        if (!FinancialTransactionEntity.deleteById(id)) {
            throw new NotFoundException("Transaction not found");
        }
    }

    @GET
    @Path("/budgets")
    public List<BudgetEntity> listBudgets(@QueryParam("scopeId") UUID scopeId) {
        if (scopeId != null) {
            return BudgetEntity.list("scopeId", scopeId);
        }
        return BudgetEntity.listAll();
    }

    @POST
    @Path("/budgets")
    @Transactional
    public Response createBudget(BudgetEntity request) {
        BudgetEntity entity = new BudgetEntity();
        entity.id = UUID.randomUUID();
        entity.scopeType = request.scopeType != null ? request.scopeType : "CITY";
        entity.scopeId = request.scopeId != null ? request.scopeId : SYSTEM_USER_ID;
        entity.periodLabel = request.periodLabel;
        entity.plannedAmount = request.plannedAmount;
        entity.persist();
        return Response.status(Response.Status.CREATED).entity(entity).build();
    }
}
