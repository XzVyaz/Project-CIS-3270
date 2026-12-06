package org.example.javafx_ui;

// Represents an administrator account.
public class Admin extends User{
    public Admin(int userId, String firstName, String lastName, String address, String zip,
                 String state, String username, String password, String email, String ssn,
                 String securityQuestion, String securityAnswer) {
        super(userId, firstName, lastName, address, zip, state, username, password, email, ssn, securityQuestion, securityAnswer);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
