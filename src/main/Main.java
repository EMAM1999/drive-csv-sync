package main;

import com.google.api.services.drive.Drive;

import java.util.List;

public class Main {

       // Replace with the real file ID from your Drive URL
       private static final String FILE_ID = "YOUR_FILE_ID_HERE";


       public static void main(String[] args) throws Exception {
              Drive drive = AuthHelper.getDriveService();
              DriveCsvManager manager = new DriveCsvManager(drive);

              // 1. Read existing rows
              DriveCsvFile csvFile = manager.create("data.csv", new String[]{"name","age", "gender"});

              List<String[]> rows = csvFile.read();
              System.out.println("Rows before: " + rows.size());
              for ( String[] row : rows ) {
                     System.out.println(String.join(", " , row));
              }

              // 2. Append a row
              csvFile.append( new String[] { "2026-01-01" , "coffee" , "3.50" });
              System.out.println("Appended one row.");

              // 3. Read again to confirm
              rows = csvFile.getAllRows();
              System.out.println("Rows after append: " + rows.size());

              // 4. Delete by content match (e.g. remove the "coffee" row)
              csvFile.deleteByMatch(FILE_ID , "coffee");
              System.out.println("Deleted rows matching 'coffee'.");

              // 5. Final read
              rows = csvFile.getAllRows();
              System.out.println("Rows after delete: " + rows.size());
       }

}
