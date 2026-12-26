package main;

import com.google.api.services.drive.Drive;

import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        Drive drive = AuthHelper.getDriveService();
        DriveCsvManager manager = new DriveCsvManager(drive);

        // 1. Create a new CSV with a header row
        DriveCsvFile csvFile = manager.create("data.csv",
                new String[] { "name", "age", "gender" });

        // 2. Read existing rows
        List<String[]> rows = csvFile.read();
        System.out.println("Rows before: " + rows.size());
        for (String[] row : rows) {
            System.out.println(String.join(", ", row));
        }

        // 3. Append a row
        csvFile.append(new String[] { "2026-01-01", "coffee", "3.50" });
        System.out.println("Appended one row.");

        // 4. Confirm via cached rows
        rows = csvFile.getAllRows();
        System.out.println("Rows after append: " + rows.size());

        // 5. Delete by content match
        csvFile.deleteByMatch("coffee");
        System.out.println("Deleted rows matching 'coffee'.");

        // 6. Final
        rows = csvFile.getAllRows();
        System.out.println("Rows after delete: " + rows.size());
    }
}