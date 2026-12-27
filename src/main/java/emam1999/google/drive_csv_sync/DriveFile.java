/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emam1999.google.drive_csv_sync;

import com.google.api.services.drive.Drive;
import com.opencsv.exceptions.CsvException;
import java.io.IOException;

/**

 @author MOHAMMED
 */
public abstract class DriveFile {

       private final Drive driveService;
       private final String fileName;
       private final String fileId;


       public DriveFile(Drive driveService , String fileName , String fileId) {
              this.driveService = driveService;
              this.fileName = fileName;
              this.fileId = fileId;
       }


       public String getFileId() {
              return fileId;
       }


       protected Drive getDriveService() {
              return driveService;
       }


       public String getFileName() {
              return fileName;
       }


       public abstract Object read() throws IOException , CsvException;


       public abstract boolean write(Object data) throws IOException , CsvException;


       public abstract void clear() throws IOException , CsvException;


       public abstract void deleteRow(int rowIndex) throws IOException , CsvException;


       public abstract void delete() throws IOException , CsvException;

}
