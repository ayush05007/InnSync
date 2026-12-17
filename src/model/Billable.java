package model;

// Interface for items/services that can generate an invoice
public interface Billable {
    String getBillableId();
    double calculateTotalAmount();
    String getBillDetails();
}
