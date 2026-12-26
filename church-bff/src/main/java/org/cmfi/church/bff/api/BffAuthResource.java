package org.cmfi.church.bff.api;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.Map;

@Path("/api/v1/me")
@Produces(MediaType.APPLICATION_JSON)
public class BffAuthResource {

    @Inject
    SecurityIdentity identity;

    @GET
    public Map<String, Object> me() {
        return Map.of(
                "username", identity.getPrincipal().getName(),
                "roles", identity.getRoles()
        );
    }
}
