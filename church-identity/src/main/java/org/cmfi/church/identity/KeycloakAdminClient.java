package org.cmfi.church.identity;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.*;

@ApplicationScoped
public class KeycloakAdminClient {

    @ConfigProperty(name = "keycloak.admin.url", defaultValue = "http://localhost:8180")
    String keycloakUrl;

    @ConfigProperty(name = "keycloak.admin.realm", defaultValue = "church-manager")
    String realm;

    @ConfigProperty(name = "keycloak.admin.username", defaultValue = "admin")
    String adminUsername;

    @ConfigProperty(name = "keycloak.admin.password", defaultValue = "admin")
    String adminPassword;

    @Inject
    ObjectMapper objectMapper;

    private final HttpClient http = HttpClient.newHttpClient();
    private volatile boolean userProfileConfigured = false;

    public record UserAccessDto(
            String id,
            String username,
            String email,
            String firstName,
            String lastName,
            boolean enabled,
            List<String> roles,
            String pastoralLeadershipId,
            String assemblyId,
            String ministryId,
            String countryId) {
    }

    public record CreateUserAccessRequest(
            String email,
            String firstName,
            String lastName,
            String password,
            boolean temporaryPassword,
            List<String> roles,
            String pastoralLeadershipId,
            String assemblyId,
            String ministryId,
            String countryId) {
    }

    public record UpdateUserAccessRequest(
            String firstName,
            String lastName,
            List<String> roles,
            String pastoralLeadershipId,
            String assemblyId,
            String ministryId,
            String countryId) {
    }

    public record ResetPasswordRequest(String password, boolean temporaryPassword) {
    }

    public record PageResult<T>(List<T> items, long total, int page, int size) {
    }

    public PageResult<UserAccessDto> searchUsers(UUID pastoralLeadershipId, String query, String role, int page, int size) {
        List<UserAccessDto> all = listUsers(pastoralLeadershipId);
        String q = query != null ? query.trim().toLowerCase() : "";
        String r = role != null ? role.trim() : "";
        List<UserAccessDto> filtered = all.stream()
                .filter(u -> r.isEmpty() || (u.roles() != null && u.roles().contains(r)))
                .filter(u -> q.isEmpty()
                        || contains(u.firstName(), q)
                        || contains(u.lastName(), q)
                        || contains(u.email(), q)
                        || contains(u.username(), q)
                        || contains(u.countryId(), q))
                .toList();
        int safeSize = Math.max(1, Math.min(size, 100));
        int safePage = Math.max(0, page);
        int from = Math.min(safePage * safeSize, filtered.size());
        int to = Math.min(from + safeSize, filtered.size());
        return new PageResult<>(filtered.subList(from, to), filtered.size(), safePage, safeSize);
    }

    private static boolean contains(String value, String q) {
        return value != null && value.toLowerCase().contains(q);
    }

    public List<UserAccessDto> listUsers(UUID pastoralLeadershipId) {
        String token = fetchAdminToken();
        ensureUnmanagedAttributesEnabled(token);
        List<Map<String, Object>> rawUsers = getJson(
                keycloakUrl + "/admin/realms/" + realm + "/users?max=200",
                token,
                new TypeReference<>() {});

        List<UserAccessDto> result = new ArrayList<>();
        for (Map<String, Object> u : rawUsers) {
            String leadership = firstAttr(u, "pastoral_leadership_id");
            if (pastoralLeadershipId != null && !pastoralLeadershipId.toString().equals(leadership)) {
                continue;
            }
            String id = (String) u.get("id");
            List<String> roles = fetchUserRealmRoles(id, token);
            result.add(new UserAccessDto(
                    id,
                    (String) u.get("username"),
                    (String) u.get("email"),
                    (String) u.get("firstName"),
                    (String) u.get("lastName"),
                    Boolean.TRUE.equals(u.get("enabled")),
                    roles,
                    leadership,
                    firstAttr(u, "assembly_id"),
                    firstAttr(u, "ministry_id"),
                    firstAttr(u, "country_id")));
        }
        return result;
    }

    public UserAccessDto createUser(CreateUserAccessRequest req) {
        if (req.email() == null || req.email().isBlank() || req.password() == null || req.password().isBlank()) {
            throw new BadRequestException("Email et mot de passe requis");
        }
        String token = fetchAdminToken();
        ensureUnmanagedAttributesEnabled(token);

        Map<String, List<String>> attributes = new LinkedHashMap<>();
        putAttrIfPresent(attributes, "pastoral_leadership_id", req.pastoralLeadershipId());
        putAttrIfPresent(attributes, "assembly_id", req.assemblyId());
        putAttrIfPresent(attributes, "ministry_id", req.ministryId());
        putAttrIfPresent(attributes, "country_id", req.countryId());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("username", req.email().trim());
        payload.put("email", req.email().trim());
        payload.put("firstName", req.firstName());
        payload.put("lastName", req.lastName());
        payload.put("enabled", true);
        payload.put("emailVerified", true);
        if (!attributes.isEmpty()) {
            payload.put("attributes", attributes);
        }
        payload.put("credentials", List.of(Map.of(
                "type", "password",
                "value", req.password(),
                "temporary", req.temporaryPassword())));

        postJson(keycloakUrl + "/admin/realms/" + realm + "/users", payload, token);

        String encodedUsername = URLEncoder.encode(req.email().trim(), StandardCharsets.UTF_8);
        List<Map<String, Object>> found = getJson(
                keycloakUrl + "/admin/realms/" + realm + "/users?username=" + encodedUsername + "&exact=true",
                token,
                new TypeReference<>() {});
        if (found.isEmpty()) {
            throw new IllegalStateException("Utilisateur créé mais introuvable dans Keycloak");
        }
        String userId = (String) found.get(0).get("id");

        List<String> requestedRoles = req.roles() != null ? req.roles() : List.of();
        if (!requestedRoles.isEmpty()) {
            List<Map<String, Object>> allRoles = getJson(
                    keycloakUrl + "/admin/realms/" + realm + "/roles",
                    token,
                    new TypeReference<>() {});
            List<Map<String, Object>> toAssign = allRoles.stream()
                    .filter(r -> requestedRoles.contains((String) r.get("name")))
                    .toList();
            if (!toAssign.isEmpty()) {
                postJson(
                        keycloakUrl + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/realm",
                        toAssign,
                        token);
            }
        }

        return new UserAccessDto(
                userId,
                req.email().trim(),
                req.email().trim(),
                req.firstName(),
                req.lastName(),
                true,
                requestedRoles,
                req.pastoralLeadershipId(),
                req.assemblyId(),
                req.ministryId(),
                req.countryId());
    }

    public void deleteUser(String userId) {
        String token = fetchAdminToken();
        ensureUnmanagedAttributesEnabled(token);
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(keycloakUrl + "/admin/realms/" + realm + "/users/" + userId))
                    .header("Authorization", "Bearer " + token)
                    .DELETE()
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new WebApplicationException("Erreur Keycloak: " + response.body(), response.statusCode());
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Erreur de communication avec Keycloak", e);
        }
    }

    public UserAccessDto updateUser(String userId, UpdateUserAccessRequest req) {
        String token = fetchAdminToken();
        ensureUnmanagedAttributesEnabled(token);
        Map<String, Object> existing = getJson(
                keycloakUrl + "/admin/realms/" + realm + "/users/" + userId,
                token,
                new TypeReference<>() {});

        Map<String, List<String>> attributes = new LinkedHashMap<>();
        putAttrIfPresent(attributes, "pastoral_leadership_id", req.pastoralLeadershipId());
        putAttrIfPresent(attributes, "assembly_id", req.assemblyId());
        putAttrIfPresent(attributes, "ministry_id", req.ministryId());
        putAttrIfPresent(attributes, "country_id", req.countryId());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("firstName", req.firstName());
        payload.put("lastName", req.lastName());
        payload.put("email", existing.get("email"));
        payload.put("username", existing.get("username"));
        payload.put("enabled", existing.getOrDefault("enabled", true));
        payload.put("attributes", attributes);
        putJson(keycloakUrl + "/admin/realms/" + realm + "/users/" + userId, payload, token);

        List<String> targetRoles = req.roles() != null ? req.roles() : List.of();
        List<Map<String, Object>> currentRoles = getJson(
                keycloakUrl + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/realm",
                token,
                new TypeReference<>() {});
        List<Map<String, Object>> toRemove = currentRoles.stream()
                .filter(r -> {
                    String name = (String) r.get("name");
                    return name != null && !name.startsWith("default-roles-") && !targetRoles.contains(name);
                })
                .toList();
        if (!toRemove.isEmpty()) {
            deleteJson(keycloakUrl + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/realm", toRemove, token);
        }

        Set<String> currentNames = currentRoles.stream().map(r -> (String) r.get("name")).collect(java.util.stream.Collectors.toSet());
        List<String> missing = targetRoles.stream().filter(r -> !currentNames.contains(r)).toList();
        if (!missing.isEmpty()) {
            List<Map<String, Object>> allRoles = getJson(
                    keycloakUrl + "/admin/realms/" + realm + "/roles",
                    token,
                    new TypeReference<>() {});
            List<Map<String, Object>> toAdd = allRoles.stream()
                    .filter(r -> missing.contains((String) r.get("name")))
                    .toList();
            if (!toAdd.isEmpty()) {
                postJson(keycloakUrl + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/realm", toAdd, token);
            }
        }

        return new UserAccessDto(
                userId,
                (String) existing.get("username"),
                (String) existing.get("email"),
                req.firstName(),
                req.lastName(),
                Boolean.TRUE.equals(existing.get("enabled")),
                targetRoles,
                req.pastoralLeadershipId(),
                req.assemblyId(),
                req.ministryId(),
                req.countryId());
    }

    public void resetPassword(String userId, ResetPasswordRequest req) {
        if (req.password() == null || req.password().isBlank()) {
            throw new BadRequestException("Mot de passe requis");
        }
        String token = fetchAdminToken();
        ensureUnmanagedAttributesEnabled(token);
        putJson(
                keycloakUrl + "/admin/realms/" + realm + "/users/" + userId + "/reset-password",
                Map.of("type", "password", "value", req.password(), "temporary", req.temporaryPassword()),
                token);
    }

    private synchronized void ensureUnmanagedAttributesEnabled(String token) {
        if (userProfileConfigured) {
            return;
        }
        try {
            String url = keycloakUrl + "/admin/realms/" + realm + "/users/profile";
            Map<String, Object> profile = getJson(url, token, new TypeReference<>() {});
            if (!"ENABLED".equals(profile.get("unmanagedAttributePolicy"))) {
                profile.put("unmanagedAttributePolicy", "ENABLED");
                putJson(url, profile, token);
            }
            userProfileConfigured = true;
        } catch (Exception ignored) {
            // Best-effort: older Keycloak versions do not use User Profile API
        }
    }

    private List<String> fetchUserRealmRoles(String userId, String token) {
        List<Map<String, Object>> roles = getJson(
                keycloakUrl + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/realm",
                token,
                new TypeReference<>() {});
        return roles.stream()
                .map(r -> (String) r.get("name"))
                .filter(name -> name != null && !name.startsWith("default-roles-"))
                .toList();
    }

    private String fetchAdminToken() {
        String form = "grant_type=password"
                + "&client_id=admin-cli"
                + "&username=" + URLEncoder.encode(adminUsername, StandardCharsets.UTF_8)
                + "&password=" + URLEncoder.encode(adminPassword, StandardCharsets.UTF_8);
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(keycloakUrl + "/realms/master/protocol/openid-connect/token"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(form))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new IllegalStateException("Impossible d'obtenir un token admin Keycloak: " + response.body());
            }
            Map<String, Object> body = objectMapper.readValue(response.body(), new TypeReference<>() {});
            return (String) body.get("access_token");
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Erreur de connexion à Keycloak", e);
        }
    }

    private <T> T getJson(String url, String token, TypeReference<T> type) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Bearer " + token)
                    .GET()
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new WebApplicationException("Erreur Keycloak: " + response.body(), response.statusCode());
            }
            return objectMapper.readValue(response.body(), type);
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Erreur de lecture Keycloak", e);
        }
    }

    private void postJson(String url, Object body, String token) {
        sendJson("POST", url, body, token);
    }

    private void putJson(String url, Object body, String token) {
        sendJson("PUT", url, body, token);
    }

    private void deleteJson(String url, Object body, String token) {
        sendJson("DELETE", url, body, token);
    }

    private void sendJson(String method, String url, Object body, String token) {
        try {
            String json = objectMapper.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new WebApplicationException("Erreur Keycloak: " + response.body(), response.statusCode());
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Erreur d'écriture Keycloak", e);
        }
    }

    @SuppressWarnings("unchecked")
    private static String firstAttr(Map<String, Object> user, String key) {
        Object attrsObj = user.get("attributes");
        if (!(attrsObj instanceof Map<?, ?> attrs)) {
            return null;
        }
        Object valuesObj = attrs.get(key);
        if (valuesObj instanceof List<?> list && !list.isEmpty()) {
            Object first = list.get(0);
            return first != null ? first.toString() : null;
        }
        return null;
    }

    private static void putAttrIfPresent(Map<String, List<String>> attrs, String key, String value) {
        if (value != null && !value.isBlank()) {
            attrs.put(key, List.of(value.trim()));
        }
    }
}
