package emam1999;

import java.util.List;

import com.google.api.services.gmail.Gmail;

import emam1999.google.gmail_sync.GmailNotifier;
import emam1999.google.GoogleAuthHelper;
import emam1999.google.drive_sync.DriveCsvFile;
import emam1999.google.drive_sync.DriveManager;
import emam1999.google.drive_sync.MimeType;

public class Main {

       public static void main(String[] args) throws Exception {
//              testDriveUpload();
              testDriveDownload();
       }


       private static void testGmail() throws Exception {
              Gmail gmail = GoogleAuthHelper.getGmailService("D:\\TOP_Projects\\Working\\google-sync\\src\\main\\resources\\credentials.json");
              GmailNotifier notifier = new GmailNotifier(gmail);
              notifier.send("moh.ash.ham.998@gmail.com" ,
                      "I Love you" ,
                      "if(today=== \"10/01\")  {\n \tcelebrate (\"Happy Birthday My Love!\");\n \tloveLeveL = Infinity ;\n}"
              );
       }


       private static void testDriveUpload() throws Exception {
              DriveManager manager = GoogleAuthHelper.getDriveManager();
              manager.upload("database.db" , "D:\\TOP_Projects\\Working\\AuthModule\\auth_test.db" , MimeType.SQLITE);
       }
       private static void testDriveDownload() throws Exception {
              DriveManager manager = GoogleAuthHelper.getDriveManager();
              manager.download("database.db" , "D:\\TOP_Projects\\Working\\AuthModule\\database.db");
       }


       private static void testDrive() throws Exception {
              DriveManager manager = GoogleAuthHelper.getDriveManager();

              // 1. Create a new CSV with a header row
              DriveCsvFile csvFile = manager.openCsv("1CNRYW_Rf0Ke0haIwgt9tCIOqSpVlALAw");
              System.out.println(csvFile.getFileId());
              // 2. Read existing rows
              List<String[]> rows = csvFile.read();
              System.out.println("Rows before: " + rows.size());
              for ( String[] row : rows ) {
                     System.out.println(String.join(", " , row));
              }

              // 3. Append a row
              csvFile.append(new String[] { "Hamza" , "21" , "Male" });
              System.out.println("Appended one row.");

              // 4. Confirm via cached rows
              rows = csvFile.getAllRows();
              System.out.println("Rows after append: " + rows.size());

              // 5. Delete by content match
              csvFile.deleteByMatch("Donia");
              System.out.println("Deleted rows matching 'Donia'.");

              // 6. Final
              rows = csvFile.getAllRows();
              System.out.println("Rows after delete: " + rows.size());
       }

}
