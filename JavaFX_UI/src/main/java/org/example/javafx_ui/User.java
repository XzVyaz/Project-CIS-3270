package org.example.javafx_ui;

// Shared data and behavior for system users.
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

    // Return the user's role.
    public abstract String getRole();

    // Expose user details through getters.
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
