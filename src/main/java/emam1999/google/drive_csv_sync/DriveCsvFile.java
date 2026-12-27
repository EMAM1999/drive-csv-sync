package emam1999.google.drive_csv_sync;

import com.google.api.client.http.FileContent;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class DriveCsvFile extends DriveFile {

       private List<String[]> allRows;


       public DriveCsvFile(Drive driveService , String fileName , String fileId) {
              super(driveService , fileName , fileId);
              allRows = null;
       }


       @Override
       public void clear() throws IOException , CsvException {
              allRows = new ArrayList<>();
              write(allRows);
       }


       @Override
       public void delete() throws IOException , CsvException {
              getDriveService().files().delete(getFileId()).execute();
              allRows = null;
       }


       public List<String[]> getAllRows() throws IOException , CsvException {
              if ( allRows == null ) {
                     read();
              }
              return new ArrayList(allRows);
       }


       // ---------- Read ----------
       @Override
       public List<String[]> read() throws IOException , CsvException {
              ByteArrayOutputStream out = new ByteArrayOutputStream();
              super.getDriveService().files().get(super.getFileId()).executeMediaAndDownloadTo(out);

              try ( CSVReader reader = new CSVReader(
                      new InputStreamReader(new ByteArrayInputStream(out.toByteArray()))) ) {
                     allRows = reader.readAll();
                     return allRows;
              }
       }


       // ---------- Append ----------
       public void append(String[] newRow) throws IOException , CsvException {
              if ( allRows == null ) {
                     allRows = read();
              }
              allRows.add(newRow);
              write(allRows);
       }


       // ---------- Delete by index ----------
       @Override
       public void deleteRow(int rowIndex) throws IOException , CsvException {
              if ( allRows == null ) {
                     read();
              }
              if ( rowIndex >= 0 && rowIndex < allRows.size() ) {
                     allRows.remove(rowIndex);
              }
              write(allRows);
       }


       // ---------- Delete by content match ----------
       public void deleteByMatch(String matchValue) throws IOException , CsvException {
              if ( allRows == null ) {
                     read();
              }
              List<String[]> retained = new ArrayList<>();
              for ( String[] row : allRows ) {
                     boolean matched = false;
                     for ( String cell : row ) {
                            if ( cell != null && cell.contains(matchValue) ) {
                                   matched = true;
                                   break;
                            }
                     }
                     if ( !matched ) {
                            retained.add(row);
                     }
              }
              allRows = retained;
              write(retained);
       }


       // ---------- Core: overwrite ----------
       @Override
       public boolean write(Object data) throws IOException , CsvException {
              if ( !(data instanceof List) ) {
                     return false;
              }
              List<?> raw = (List<?>) data;
              List<String[]> rows = new ArrayList<>();
              for ( Object item : raw ) {
                     if ( !(item instanceof String[]) ) {
                            return false;
                     }
                     rows.add((String[]) item);
              }

              java.io.File tempFile = java.io.File.createTempFile("drive_csv_" , ".csv");
              try {
                     try ( CSVWriter writer = new CSVWriter(new FileWriter(tempFile)) ) {
                            writer.writeAll(rows);
                     }

                     File metadata = new File();
                     metadata.setName(getFileName());
                     FileContent mediaContent = new FileContent("text/csv" , tempFile);

                     getDriveService().files().update(getFileId() , metadata , mediaContent).execute();
                     return true;
              } finally {
                     Files.deleteIfExists(tempFile.toPath());
              }
       }

}
