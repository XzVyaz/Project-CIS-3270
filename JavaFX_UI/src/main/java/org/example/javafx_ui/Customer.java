package org.example.javafx_ui;

// Represents a customer account.
public class Customer extends User{
    public Customer(int userId, String firstName, String lastName, String address, String zip,
                    String state, String username, String password, String email, String ssn,
                    String securityQuestion, String securityAnswer) {
        super(userId, firstName, lastName, address, zip, state, username, password, email, ssn, securityQuestion, securityAnswer);
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }
}
