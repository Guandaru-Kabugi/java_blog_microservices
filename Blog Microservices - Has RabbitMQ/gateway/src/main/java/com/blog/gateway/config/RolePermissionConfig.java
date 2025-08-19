package com.blog.gateway.config;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class RolePermissionConfig {

    private final Map<String, List<EndpointPermission>> rolePermissions; //link a string role like 'ADMIN' to a list of endpoints

    public RolePermissionConfig() {
        this.rolePermissions = new HashMap<>();
        initializePermissions(); //calls to populate the rules for each of the roles
    }

    private void initializePermissions() {
        // ADMIN permissions - can access everything
        rolePermissions.put("ADMIN", Arrays.asList(
                new EndpointPermission("/api/.*", ".*"), // All endpoints, all methods
                new EndpointPermission("/api/admin/.*", ".*"),
                new EndpointPermission("/api/users/.*", "DELETE")
        ));

        // USER permissions - limited access
        rolePermissions.put("USER", Arrays.asList(
                new EndpointPermission("/api/users/profile", "GET|PUT|PATCH"),
                new EndpointPermission("/api/users/.*", "GET"), // Can view user profiles
                new EndpointPermission("/api/users", "GET"), // Can view user profiles
                new EndpointPermission("/api/posts/.*", "GET|POST|PUT|DELETE"), // put, get, post
                new EndpointPermission("/api/comments/.*", "GET|POST|PUT|DELETE"), // put, get, post
                new EndpointPermission("/api/comments", "POST"), // put, get, post
                new EndpointPermission("/api/comments", "GET"), // Can view all comments
                new EndpointPermission("/api/orders/.*", "GET|POST|PUT"), // Can manage their orders
                // Exclude admin endpoints and user deletion
                new EndpointPermission("/api/admin/.*", "DENY"),
                new EndpointPermission("/api/users/[^/]+", "DELETE", true) // true = deny

        ));

        // MODERATOR permissions - middle ground
        rolePermissions.put("MODERATOR", Arrays.asList(
                new EndpointPermission("/api/users/.*", "GET|PUT|PATCH"),
                new EndpointPermission("/api/products/.*", ".*"),
                new EndpointPermission("/api/orders/.*", "GET|PUT|PATCH"),
                new EndpointPermission("/api/admin/reports/.*", "GET")
        ));
    }

    public boolean hasPermission(String role, String path, String method) {
        List<EndpointPermission> permissions = rolePermissions.get(role);
        if (permissions == null) {
            return false;
        }

        for (EndpointPermission permission : permissions) {
            if (permission.matches(path, method)) {
                return !permission.isDeny(); // Return false if it's a deny rule
            }
        }

        return false; // Default deny
    }

    public static class EndpointPermission {
        private final String pathPattern;
        private final String methodPattern;
        @Getter
        private final boolean deny;

        public EndpointPermission(String pathPattern, String methodPattern) {
            this(pathPattern, methodPattern, false);
        }

        public EndpointPermission(String pathPattern, String methodPattern, boolean deny) {
            this.pathPattern = pathPattern;
            this.methodPattern = methodPattern;
            this.deny = deny;
        }

        public boolean matches(String path, String method) {
            return path.matches(pathPattern) &&
                    (methodPattern.equals(".*") || method.matches(methodPattern));
        }

    }
}
