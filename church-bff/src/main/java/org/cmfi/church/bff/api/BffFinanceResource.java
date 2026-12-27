package org.cmfi.church.bff.api;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.cmfi.church.bff.client.ChurchFinanceClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.UUID;

import static org.cmfi.church.bff.api.Roles.*;

@Path("/api/v1/finance")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BffFinanceResource {

    @Inject
    @RestClient
    ChurchFinanceClient financeClient;

    @Inject
    JwtScopeHelper scopeHelper;

    // Categories are needed by the entry form (assembly leaders enter their offerings)
    @GET @Path("/categories") @RolesAllowed({ADMIN, MISSIONARY, PASTOR, ASSEMBLY, TREASURER})
    public List<Object> listCategories() { return financeClient.listCategories(); }

    @GET @Path("/transactions") @RolesAllowed({ADMIN, MISSIONARY, PASTOR, TREASURER})
    public List<Object> listTransactions() {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (scope.denied()) return List.of();
        UUID scopeId = scope.assemblyId() != null ? scope.assemblyId() : scope.pastoralLeadershipId();
        return financeClient.listTransactions(scopeId);
    }

    @POST @Path("/transactions") @RolesAllowed({PASTOR, ASSEMBLY, TREASURER})
    public Object createTransaction(Object req) { return financeClient.createTransaction(req); }

    @DELETE @Path("/transactions/{id}") @RolesAllowed(TREASURER)
    public void deleteTransaction(@PathParam("id") UUID id) { financeClient.deleteTransaction(id); }

    @GET @Path("/budgets") @RolesAllowed({ADMIN, MISSIONARY, PASTOR, TREASURER})
    public List<Object> listBudgets() {
        JwtScopeHelper.Scope scope = scopeHelper.resolve(null);
        if (scope.denied()) return List.of();
        UUID scopeId = scope.assemblyId() != null ? scope.assemblyId() : scope.pastoralLeadershipId();
        return financeClient.listBudgets(scopeId);
    }

    @POST @Path("/budgets") @RolesAllowed(TREASURER)
    public Object createBudget(Object req) { return financeClient.createBudget(req); }
}
