package org.cmfi.church.bff.api;

/**
 * Keycloak realm roles, aligned with the role and permission matrix.
 * Grouped constants express the "who can do what" rules for each module.
 */
public final class Roles {

    public static final String ADMIN = "ADMIN_GENERAL";
    public static final String MISSIONARY = "COUNTRY_MISSIONARY";
    public static final String PASTOR = "PASTORAL_COUPLE";
    public static final String SECRETARY = "CITY_SECRETARY";
    public static final String ASSEMBLY = "ASSEMBLY_LEADER";
    public static final String REPORTER = "ASSEMBLY_REPORTER";
    public static final String TREASURER = "TREASURER";
    public static final String MINISTRY = "MINISTRY_LEADER";
    public static final String EVENTS = "EVENT_COORDINATOR";
    public static final String MEMBER = "MEMBER";

    private Roles() {
    }
}
