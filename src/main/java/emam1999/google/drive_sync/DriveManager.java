package emam1999.google.drive_sync;

import com.google.api.client.http.FileContent;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import com.opencsv.CSVWriter;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**

 @author MOHAMMED
 */
public class DriveManager {

       private final Drive driveService;


       public DriveManager(Drive driveService) {
              this.driveService = driveService;
       }


       // ---------- Optional: createCsv a brand-new CSV ----------
       public DriveCsvFile createCsv(String fileName , String[] headerRow) throws IOException {
              java.io.File tempFile = java.io.File.createTempFile("drive_csv_" , ".csv");
              try {
                     try ( CSVWriter writer = new CSVWriter(new FileWriter(tempFile)) ) {
                            if ( headerRow != null ) {
                                   writer.writeNext(headerRow);
                            }
                     }

                     File metadata = new File();
                     metadata.setName(fileName);
                     metadata.setMimeType(MimeType.CSV.type);
                     FileContent mediaContent = new FileContent(MimeType.CSV.type , tempFile);

                     File created = driveService.files().create(metadata , mediaContent)
                             .setFields("id")
                             .execute();
                     return new DriveCsvFile(driveService , fileName , created.getId());
              } finally {
                     Files.deleteIfExists(tempFile.toPath());
              }
       }


       /**
        Wraps an existing Drive file (must be accessible under the current scope).

        @param fileId

        @return

        @throws java.io.IOException
        */
       public DriveCsvFile openCsv(String fileId) throws IOException {
              File meta = getFileById(fileId);
              if ( !"text/csv".equals(meta.getMimeType()) ) {
                     throw new IOException("Not a CSV file: " + meta.getMimeType());
              }
              return new DriveCsvFile(driveService , meta.getName() , fileId);
       }


       public DriveCsvFile openCsvByName(String fileName) throws IOException {
              Drive.Files.List request = driveService.files().list()
                      .setQ("name = '" + fileName + "' and trashed = false")
                      .setFields("id,name,mimeType")
                      .setPageSize(1);

              FileList result = request.execute();
              if ( result.getFiles() == null || result.getFiles().isEmpty() ) {
                     throw new IOException("File not found: " + fileName);
              }
              File f = result.getFiles().get(0);
              if ( !"text/csv".equals(f.getMimeType()) ) {
                     throw new IOException("Not a CSV file: " + f.getMimeType());
              }
              return new DriveCsvFile(driveService , f.getName() , f.getId());
       }


       /**
        Uploads a local file to Drive. If a file with the same name already exists,
        its contents are overwritten; otherwise a new file is created.

        @param fileName name of the file on Drive (e.g. "data.db")
        @param localPath full path of the file on the device (e.g. "D:/app/data.db")
        @param mimeType MIME type, e.g. "application/octet-stream" or
        "application/x-sqlite3"

        @return the Drive file ID

        @throws java.io.IOException
        */
       public String upload(String fileName , String localPath , MimeType mimeType) throws IOException {
              java.io.File localFile = new java.io.File(localPath);
              if ( !localFile.exists() || !localFile.isFile() ) {
                     throw new IOException("Local file not found: " + localPath);
              }

              FileContent mediaContent = new FileContent(mimeType.type , localFile);

              // Look for an existing file with the same name
              File meta = findFileByName(fileName);

              if ( meta != null ) {
                     // Overwrite existing file's content
                     String existingId = meta.getId();
                     File metadata = new File();
                     metadata.setName(fileName);
                     driveService.files().update(existingId , metadata , mediaContent).execute();
                     return existingId;
              } else {
                     // Create a new file
                     File metadata = new File();
                     metadata.setName(fileName);
                     metadata.setMimeType(mimeType.type);
                     File created = driveService.files().create(metadata , mediaContent)
                             .setFields("id")
                             .execute();
                     return created.getId();
              }
       }


       /**
        Downloads a file from Drive by name to a local path.
        If the local parent directory does not exist, it is created.

        @param fileName name of the file on Drive (e.g. "data.db")
        @param localPath full path where the file should be saved on the device

        @throws java.io.IOException
        */
       public void download(String fileName , String localPath) throws IOException {
              File meta = findFileByName(fileName);
              String fileId = meta.getId();
              if ( fileId == null ) {
                     throw new IOException("File not found on Drive: " + fileName);
              }

              Path target = Paths.get(localPath);
              if ( target.getParent() != null ) {
                     Files.createDirectories(target.getParent());
              }

              try ( OutputStream out = new FileOutputStream(target.toFile()) ) {
                     driveService.files().get(fileId).executeMediaAndDownloadTo(out);
              }
       }


       /**
        Helper: returns the Drive file ID matching the given name, or null if not
        found.
        */
       private File findFileByName(String fileName) throws IOException {
              Drive.Files.List request = driveService.files().list()
                      .setQ("name = '" + fileName + "' and trashed = false")
                      .setFields("files(id,name,mimeType)")
                      .setPageSize(1);

              FileList result = request.execute();
              if ( result.getFiles() == null || result.getFiles().isEmpty() ) {
                     return null;
              }
              return result.getFiles().get(0);
       }


       private File getFileById(String fileId) throws IOException {
              return driveService.files().get(fileId)
                      .setFields("id,name,mimeType")
                      .execute();
       }

}
