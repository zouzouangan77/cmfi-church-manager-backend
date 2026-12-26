package org.cmfi.church.bff.api;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchFinanceClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.UUID;

@Path("/api/v1/finance")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BffFinanceResource {

    @Inject
    @RestClient
    ChurchFinanceClient financeClient;

    @GET @Path("/categories") public List<Object> listCategories() { return financeClient.listCategories(); }
    @GET @Path("/transactions") public List<Object> listTransactions() { return financeClient.listTransactions(); }
    @POST @Path("/transactions") public Object createTransaction(Object req) { return financeClient.createTransaction(req); }
    @DELETE @Path("/transactions/{id}") public void deleteTransaction(@PathParam("id") UUID id) { financeClient.deleteTransaction(id); }
    @GET @Path("/budgets") public List<Object> listBudgets() { return financeClient.listBudgets(); }
    @POST @Path("/budgets") public Object createBudget(Object req) { return financeClient.createBudget(req); }
}
