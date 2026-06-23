package com.example.LibraryApi.config;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.List;

@Configuration
public class GoogleDriveConfig {

    private static final Logger log = LoggerFactory.getLogger(GoogleDriveConfig.class);
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final List<String> SCOPES = Collections.singletonList(DriveScopes.DRIVE);

    @Value("${google.drive.credentials-path:/credentials.json}")
    private String credentialsPath;

    @Value("${google.drive.tokens-directory:tokens}")
    private String tokensDirectory;

    @Value("${google.drive.application-name:Library API}")
    private String applicationName;

    @Value("${google.drive.oauth-port:8888}")
    private int oauthPort;

    @Bean
    public Drive googleDrive() throws IOException, GeneralSecurityException {
        log.info("Initializing Google Drive client (OAuth2 installed-app flow)");

        HttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();

        // Load client secrets from credentials.json on the classpath
        GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(
                JSON_FACTORY,
                new InputStreamReader(
                        new ClassPathResource(credentialsPath).getInputStream()
                )
        );

        // Build the authorization flow, storing tokens locally
        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                httpTransport,
                JSON_FACTORY,
                clientSecrets,
                SCOPES
        )
                .setDataStoreFactory(
                        new FileDataStoreFactory(Paths.get(tokensDirectory).toFile())
                )
                .setAccessType("offline")
                .build();

        // On first run this opens a browser for consent; afterwards the token is reused
        LocalServerReceiver receiver = new LocalServerReceiver.Builder()
                .setPort(oauthPort)
                .build();

        Credential credential = new AuthorizationCodeInstalledApp(flow, receiver)
                .authorize("user");

        log.info("Google Drive authorized successfully");

        return new Drive.Builder(httpTransport, JSON_FACTORY, credential)
                .setApplicationName(applicationName)
                .build();
    }
}
