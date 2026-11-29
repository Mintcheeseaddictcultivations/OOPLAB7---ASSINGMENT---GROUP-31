/**
 * An administrator of the shop. Has no extra fields beyond User.
 */
public class Admin extends User {

    /**
     * Constructs an admin object.
     * @param userId Unique id, format u_ followed by 10 digits
     * @param userName The admin's name
     * @param userPassword The admin's (encrypted) password
     * @param userRegisterTime Format: DD-MM-YYYY_HH:MM:SS
     * @param userRole Normally "admin"
     */
    public Admin(String userId, String userName, String userPassword,
                 String userRegisterTime, String userRole) {
        super(userId, userName, userPassword, userRegisterTime, userRole);
    }

    /** Default constructor; the role defaults to "admin". */
    public Admin() {
        super("u_0000000000", "", "", "00-00-0000_00:00:00", "admin");
    }

    /**
     * Returns the admin's attributes as a JSON-like string.
     * @return formatted string
     */
    @Override
    public String toString() {
        return super.toString();
    }
}
