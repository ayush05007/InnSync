package service;

import model.Booking;

// Formats and prints the final booking bill / invoice
// Developed by: Ayush Dash
public class BillGenerator {

    // ── ANSI palette (mirrors Main) ───────────────────────────────────────────
    private static final String RESET  = "\u001B[0m";
    private static final String BOLD   = "\u001B[1m";
    private static final String DIM    = "\u001B[2m";
    private static final String GRAY   = "\u001B[90m";
    private static final String WHITE  = "\u001B[37m";
    private static final String BRIGHT = "\u001B[97m";
    private static final String CYAN   = "\u001B[36m";
    private static final String GREEN  = "\u001B[32m";

    private static final String LINE   = GRAY + "  ----------------------------------------------------" + RESET;

    public static String generateBill(String hotelName, Booking booking) {
        if (booking == null) throw new IllegalArgumentException("Booking cannot be null.");

        double rate   = booking.getRoom().getPricePerNight();
        int    nights = booking.getNights();
        double total  = booking.getTotalAmount();

        StringBuilder sb = new StringBuilder();

        sb.append("\n");
        sb.append(GRAY + "  ======================================================" + RESET + "\n");
        sb.append(BOLD + BRIGHT + "              INNSYNC\n" + RESET);
        sb.append(GRAY + "              Official Booking Invoice\n" + RESET);
        sb.append(GRAY + "  ======================================================" + RESET + "\n");

        sb.append("\n");
        billField(sb, "Booking ID",  booking.getBookingId());
        billField(sb, "Date",        booking.getFormattedDate());
        billField(sb, "Status",      booking.getStatus().name());
        billField(sb, "Issued By",   "InnSync Front Desk");

        sb.append("\n").append(LINE).append("\n");
        sb.append("  " + BOLD + WHITE + "GUEST" + RESET + "\n");
        billField(sb, "Customer ID", booking.getCustomer().getCustomerId());
        billField(sb, "Name",        booking.getCustomer().getFullName());
        billField(sb, "Contact",     booking.getCustomer().getContactNumber());
        billField(sb, "Email",       booking.getCustomer().getEmail());

        sb.append("\n").append(LINE).append("\n");
        sb.append("  " + BOLD + WHITE + "ROOM" + RESET + "\n");
        billField(sb, "Room",        booking.getRoom().getRoomNumber());
        billField(sb, "Type",        booking.getRoom().getRoomType());
        billField(sb, "Features",    booking.getRoom().getDescription());
        sb.append(String.format("  " + CYAN + "%-14s" + RESET + WHITE + "Rs. %,.2f / night" + RESET + "\n", "Rate", rate));
        billField(sb, "Stay",        nights + " night(s)");

        sb.append("\n").append(LINE).append("\n");
        sb.append("  " + BOLD + WHITE + "CHARGES" + RESET + "\n");
        sb.append(String.format("  " + DIM  + "%-14s" + RESET + WHITE + "Rs. %,.2f × %d night(s)" + RESET + "\n", "Room charge", rate, nights));
        sb.append(String.format("  " + DIM  + "%-14s" + RESET + WHITE + "Rs. 0.00" + RESET + "\n", "Other"));

        sb.append("\n").append(LINE).append("\n");
        sb.append(String.format("  " + BOLD + GREEN + "%-14s" + RESET + BOLD + BRIGHT + "Rs. %,.2f" + RESET + "\n", "TOTAL PAYABLE", total));

        sb.append("\n");
        sb.append(GRAY + "  ======================================================" + RESET + "\n");
        sb.append(DIM + "        Thank you for choosing InnSync.\n" + RESET);
        sb.append(GRAY + "  ======================================================" + RESET + "\n");

        return sb.toString();
    }

    private static void billField(StringBuilder sb, String key, String value) {
        sb.append(String.format("  " + CYAN + "%-14s" + RESET + WHITE + "%s" + RESET + "\n", key, value));
    }
}
