package model;

import java.util.Objects;

// Class representing a registered hotel customer
// Developed by: Ayush Dash
public class Customer {
    
    private String customerId;
    private String fullName;
    private String contactNumber;
    private String email;

    // Constructor with core details
    public Customer(String customerId, String fullName, String contactNumber) {
        this(customerId, fullName, contactNumber, "N/A");
    }

    // Overloaded constructor with email
    public Customer(String customerId, String fullName, String contactNumber, String email) {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID cannot be empty.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        if (contactNumber == null || contactNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact number cannot be empty.");
        }
        this.customerId = customerId.trim().toUpperCase();
        this.fullName = fullName.trim();
        this.contactNumber = contactNumber.trim();
        this.email = (email == null || email.trim().isEmpty()) ? "N/A" : email.trim();
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName != null && !fullName.trim().isEmpty()) {
            this.fullName = fullName.trim();
        }
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        if (contactNumber != null && !contactNumber.trim().isEmpty()) {
            this.contactNumber = contactNumber.trim();
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = (email == null || email.trim().isEmpty()) ? "N/A" : email.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Customer customer = (Customer) o;
        return Objects.equals(customerId, customer.customerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerId);
    }

    @Override
    public String toString() {
        return customerId + " - " + fullName + " (" + contactNumber + ")";
    }
}
