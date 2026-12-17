package service;

import model.Booking;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

// Multithreading Task: Asynchronously exports invoices to text files
// Developed by: Ayush Dash
public class InvoiceExporter implements Runnable {

    private final String hotelName;
    private final Booking booking;
    private final String outputDir;

    public InvoiceExporter(String hotelName, Booking booking, String outputDir) {
        this.hotelName = hotelName;
        this.booking = booking;
        this.outputDir = outputDir;
    }

    @Override
    public void run() {
        System.out.println("\n[Thread: " + Thread.currentThread().getName() + "] Starting background invoice export for " + booking.getBookingId() + "...");

        try {
            // Multithreading demonstration: simulate asynchronous background processing
            Thread.sleep(1200);

            // File Handling: Ensure destination directory exists
            File dir = new File(outputDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File invoiceFile = new File(dir, "Invoice_" + booking.getBookingId() + ".txt");
            String invoiceContent = BillGenerator.generateBill(hotelName, booking);

            // File Handling: Writing text file using FileWriter and BufferedWriter
            // Demonstrating try-with-resources
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(invoiceFile))) {
                writer.write(invoiceContent);
                writer.newLine();
                writer.write("File exported on: " + java.time.LocalDateTime.now());
            }

            System.out.println("\n[Thread: " + Thread.currentThread().getName() + "] [SUCCESS] Invoice exported to: " + invoiceFile.getPath());
            System.out.print("Press ENTER to continue...");

        } catch (InterruptedException e) {
            // Exception handling for thread interruption
            System.err.println("\n[Thread: " + Thread.currentThread().getName() + "] Export interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            // Exception handling for file writing failures
            System.err.println("\n[Thread: " + Thread.currentThread().getName() + "] File writing error: " + e.getMessage());
        } finally {
            // Try-Catch-Finally demonstration
            System.out.println("[Thread: " + Thread.currentThread().getName() + "] Export task completed.");
        }
    }
}
