package emam1999.google;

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
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.GmailScopes;

import emam1999.google.gmail_sync.GmailNotifier;
import emam1999.google.drive_csv_sync.DriveCsvManager;

import java.io.FileInputStream;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.List;

public class GoogleAuthHelper {

       public static String APPLICATION_NAME = "google-sync";
       private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
       private static final String TOKENS_DIRECTORY_PATH = "tokens";
       private static final String CREDENTIALS_PATH = "/credentials.json";

       // drive.file: only files created/opened by this app. No CASA audit needed.
       // Switch to DriveScopes.DRIVE_FILE if you need private Drive access.
       private static final List<String> SCOPES = Arrays.asList(
                     DriveScopes.DRIVE,
                     GmailScopes.GMAIL_SEND);

       public static GmailNotifier getGmailNotifier() throws IOException, GeneralSecurityException {
              return new GmailNotifier(getGmailService());
       }

       public static GmailNotifier getGmailNotifier(String credentialsPath)
                     throws IOException, GeneralSecurityException {
              return new GmailNotifier(getGmailService(credentialsPath));
       }

       public static Gmail getGmailService() throws IOException, GeneralSecurityException {
              return getGmailService(CREDENTIALS_PATH);
       }

       public static Gmail getGmailService(String credentialsPath) throws IOException, GeneralSecurityException {
              final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
              Credential credential = getCredentials(HTTP_TRANSPORT, credentialsPath);
              return new Gmail.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential)
                            .setApplicationName(APPLICATION_NAME)
                            .build();
       }

       public static DriveCsvManager getDriveManager() throws IOException, GeneralSecurityException {
              return new DriveCsvManager(getDriveService());
       }

       public static DriveCsvManager getDriveManager(String credentialsPath)
                     throws IOException, GeneralSecurityException {
              return new DriveCsvManager(getDriveService(credentialsPath));
       }

       public static Drive getDriveService() throws IOException, GeneralSecurityException {
              return getDriveService(CREDENTIALS_PATH);
       }

       public static Drive getDriveService(String credentialsPath) throws IOException, GeneralSecurityException {
              final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
              Credential credential = getCredentials(HTTP_TRANSPORT, credentialsPath);
              return new Drive.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential)
                            .setApplicationName(APPLICATION_NAME)
                            .build();
       }

       private static Credential getCredentials(NetHttpTransport HTTP_TRANSPORT, String credentialsPath)
                     throws IOException {
              InputStream in = new FileInputStream(credentialsPath);
              GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));

              GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                            HTTP_TRANSPORT, JSON_FACTORY, clientSecrets, SCOPES)
                            .setDataStoreFactory(new FileDataStoreFactory(new java.io.File(TOKENS_DIRECTORY_PATH)))
                            .setAccessType("offline")
                            .build();

              LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
              return new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");
       }

}
