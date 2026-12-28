package emam1999.google.drive_sync;

public enum MimeType {
    CSV("text/csv"), SQLITE("application/x-sqlite3");

    public final String type;

    MimeType(String type) {
        this.type = type;
    }

}
