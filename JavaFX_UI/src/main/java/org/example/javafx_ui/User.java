package org.example.javafx_ui;

// Abstract base class to represent system user
public abstract class User {

    private int userId;
    private String firstName;
    private String lastName;
    private String address;
    private String zip;
    private String state;
    private String username;
    private String password;
    private String email;
    private String ssn;
    private String securityQuestion;
    private String securityAnswer;

    public User(int userId, String firstName, String lastName, String address, String zip,
                String state, String username, String password, String email, String ssn,
                String securityQuestion, String securityAnswer) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.zip = zip;
        this.state = state;
        this.username = username;
        this.password = password;
        this.email = email;
        this.ssn = ssn;
        this.securityQuestion = securityQuestion;
        this.securityAnswer = securityAnswer;
    }

    // Abstract method for Polymorphism
    public abstract String getRole();

    // Getters & Setters (Encapsulation)
    public int getUserId() { return userId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getAddress() { return address; }
    public String getZip() { return zip; }
    public String getState() { return state; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public String getSsn() { return ssn; }
    public String getSecurityQuestion() { return securityQuestion; }
    public String getSecurityAnswer() { return securityAnswer; }
}

