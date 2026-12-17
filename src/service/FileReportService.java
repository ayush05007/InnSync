package service;

import model.Booking;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Service demonstrating File Handling, Try-Catch Exception Handling, and Multithreading orchestration
// Developed by: Ayush Dash
public class FileReportService {

    private static final String INVOICE_DIR = "invoices";
    private static final String LOG_FILE = "logs/hotel_activity.log";
    private static final DateTimeFormatter LOG_TIME_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public FileReportService() {
        // Ensure directories exist
        new File(INVOICE_DIR).mkdirs();
        new File("logs").mkdirs();
    }

    // -------------------------------------------------------------
    // MULTITHREADING: Asynchronous Invoice Exporting
    // -------------------------------------------------------------
    public void exportInvoiceAsync(String hotelName, Booking booking) {
        InvoiceExporter task = new InvoiceExporter(hotelName, booking, INVOICE_DIR);
        // Create and start worker thread
        Thread exportThread = new Thread(task, "InvoiceWorker-" + booking.getBookingId());
        exportThread.start();
    }

    // -------------------------------------------------------------
    // FILE HANDLING & TRY-CATCH: Reading an exported text file
    // -------------------------------------------------------------
    public void readInvoiceFile(String bookingId) {
        File file = new File(INVOICE_DIR, "Invoice_" + bookingId.trim().toUpperCase() + ".txt");

        if (!file.exists()) {
            System.out.println("Invoice file not found for " + bookingId + ".");
            System.out.println("Expected path: " + file.getPath());
            return;
        }

        System.out.println("\n---------------- READING FILE: " + file.getName() + " ----------------");
        
        BufferedReader reader = null;
        try {
            // File Handling: FileReader and BufferedReader
            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (FileNotFoundException e) {
            // Specific exception catch
            System.err.println("File not found error: " + e.getMessage());
        } catch (IOException e) {
            // General I/O exception catch
            System.err.println("Error reading file: " + e.getMessage());
        } finally {
            // Try-Catch-Finally: Ensure file stream is closed properly
            try {
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                System.err.println("Error closing file reader: " + e.getMessage());
            }
        }
        System.out.println("---------------- END OF FILE ----------------\n");
    }

    // -------------------------------------------------------------
    // FILE HANDLING & MULTITHREADING SAFETY: Appending Audit Logs
    // -------------------------------------------------------------
    // Synchronized method to ensure thread-safety when multiple threads log simultaneously
    public synchronized void logActivity(String action) {
        String timestamp = LocalDateTime.now().format(LOG_TIME_FORMAT);
        String logEntry = "[" + timestamp + "] [Thread: " + Thread.currentThread().getName() + "] " + action;

        // File Handling: FileWriter with append=true
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOG_FILE, true))) {
            writer.write(logEntry);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Failed to write to activity log: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------
    // FILE HANDLING: Reading Audit Logs
    // -------------------------------------------------------------
    public void readActivityLog() {
        File file = new File(LOG_FILE);
        if (!file.exists() || file.length() == 0) {
            System.out.println("No activity logs recorded yet.");
            return;
        }

        System.out.println("\n---------------- HOTEL ACTIVITY AUDIT LOGS ----------------");
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int count = 0;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
                count++;
            }
            System.out.println("---------------- Total Log Entries: " + count + " ----------------\n");
        } catch (IOException e) {
            System.err.println("Error reading activity log: " + e.getMessage());
        }
    }
}
