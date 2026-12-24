# drive-csv-sync

A Java client for reading, appending, and deleting rows in CSV files stored on Google Drive.

## What it does

- Reads a CSV file from Google Drive into memory
- Appends a new row to an existing CSV
- Deletes a row by index or by content match
- Writes the modified CSV back to Drive (overwrite)

## Why

Google Drive can act as a zero-cost synchronization layer between a desktop app and a mobile app. This project treats a CSV file on Drive as a simple shared table, using the Drive API v3 as the transport and OpenCSV for parsing.

## Important limitation

The Google Drive API does not support in-place file modification. Every append, delete, or update operation downloads the entire CSV, modifies it in memory, and uploads it back to overwrite the original file. This makes the approach suitable for low-frequency, small-data scenarios only.

## Requirements

- Java 11+
- A Google Cloud project with the Drive API enabled
- OAuth 2.0 credentials (or a service account for server-side use)
- Dependencies:
  - `google-api-client`
  - `google-oauth-client-jetty`
  - `google-api-services-drive`
  - `opencsv`
  - `commons-lang3`

## Setup

1. Enable the Google Drive API in the Google Cloud Console.
2. Create OAuth 2.0 credentials and download the client secret JSON.
3. Add the JARs (or Maven dependencies) to your project.
4. Authenticate and obtain a `Drive` service instance.
5. Use `DriveCsvManager` to read, append, or delete rows.

## Usage

```java
DriveCsvManager manager = new DriveCsvManager(driveService);

// Read all rows
List<String[]> rows = manager.readCsv(fileId);

// Append a row
manager.appendRow(fileId, new String[]{"2026-01-01", "coffee", "3.50"});

// Delete by row index
manager.deleteRow(fileId, 2);

// Delete by content match
manager.deleteByMatch(fileId, "coffee");
```

## License
MIT
