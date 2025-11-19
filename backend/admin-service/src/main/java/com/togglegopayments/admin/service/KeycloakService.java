package com.togglegopayments.admin.service;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RealmRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.ws.rs.core.Response;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class KeycloakService {
    
    private static final Logger logger = LoggerFactory.getLogger(KeycloakService.class);
    
    @Value("${keycloak.server-url:http://localhost:8080}")
    private String serverUrl;
    
    @Value("${keycloak.realm:master}")
    private String masterRealm;
    
    @Value("${keycloak.client-id:admin-cli}")
    private String clientId;
    
    @Value("${keycloak.client-secret:}")
    private String clientSecret;
    
    @Value("${keycloak.admin-username:admin}")
    private String adminUsername;
    
    @Value("${keycloak.admin-password:admin}")
    private String adminPassword;
    
    private Keycloak keycloakAdminClient;
    
    @PostConstruct
    public void init() {
        keycloakAdminClient = KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(masterRealm)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .username(adminUsername)
                .password(adminPassword)
                .build();
        logger.info("Keycloak admin client initialized");
    }
    
    public String createRealm(String realmName, String displayName) {
        try {
            RealmRepresentation realm = new RealmRepresentation();
            realm.setRealm(realmName);
            realm.setDisplayName(displayName);
            realm.setEnabled(true);
            
            keycloakAdminClient.realms().create(realm);
            logger.info("Created Keycloak realm: {}", realmName);
            return realmName;
        } catch (Exception e) {
            logger.error("Failed to create Keycloak realm: {}", realmName, e);
            throw new RuntimeException("Failed to create Keycloak realm", e);
        }
    }
    
    public String createUser(String realmName, String email, String firstName, String lastName, String password) {
        try {
            RealmResource realm = keycloakAdminClient.realm(realmName);
            UsersResource users = realm.users();
            
            UserRepresentation user = new UserRepresentation();
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEnabled(true);
            user.setEmailVerified(false);
            
            Response response = users.create(user);
            
            if (response.getStatus() != Response.Status.CREATED.getStatusCode()) {
                throw new RuntimeException("Failed to create user in Keycloak: " + response.getStatusInfo());
            }
            
            String userId = response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
            
            // Set password
            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(password);
            credential.setTemporary(false);
            
            UserResource userResource = users.get(userId);
            userResource.resetPassword(credential);
            
            logger.info("Created Keycloak user: {} in realm: {}", email, realmName);
            return userId;
        } catch (Exception e) {
            logger.error("Failed to create Keycloak user: {}", email, e);
            throw new RuntimeException("Failed to create user in Keycloak", e);
        }
    }
    
    public void assignRole(String realmName, String userId, String roleName) {
        try {
            RealmResource realm = keycloakAdminClient.realm(realmName);
            UserResource userResource = realm.users().get(userId);
            
            // Get realm role
            RoleRepresentation role = realm.roles().get(roleName).toRepresentation();
            userResource.roles().realmLevel().add(Collections.singletonList(role));
            
            logger.info("Assigned role {} to user {} in realm {}", roleName, userId, realmName);
        } catch (Exception e) {
            logger.error("Failed to assign role {} to user {}", roleName, userId, e);
            throw new RuntimeException("Failed to assign role", e);
        }
    }
    
    public void updateUser(String realmName, String userId, String email, String firstName, String lastName) {
        try {
            RealmResource realm = keycloakAdminClient.realm(realmName);
            UserResource userResource = realm.users().get(userId);
            UserRepresentation user = userResource.toRepresentation();
            
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            
            userResource.update(user);
            logger.info("Updated Keycloak user: {}", userId);
        } catch (Exception e) {
            logger.error("Failed to update Keycloak user: {}", userId, e);
            throw new RuntimeException("Failed to update user", e);
        }
    }
    
    public void disableUser(String realmName, String userId) {
        try {
            RealmResource realm = keycloakAdminClient.realm(realmName);
            UserResource userResource = realm.users().get(userId);
            UserRepresentation user = userResource.toRepresentation();
            user.setEnabled(false);
            userResource.update(user);
            logger.info("Disabled Keycloak user: {}", userId);
        } catch (Exception e) {
            logger.error("Failed to disable Keycloak user: {}", userId, e);
            throw new RuntimeException("Failed to disable user", e);
        }
    }
    
    public void enableUser(String realmName, String userId) {
        try {
            RealmResource realm = keycloakAdminClient.realm(realmName);
            UserResource userResource = realm.users().get(userId);
            UserRepresentation user = userResource.toRepresentation();
            user.setEnabled(true);
            userResource.update(user);
            logger.info("Enabled Keycloak user: {}", userId);
        } catch (Exception e) {
            logger.error("Failed to enable Keycloak user: {}", userId, e);
            throw new RuntimeException("Failed to enable user", e);
        }
    }
    
    public UserRepresentation getUser(String realmName, String userId) {
        try {
            RealmResource realm = keycloakAdminClient.realm(realmName);
            return realm.users().get(userId).toRepresentation();
        } catch (Exception e) {
            logger.error("Failed to get Keycloak user: {}", userId, e);
            throw new RuntimeException("Failed to get user", e);
        }
    }
    
    public List<String> getUserRoles(String realmName, String userId) {
        try {
            RealmResource realm = keycloakAdminClient.realm(realmName);
            UserResource userResource = realm.users().get(userId);
            return userResource.roles().realmLevel().listAll().stream()
                    .map(RoleRepresentation::getName)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Failed to get roles for user: {}", userId, e);
            throw new RuntimeException("Failed to get user roles", e);
        }
    }
}

