import exception.BookingException;
import model.*;
import service.BillGenerator;
import service.BookingService;
import service.DatabaseService;
import service.FileReportService;
import service.Hotel;

import java.util.List;
import java.util.Scanner;

// Main console driver class for InnSync Hotel Management & Booking System
// Developed by: Ayush Dash
public class Main {

    // ── Minimalist dark colour palette (ANSI) ─────────────────────────────────
    private static final String RESET   = "\u001B[0m";
    private static final String BOLD    = "\u001B[1m";
    private static final String DIM     = "\u001B[2m";

    // Neutral tones
    private static final String GRAY    = "\u001B[90m";   // dim gray  – borders, separators
    private static final String WHITE   = "\u001B[37m";   // soft white – body text
    private static final String BRIGHT  = "\u001B[97m";   // bright white – values / emphasis

    // Accent (used sparingly)
    private static final String CYAN    = "\u001B[36m";   // dim cyan  – labels, menu numbers
    private static final String GREEN   = "\u001B[32m";   // muted green – success
    private static final String RED     = "\u001B[31m";   // muted red  – errors
    private static final String YELLOW  = "\u001B[33m";   // amber      – warnings / prompts

    // Separator strings
    private static final String LINE_HEAVY = GRAY + "========================================================================" + RESET;
    private static final String LINE_LIGHT = GRAY + "------------------------------------------------------------------------" + RESET;

    private static final String DB_FILE = "data/hotel.db";
    private static final Scanner scanner = new Scanner(System.in);

    private static Hotel hotel;
    private static BookingService bookingService;
    private static DatabaseService dbService;
    private static FileReportService fileReportService;

    public static void main(String[] args) {
        hotel = new Hotel("InnSync");
        fileReportService = new FileReportService();

        clearScreen();
        println(GRAY + "  initialising system..." + RESET);

        // Try-Catch demonstration for database connection
        try {
            dbService = new DatabaseService(DB_FILE);
            dbService.loadData(hotel);
            bookingService = new BookingService(hotel);
            fileReportService.logActivity("System started successfully.");
            println(GREEN + "  [OK] " + WHITE + "System ready." + RESET);
        } catch (Exception e) {
            System.err.println(RED + "  [ERR] Startup error: " + e.getMessage() + RESET);
            fileReportService.logActivity("System startup encountered an error: " + e.getMessage());
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt(label("›") + " Choice: ", -1);

            switch (choice) {
                case 1:  showAllRooms();           break;
                case 2:  addNewRoom();             break;
                case 3:  showAvailableRooms();     break;
                case 4:  registerCustomer();       break;
                case 5:  showAllCustomers();       break;
                case 6:  searchCustomer();         break;
                case 7:  createBooking();          break;
                case 8:  showAllBookings();        break;
                case 9:  searchBooking();          break;
                case 10: cancelBooking();          break;
                case 11: generateInvoice();        break;
                case 12: viewExportedInvoiceFile();break;
                case 13: viewActivityLogFile();    break;
                case 14: saveData();               break;
                case 0:  saveAndExit(); running = false; break;
                default:
                    warn("Invalid choice. Enter a number between 0 and 14.");
            }

            if (running) pressEnterToContinue();
        }
    }

    // ── Menu ──────────────────────────────────────────────────────────────────

    private static void printMenu() {
        System.out.println();
        System.out.println(LINE_HEAVY);
        System.out.println(BOLD + BRIGHT + "    INNSYNC  " + RESET + GRAY + "·" + RESET + CYAN + "  Hotel Management & Booking System" + RESET);
        System.out.println(LINE_HEAVY);

        menuItem(" 1", "View all rooms");
        menuItem(" 2", "Add a new room");
        menuItem(" 3", "Available rooms  (filter by category)");
        menuItem(" 4", "Register customer");
        menuItem(" 5", "View all customers");
        menuItem(" 6", "Search customer by ID");
        menuItem(" 7", "Book a room");
        menuItem(" 8", "View all bookings");
        menuItem(" 9", "Search booking by ID");
        menuItem("10", "Cancel a booking");
        menuItem("11", "Generate invoice  (background export)");
        menuItem("12", "Read exported invoice file");
        menuItem("13", "View activity audit log");
        menuItem("14", "Save database");
        System.out.println(LINE_LIGHT);
        menuItem(" 0", "Save and exit");
        System.out.println(LINE_HEAVY);
    }

    private static void menuItem(String num, String label) {
        System.out.println("  " + CYAN + num + RESET + GRAY + "  " + RESET + WHITE + label + RESET);
    }

    // ── Sections ──────────────────────────────────────────────────────────────

    private static void showAllRooms() {
        sectionHeader("ALL ROOMS");
        List<Room> rooms = hotel.getAllRooms();
        if (rooms.isEmpty()) { warn("No rooms found."); return; }
        printRoomHeader();
        for (Room r : rooms) printRoomRow(r);
        System.out.println(LINE_LIGHT);
        info("Total rooms: " + rooms.size());
    }

    private static void addNewRoom() {
        sectionHeader("ADD ROOM");

        String roomNumber = readString(label("Room Number") + ": ");
        if (roomNumber.isEmpty()) { warn("Room number cannot be empty."); return; }
        if (hotel.searchRoom(roomNumber) != null) {
            error("Room " + roomNumber + " already exists.");
            return;
        }

        System.out.println();
        System.out.println(WHITE + "  Room type:" + RESET);
        subItem("1", "Single Room");
        subItem("2", "Double Room");
        subItem("3", "Suite Room");
        int typeChoice = readIntInRange(label("Type (1-3)") + ": ", 1, 3);

        double defaultPrice = typeChoice == 3 ? 5500.0 : typeChoice == 2 ? 2800.0 : 1500.0;
        double price = readPositiveDouble(label("Nightly Rate (INR)") + " [" + GRAY + "default " + defaultPrice + RESET + "]: ", defaultPrice);

        Room newRoom = typeChoice == 2 ? new DoubleRoom(roomNumber, price)
                     : typeChoice == 3 ? new SuiteRoom(roomNumber, price)
                     : new SingleRoom(roomNumber, price);

        try {
            hotel.addRoom(newRoom);
            dbService.saveRoom(newRoom);
            fileReportService.logActivity("New room added: Room " + roomNumber + " (" + newRoom.getRoomType() + ")");
            success("Room " + roomNumber + " (" + newRoom.getRoomType() + ") added successfully.");
        } catch (BookingException e) {
            error("Error adding room: " + e.getMessage());
        } catch (Exception e) {
            error("Unexpected error: " + e.getMessage());
        }
    }

    private static void showAvailableRooms() {
        sectionHeader("AVAILABLE ROOMS");
        System.out.println(WHITE + "  Filter:" + RESET);
        subItem("1", "All available rooms");
        subItem("2", "Filter by category");
        int opt = readIntInRange(label("Option (1-2)") + ": ", 1, 2);

        List<Room> list;
        if (opt == 2) {
            System.out.println();
            System.out.println(WHITE + "  Category:" + RESET);
            subItem("1", "Single Room");
            subItem("2", "Double Room");
            subItem("3", "Suite Room");
            int cat = readIntInRange(label("Category (1-3)") + ": ", 1, 3);
            String catStr = cat == 2 ? "Double" : cat == 3 ? "Suite" : "Single";
            list = hotel.getAvailableRooms(catStr);
        } else {
            list = hotel.getAvailableRooms();
        }

        if (list.isEmpty()) { warn("No available rooms found."); return; }
        System.out.println();
        printRoomHeader();
        for (Room r : list) printRoomRow(r);
        System.out.println(LINE_LIGHT);
        info("Available: " + list.size());
    }

    private static void registerCustomer() {
        sectionHeader("REGISTER CUSTOMER");

        String id = readString(label("Customer ID  (e.g. CUST-101)") + ": ");
        if (id.isEmpty()) { warn("Customer ID cannot be empty."); return; }
        if (hotel.searchCustomer(id) != null) { error("Customer ID already exists."); return; }

        String name = readString(label("Full Name") + ": ");
        if (name.isEmpty()) { warn("Name cannot be empty."); return; }

        String contact = readContactNumber(label("Contact Number  (7-15 digits)") + ": ");
        String email   = readString(label("Email  (optional, Enter to skip)") + ": ");

        Customer c = new Customer(id, name, contact, email);
        try {
            hotel.registerCustomer(c);
            dbService.saveCustomer(c);
            fileReportService.logActivity("Customer registered: " + name + " (ID: " + id + ")");
            success("Customer " + name + " registered.");
        } catch (BookingException e) {
            error("Registration failed: " + e.getMessage());
        } catch (Exception e) {
            error("Database error: " + e.getMessage());
        }
    }

    private static void showAllCustomers() {
        sectionHeader("REGISTERED CUSTOMERS");
        List<Customer> list = hotel.getAllCustomers();
        if (list.isEmpty()) { warn("No customers found."); return; }

        System.out.printf("  " + CYAN + "%-12s" + RESET + GRAY + " │ " + RESET +
                          CYAN + "%-22s" + RESET + GRAY + " │ " + RESET +
                          CYAN + "%-16s" + RESET + GRAY + " │ " + RESET +
                          CYAN + "%-25s" + RESET + "\n",
                "ID", "Name", "Contact", "Email");
        System.out.println(LINE_LIGHT);
        for (Customer c : list) {
            System.out.printf("  " + WHITE + "%-12s" + RESET + GRAY + " │ " + RESET +
                              BRIGHT + "%-22s" + RESET + GRAY + " │ " + RESET +
                              WHITE + "%-16s" + RESET + GRAY + " │ " + RESET +
                              DIM + "%-25s" + RESET + "\n",
                    c.getCustomerId(), c.getFullName(), c.getContactNumber(), c.getEmail());
        }
        System.out.println(LINE_LIGHT);
        info("Total customers: " + list.size());
    }

    private static void searchCustomer() {
        sectionHeader("SEARCH CUSTOMER");
        String id = readString(label("Customer ID") + ": ");
        if (id.isEmpty()) { warn("Customer ID cannot be empty."); return; }

        Customer c = hotel.searchCustomer(id);
        if (c == null) {
            warn("Customer not found.");
        } else {
            System.out.println();
            field("ID",      c.getCustomerId());
            field("Name",    c.getFullName());
            field("Contact", c.getContactNumber());
            field("Email",   c.getEmail());
        }
    }

    private static void createBooking() {
        sectionHeader("BOOK A ROOM");

        List<Room> avail = hotel.getAvailableRooms();
        if (avail.isEmpty()) { warn("No rooms available. All rooms are occupied."); return; }

        String customerId = readString(label("Customer ID") + ": ");
        if (customerId.isEmpty()) { warn("Customer ID cannot be empty."); return; }

        Customer customer = hotel.searchCustomer(customerId);
        if (customer == null) {
            warn("Customer not found. Register first using option 4.");
            return;
        }

        System.out.println();
        info("Available rooms:");
        printRoomHeader();
        for (Room r : avail) printRoomRow(r);
        System.out.println(LINE_LIGHT);

        String roomNumber = readString(label("Room Number to book") + ": ");
        if (roomNumber.isEmpty()) { warn("Room number cannot be empty."); return; }

        Room room = hotel.searchRoom(roomNumber);
        if (room == null)          { error("Room " + roomNumber + " does not exist."); return; }
        if (!room.isAvailable())   { error("Room " + roomNumber + " is currently occupied."); return; }

        int nights = readPositiveInt(label("Number of Nights  (>= 1)") + ": ");

        try {
            Booking b = bookingService.createBooking(customerId, roomNumber, nights);
            dbService.saveBooking(b);
            fileReportService.logActivity("Booking confirmed: ID " + b.getBookingId() +
                    " for " + customer.getFullName() + " (Room " + roomNumber + ")");

            System.out.println();
            System.out.println(LINE_LIGHT);
            success("Booking confirmed.");
            field("Booking ID",   b.getBookingId());
            field("Room",         room.getRoomNumber() + "  (" + room.getRoomType() + ")");
            field("Nights",       String.valueOf(nights));
            System.out.printf("  " + CYAN + "%-14s" + RESET + BRIGHT + "Rs. %,.2f" + RESET + "\n",
                    "Total Amount", b.getTotalAmount());
            System.out.println(LINE_LIGHT);
        } catch (BookingException e) {
            error("Booking failed: " + e.getMessage());
        } catch (Exception e) {
            error("Error: " + e.getMessage());
        }
    }

    private static void showAllBookings() {
        sectionHeader("ALL BOOKINGS");
        List<Booking> list = hotel.getAllBookings();
        if (list.isEmpty()) { warn("No bookings found."); return; }

        System.out.printf("  " + CYAN + "%-10s │ %-18s │ %-6s │ %-6s │ %-13s │ %-10s │ %-10s" + RESET + "\n",
                "Booking ID", "Customer", "Room", "Nights", "Total (INR)", "Date", "Status");
        System.out.println(LINE_LIGHT);

        for (Booking b : list) {
            String statusColour = b.getStatus() == BookingStatus.ACTIVE   ? GREEN
                                : b.getStatus() == BookingStatus.CANCELLED ? RED
                                : GRAY;
            System.out.printf("  " + WHITE + "%-10s" + RESET + GRAY + " │ " + RESET +
                              BRIGHT + "%-18s" + RESET + GRAY + " │ " + RESET +
                              WHITE + "%-6s" + RESET + GRAY + " │ " + RESET +
                              WHITE + "%-6d" + RESET + GRAY + " │ " + RESET +
                              WHITE + "Rs.%-10.2f" + RESET + GRAY + " │ " + RESET +
                              DIM + "%-10s" + RESET + GRAY + " │ " + RESET +
                              statusColour + "%-10s" + RESET + "\n",
                    b.getBookingId(),
                    truncate(b.getCustomer().getFullName(), 18),
                    b.getRoom().getRoomNumber(),
                    b.getNights(),
                    b.getTotalAmount(),
                    b.getFormattedDate(),
                    b.getStatus());
        }
        System.out.println(LINE_LIGHT);
    }

    private static void searchBooking() {
        sectionHeader("SEARCH BOOKING");
        String id = readString(label("Booking ID") + ": ");
        if (id.isEmpty()) { warn("Booking ID cannot be empty."); return; }

        try {
            Booking b = hotel.getBooking(id);
            System.out.println();
            field("Booking ID", b.getBookingId());
            field("Date",       b.getFormattedDate());
            field("Status",     b.getStatus().name());
            field("Customer",   b.getCustomer().getFullName() + "  (" + b.getCustomer().getCustomerId() + ")");
            field("Room",       b.getRoom().getRoomNumber() + "  (" + b.getRoom().getRoomType() + ")");
            field("Nights",     String.valueOf(b.getNights()));
            System.out.printf("  " + CYAN + "%-14s" + RESET + BRIGHT + "Rs. %,.2f" + RESET + "\n",
                    "Total Cost", b.getTotalAmount());
        } catch (BookingException e) {
            error(e.getMessage());
        }
    }

    private static void cancelBooking() {
        sectionHeader("CANCEL BOOKING");
        String id = readString(label("Booking ID") + ": ");
        if (id.isEmpty()) { warn("Booking ID cannot be empty."); return; }

        try {
            Booking b = hotel.getBooking(id);
            if (b.getStatus() == BookingStatus.CANCELLED) {
                warn("Booking " + id + " is already cancelled.");
                return;
            }

            System.out.println();
            field("Guest",   b.getCustomer().getFullName());
            field("Room",    b.getRoom().getRoomNumber());
            field("Nights",  String.valueOf(b.getNights()));
            System.out.printf("  " + CYAN + "%-14s" + RESET + BRIGHT + "Rs. %,.2f" + RESET + "\n",
                    "Total", b.getTotalAmount());
            System.out.println();

            if (readYesNo(YELLOW + "  Confirm cancellation? (y/n): " + RESET)) {
                bookingService.cancelBooking(id);
                dbService.updateBookingStatus(id, "CANCELLED");
                dbService.updateRoomAvailability(b.getRoom().getRoomNumber(), true);
                fileReportService.logActivity("Booking cancelled: ID " + id +
                        " (Room " + b.getRoom().getRoomNumber() + " freed)");
                success("Booking " + id + " cancelled. Room " + b.getRoom().getRoomNumber() + " is now free.");
            } else {
                info("Cancellation aborted.");
            }
        } catch (BookingException e) {
            error(e.getMessage());
        }
    }

    private static void generateInvoice() {
        sectionHeader("INVOICE");
        String id = readString(label("Booking ID") + ": ");
        if (id.isEmpty()) { warn("Booking ID cannot be empty."); return; }

        try {
            Booking b = hotel.getBooking(id);
            System.out.println(BillGenerator.generateBill(hotel.getHotelName(), b));

            // Multithreading demonstration: Asynchronous file export
            if (readYesNo(YELLOW + "  Export to text file in background thread? (y/n): " + RESET)) {
                fileReportService.exportInvoiceAsync(hotel.getHotelName(), b);
                fileReportService.logActivity("Invoice export thread dispatched for booking ID: " + id);
                success("Export thread started. File will be written to invoices/.");
            }
        } catch (BookingException e) {
            error(e.getMessage());
        }
    }

    // File Handling demonstration
    private static void viewExportedInvoiceFile() {
        sectionHeader("READ INVOICE FILE");
        String bookingId = readString(label("Booking ID  (e.g. BK-1001)") + ": ");
        if (bookingId.isEmpty()) { warn("Booking ID cannot be empty."); return; }
        fileReportService.readInvoiceFile(bookingId);
    }

    // File Handling demonstration
    private static void viewActivityLogFile() {
        sectionHeader("ACTIVITY LOG");
        fileReportService.readActivityLog();
    }

    private static void saveData() {
        dbService.saveAll(hotel);
        fileReportService.logActivity("Manual database synchronization performed.");
        success("Database synchronised.");
    }

    private static void saveAndExit() {
        dbService.saveAll(hotel);
        fileReportService.logActivity("System saved and shutdown cleanly.");
        System.out.println();
        System.out.println(LINE_HEAVY);
        System.out.println(GRAY + "  Saving..." + RESET);
        success("Goodbye  —  " + hotel.getHotelName());
        System.out.println(LINE_HEAVY);
    }

    // ── UI Primitives ─────────────────────────────────────────────────────────

    private static void clearScreen() {
        // Works on most ANSI terminals
        System.out.print("\u001B[2J\u001B[H");
        System.out.flush();
    }

    private static void sectionHeader(String title) {
        System.out.println();
        System.out.println(LINE_LIGHT);
        System.out.println("  " + BOLD + BRIGHT + title + RESET);
        System.out.println(LINE_LIGHT);
    }

    private static void printRoomHeader() {
        System.out.printf("  " + CYAN + "%-8s │ %-14s │ %-13s │ %-10s │ %-32s" + RESET + "\n",
                "Room", "Type", "Rate (INR)", "Status", "Features");
        System.out.println(LINE_LIGHT);
    }

    private static void printRoomRow(Room r) {
        String statusClr = r.isAvailable() ? GREEN : RED;
        System.out.printf("  " + WHITE + "%-8s" + RESET + GRAY + " │ " + RESET +
                          WHITE + "%-14s" + RESET + GRAY + " │ " + RESET +
                          BRIGHT + "Rs.%-10.2f" + RESET + GRAY + " │ " + RESET +
                          statusClr + "%-10s" + RESET + GRAY + " │ " + RESET +
                          DIM + "%-32s" + RESET + "\n",
                r.getRoomNumber(),
                r.getRoomType(),
                r.getPricePerNight(),
                (r.isAvailable() ? "Available" : "Occupied"),
                truncate(r.getDescription(), 32));
    }

    // Coloured output helpers
    private static void println(String msg)  { System.out.println(msg); }
    private static void success(String msg)  { System.out.println("  " + GREEN  + "[OK] " + WHITE + msg + RESET); }
    private static void error(String msg)    { System.out.println("  " + RED    + "[!!] " + WHITE + msg + RESET); }
    private static void warn(String msg)     { System.out.println("  " + YELLOW + " [!] " + WHITE + msg + RESET); }
    private static void info(String msg)     { System.out.println("  " + GRAY   + msg + RESET); }
    private static void field(String k, String v) {
        System.out.printf("  " + CYAN + "%-14s" + RESET + BRIGHT + "%s" + RESET + "\n", k, v);
    }
    private static String label(String text) { return CYAN + "  " + text + RESET; }
    private static void subItem(String num, String text) {
        System.out.println("    " + GRAY + num + "." + RESET + "  " + WHITE + text + RESET);
    }

    private static String truncate(String text, int maxLen) {
        if (text == null) return "";
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen - 1) + "...";
    }

    // ── Input Helpers ─────────────────────────────────────────────────────────

    private static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // Try-Catch demonstration for Integer input validation
    private static int readInt(String prompt, int defaultVal) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return defaultVal;
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                warn("Enter a whole number.");
            }
        }
    }

    // Reads an integer within [min, max] inclusive
    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                warn("Enter a number between " + min + " and " + max + ".");
                continue;
            }
            try {
                int val = Integer.parseInt(input);
                if (val >= min && val <= max) return val;
                warn("Enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                warn("Invalid input. Enter a whole number.");
            }
        }
    }

    // Reads a positive integer (>= 1)
    private static int readPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) { warn("Enter a positive whole number."); continue; }
            try {
                int val = Integer.parseInt(input);
                if (val >= 1) return val;
                warn("Value must be 1 or greater.");
            } catch (NumberFormatException e) {
                warn("Invalid input. Enter a positive whole number.");
            }
        }
    }

    // Try-Catch demonstration for Decimal input validation
    private static double readPositiveDouble(String prompt, double defaultVal) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return defaultVal;
            try {
                double val = Double.parseDouble(input);
                if (val > 0) return val;
                warn("Price must be greater than zero.");
            } catch (NumberFormatException e) {
                warn("Invalid input. Enter a positive decimal value.");
            }
        }
    }

    // Reads a y/n confirmation; re-prompts on unrecognised input
    private static boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("y") || input.equalsIgnoreCase("yes")) return true;
            if (input.equalsIgnoreCase("n") || input.equalsIgnoreCase("no"))  return false;
            warn("Enter 'y' or 'n'.");
        }
    }

    // Reads and validates a contact number (7-15 digits)
    private static String readContactNumber(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) { warn("Contact number cannot be empty."); continue; }
            String digits = input.replaceAll("[\\s+\\-()]", "");
            if (digits.matches("\\d{7,15}")) return input;
            warn("Invalid contact number. 7-15 digits required (spaces, +, - allowed).");
        }
    }

    private static void pressEnterToContinue() {
        System.out.println();
        System.out.print(GRAY + "  Press ENTER to continue..." + RESET);
        scanner.nextLine();
    }
}
