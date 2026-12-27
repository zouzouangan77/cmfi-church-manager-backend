package org.cmfi.church.bff.api;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.UUID;

/**
 * Resolves the data scope of the authenticated user from the Keycloak JWT.
 * <p>
 * The role says what the user can do; the scope says on which data.
 * The scope is always enforced server-side: query parameters sent by the
 * frontend can only narrow it, never widen it.
 */
@ApplicationScoped
public class JwtScopeHelper {

    public static final String CLAIM_PASTORAL_LEADERSHIP = "pastoral_leadership_id";
    public static final String CLAIM_ASSEMBLY = "assembly_id";
    public static final String CLAIM_COUNTRY = "country_id";
    public static final String CLAIM_MINISTRY = "ministry_id";
    public static final String CLAIM_MEMBER = "member_id";

    @Inject
    SecurityIdentity identity;

    @Inject
    JsonWebToken jwt;

    /**
     * Effective scope for the current request.
     *
     * @param denied               true when the user has no usable scope: return no data
     * @param pastoralLeadershipId locality leader filter, or null
     * @param assemblyId           house assembly filter, or null
     * @param country              country filter (matched against cities.country), or null
     * @param ministryId           ministry filter, or null
     * @param memberId             member filter (personal scope), or null
     */
    public record Scope(
            boolean denied,
            UUID pastoralLeadershipId,
            UUID assemblyId,
            String country,
            UUID ministryId,
            UUID memberId) {
        static Scope deny() {
            return new Scope(true, null, null, null, null, null);
        }
    }

    public Scope resolve(UUID requestedLeadershipId) {
        if (identity.hasRole(Roles.ADMIN)) {
            return new Scope(false, requestedLeadershipId, null, null, null, null);
        }

        String country = stringClaim(CLAIM_COUNTRY);
        UUID leadership = uuidClaim(CLAIM_PASTORAL_LEADERSHIP);
        UUID assembly = uuidClaim(CLAIM_ASSEMBLY);
        UUID ministry = uuidClaim(CLAIM_MINISTRY);
        UUID member = uuidClaim(CLAIM_MEMBER);

        // Broadest scope first: a requested leadership can only narrow it.
        if (identity.hasRole(Roles.MISSIONARY) && country != null) {
            return new Scope(false, requestedLeadershipId, null, country, null, null);
        }
        boolean hasLocalityRole = identity.hasRole(Roles.PASTOR)
                || identity.hasRole(Roles.SECRETARY)
                || identity.hasRole(Roles.TREASURER)
                || identity.hasRole(Roles.EVENTS);
        if (hasLocalityRole && leadership != null) {
            return new Scope(false, leadership, null, null, null, null);
        }
        if (assembly != null) {
            return new Scope(false, null, assembly, null, null, null);
        }
        if (leadership != null) {
            return new Scope(false, leadership, null, null, null, null);
        }
        if (ministry != null) {
            return new Scope(false, null, null, null, ministry, null);
        }
        if (member != null) {
            return new Scope(false, null, null, null, null, member);
        }
        // No scope claim configured in Keycloak: deny by default.
        return Scope.deny();
    }

    /** Kept for backward compatibility with existing callers. */
    public UUID resolvePastoralLeadershipId(UUID requestedId) {
        return resolve(requestedId).pastoralLeadershipId();
    }

    private String stringClaim(String name) {
        if (jwt == null || jwt.getClaimNames() != null && !jwt.containsClaim(name)) {
            return null;
        }
        Object claim = jwt.getClaim(name);
        if (claim == null) {
            return null;
        }
        String value = claim.toString().trim();
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
        }
        return value.isEmpty() ? null : value;
    }

    private UUID uuidClaim(String name) {
        String value = stringClaim(name);
        if (value == null) {
            return null;
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
