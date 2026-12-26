package main;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import java.io.FileInputStream;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.List;

public class AuthHelper {

       private static final String APPLICATION_NAME = "drive-csv-sync";
       private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
       private static final String TOKENS_DIRECTORY_PATH = "tokens";

       // drive.file: only files created/opened by this app. No CASA audit needed.
       // Switch to DriveScopes.DRIVE if you need full Drive access.
       private static final List<String> SCOPES = Collections.singletonList(DriveScopes.DRIVE);


       public static Drive getDriveService() throws IOException , GeneralSecurityException {
              return getDriveService("/credentials.json");
       }


       public static Drive getDriveService(String credentialsPath) throws IOException , GeneralSecurityException {
              final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
              Credential credential = getCredentials(HTTP_TRANSPORT , credentialsPath);
              return new Drive.Builder(HTTP_TRANSPORT , JSON_FACTORY , credential)
                      .setApplicationName(APPLICATION_NAME)
                      .build();
       }


       private static Credential getCredentials(NetHttpTransport HTTP_TRANSPORT , String credentialsPath) throws IOException {
              InputStream in = new FileInputStream(credentialsPath);
              GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JSON_FACTORY , new InputStreamReader(in));

              GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                      HTTP_TRANSPORT , JSON_FACTORY , clientSecrets , SCOPES)
                      .setDataStoreFactory(new FileDataStoreFactory(new java.io.File(TOKENS_DIRECTORY_PATH)))
                      .setAccessType("offline")
                      .build();

              LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
              return new AuthorizationCodeInstalledApp(flow , receiver).authorize("user");
       }

}
