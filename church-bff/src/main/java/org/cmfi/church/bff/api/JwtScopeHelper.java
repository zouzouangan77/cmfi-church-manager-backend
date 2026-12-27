package org.cmfi.church.bff.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.UUID;

/**
 * Resolves the effective pastoralLeadershipId from the authenticated JWT when present,
 * preventing locality leaders from bypassing scope isolation via query parameters.
 */
@ApplicationScoped
public class JwtScopeHelper {

    @Inject
    JsonWebToken jwt;

    public UUID resolvePastoralLeadershipId(UUID requestedId) {
        if (jwt != null && jwt.getClaimNames() != null && jwt.containsClaim("pastoral_leadership_id")) {
            Object claim = jwt.getClaim("pastoral_leadership_id");
            if (claim != null) {
                String value = claim.toString().trim();
                if (!value.isEmpty()) {
                    try {
                        return UUID.fromString(value);
                    } catch (IllegalArgumentException ignored) {
                        // Fall through to requestedId if claim is not a valid UUID
                    }
                }
            }
        }
        return requestedId;
    }
}
