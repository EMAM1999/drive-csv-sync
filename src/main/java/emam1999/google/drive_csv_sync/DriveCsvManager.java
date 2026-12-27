/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emam1999.google_drive_csv_sync;

import com.google.api.client.http.FileContent;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import com.opencsv.CSVWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

/**

 @author MOHAMMED
 */
public class DriveCsvManager {

       private final Drive driveService;


       public DriveCsvManager(Drive driveService) {
              this.driveService = driveService;
       }


       // ---------- Optional: create a brand-new CSV ----------
       public DriveCsvFile create(String fileName , String[] headerRow) throws IOException {
              java.io.File tempFile = java.io.File.createTempFile("drive_csv_" , ".csv");
              try {
                     try ( CSVWriter writer = new CSVWriter(new FileWriter(tempFile)) ) {
                            if ( headerRow != null ) {
                                   writer.writeNext(headerRow);
                            }
                     }

                     File metadata = new File();
                     metadata.setName(fileName);
                     metadata.setMimeType("text/csv");
                     FileContent mediaContent = new FileContent("text/csv" , tempFile);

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
        */
       public DriveCsvFile openCsv(String fileId) throws IOException {
              File meta = driveService.files().get(fileId)
                      .setFields("id,name,mimeType")
                      .execute();
              if ( !"text/csv".equals(meta.getMimeType()) ) {
                     throw new IOException("Not a CSV file: " + meta.getMimeType());
              }
              return new DriveCsvFile(driveService , meta.getName() , fileId);
       }


       public DriveCsvFile openCsvByName(String fileName) throws IOException {
              Drive.Files.List request = driveService.files().list()
                      .setQ("name = '" + fileName + "' and trashed = false")
                      .setFields("files(id,name,mimeType)")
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

}
