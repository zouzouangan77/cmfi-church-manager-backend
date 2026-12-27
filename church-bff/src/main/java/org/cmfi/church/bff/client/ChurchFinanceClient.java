package org.cmfi.church.bff.client;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.List;
import java.util.UUID;

@RegisterRestClient(configKey = "church-finance")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ChurchFinanceClient {

    @GET @Path("/api/v1/finance/categories") List<Object> listCategories();
    @GET @Path("/api/v1/finance/transactions") List<Object> listTransactions(@QueryParam("scopeId") UUID scopeId);
    @POST @Path("/api/v1/finance/transactions") Object createTransaction(Object request);
    @DELETE @Path("/api/v1/finance/transactions/{id}") void deleteTransaction(@PathParam("id") UUID id);
    @GET @Path("/api/v1/finance/budgets") List<Object> listBudgets(@QueryParam("scopeId") UUID scopeId);
    @POST @Path("/api/v1/finance/budgets") Object createBudget(Object request);
}
