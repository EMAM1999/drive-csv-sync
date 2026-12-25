/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package main;

import com.google.api.client.http.FileContent;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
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

}
