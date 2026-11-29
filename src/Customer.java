/**
 * A customer of the shop. Extends User with an email and a mobile number.
 */
public class Customer extends User {
    private String userEmail;
    private String userMobile;

    /**
     * Constructs a customer object.
     * @param userId Unique id, format u_ followed by 10 digits
     * @param userName The customer's name
     * @param userPassword The customer's (encrypted) password
     * @param userRegisterTime Format: DD-MM-YYYY_HH:MM:SS
     * @param userRole Normally "customer"
     * @param userEmail The customer's email address
     * @param userMobile The customer's mobile number
     */
    public Customer(String userId, String userName, String userPassword,
                    String userRegisterTime, String userRole,
                    String userEmail, String userMobile) {
        super(userId, userName, userPassword, userRegisterTime, userRole);
        this.userEmail = userEmail;
        this.userMobile = userMobile;
    }

    /** Default constructor with default values. */
    public Customer() {
        super();
        this.userEmail = "";
        this.userMobile = "";
    }

    /** @return the email address */
    public String getUserEmail() {
        return userEmail;
    }

    /** @return the mobile number */
    public String getUserMobile() {
        return userMobile;
    }

    /** @param userEmail the new email address */
    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    /** @param userMobile the new mobile number */
    public void setUserMobile(String userMobile) {
        this.userMobile = userMobile;
    }

    /**
     * Returns the customer information as a JSON-like string.
     * @return formatted string
     */
    @Override
    public String toString() {
        // Reuse the User text, remove its closing "}", then add our two fields.
        String base = super.toString();
        base = base.substring(0, base.length() - 1);
        return base + ", \"user_email\":\"" + userEmail + "\", "
                + "\"user_mobile\":\"" + userMobile + "\"}";
    }
}

// This files adds Customer, Admin, Product and Order model classes
