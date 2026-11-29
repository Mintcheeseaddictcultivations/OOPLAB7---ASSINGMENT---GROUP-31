import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * All operations related to users: ids, passwords, validation and login.
 * This class is a Singleton.
 */
public class UserOperation {
    private static UserOperation instance;
    private static final String CHARS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private Random random = new Random();

    private UserOperation() {
    }

    /**
     * Returns the single instance of UserOperation.
     * @return UserOperation instance
     */
    public static UserOperation getInstance() {
        if (instance == null) {
            instance = new UserOperation();
        }
        return instance;
    }

    /**
     * Generates a 10-digit unique user id starting with 'u_'.
     * @return A string such as u_1234567890
     */
    public String generateUniqueUserId() {
        String newId;
        do {
            StringBuilder digits = new StringBuilder("u_");
            for (int i = 0; i < 10; i++) {
                digits.append(random.nextInt(10));
            }
            newId = digits.toString();
        } while (getUserIdExists(newId));
        return newId;
    }

    /**
     * Encrypts a password. A random string of twice the length is made, then
     * for each password letter two random letters are written first, followed
     * by the password letter. "^^" is added at the start and "$$" at the end.
     * @param userPassword The password to encrypt
     * @return Encrypted password
     */
    public String encryptPassword(String userPassword) {
        if (userPassword == null) {
            return "";
        }
        int length = userPassword.length();
        StringBuilder randomText = new StringBuilder();
        for (int i = 0; i < length * 2; i++) {
            randomText.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        StringBuilder result = new StringBuilder("^^");
        for (int i = 0; i < length; i++) {
            result.append(randomText.charAt(i * 2));
            result.append(randomText.charAt(i * 2 + 1));
            result.append(userPassword.charAt(i));
        }
        result.append("$$");
        return result.toString();
    }

    /**
     * Decrypts a password made by encryptPassword: removes "^^" and "$$",
     * then keeps every third character (the real password letters).
     * @param encryptedPassword The encrypted password
     * @return Original password, or "" if the format is wrong
     */
    public String decryptPassword(String encryptedPassword) {
        if (encryptedPassword == null || encryptedPassword.length() < 4
                || !encryptedPassword.startsWith("^^")
                || !encryptedPassword.endsWith("$$")) {
            return "";
        }
        String inner = encryptedPassword.substring(2, encryptedPassword.length() - 2);
        StringBuilder result = new StringBuilder();
        for (int i = 2; i < inner.length(); i += 3) {
            result.append(inner.charAt(i));
        }
        return result.toString();
    }

    /**
     * Checks whether a user name is already registered.
     * @param userName The username to check
     * @return true if exists, false otherwise
     */
    public boolean checkUsernameExist(String userName) {
        for (User user : getAllUsers()) {
            if (user.getUserName().equals(userName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Validates a user name: only letters or underscores, at least 5 characters.
     * @param userName The username to validate
     * @return true if valid, false otherwise
     */
    public boolean validateUsername(String userName) {
        if (userName == null || userName.length() < 5) {
            return false;
        }
        for (int i = 0; i < userName.length(); i++) {
            char c = userName.charAt(i);
            boolean isLetter = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
            if (!isLetter && c != '_') {
                return false;
            }
        }
        return true;
    }

    /**
     * Validates a password: at least 5 characters with at least one letter
     * and one number. Double quotes are not allowed because they would break
     * the text file format.
     * @param userPassword The password to validate
     * @return true if valid, false otherwise
     */
    public boolean validatePassword(String userPassword) {
        if (userPassword == null || userPassword.length() < 5) {
            return false;
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < userPassword.length(); i++) {
            char c = userPassword.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            } else if (c >= '0' && c <= '9') {
                hasDigit = true;
            } else if (c == '"') {
                return false;
            }
        }
        return hasLetter && hasDigit;
    }

    /**
     * Checks a user name and password against the stored users.
     * @param userName The username for login
     * @param userPassword The password for login
     * @return A Customer or Admin object if successful, null otherwise
     */
    public User login(String userName, String userPassword) {
        if (userName == null || userPassword == null || userPassword.isEmpty()) {
            return null;
        }
        for (User user : getAllUsers()) {
            if (user.getUserName().equals(userName)
                    && decryptPassword(user.getUserPassword()).equals(userPassword)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Reads every user (customers and admins) from data/users.txt.
     * @return list of users
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        for (String line : DataHelper.readLines(DataHelper.USERS_FILE)) {
            users.add(parseUserLine(line));
        }
        return users;
    }

    /**
     * Turns one line of users.txt into a Customer or an Admin.
     * @param line the text line
     * @return the user object
     */
    public User parseUserLine(String line) {
        String id = DataHelper.getValue(line, "user_id");
        String name = DataHelper.getValue(line, "user_name");
        String password = DataHelper.getValue(line, "user_password");
        String time = DataHelper.getValue(line, "user_register_time");
        String role = DataHelper.getValue(line, "user_role");
        if (role.equals("admin")) {
            return new Admin(id, name, password, time, role);
        }
        String email = DataHelper.getValue(line, "user_email");
        String mobile = DataHelper.getValue(line, "user_mobile");
        return new Customer(id, name, password, time, role, email, mobile);
    }

    /**
     * Finds the id of the user with the given name.
     * @param userName the user name
     * @return the user id, or "" if not found
     */
    public String getUserIdByName(String userName) {
        for (User user : getAllUsers()) {
            if (user.getUserName().equals(userName)) {
                return user.getUserId();
            }
        }
        return "";
    }

    /**
     * Checks whether a user id exists.
     * @param userId the id to look for
     * @return true if found
     */
    public boolean getUserIdExists(String userId) {
        for (User user : getAllUsers()) {
            if (user.getUserId().equals(userId)) {
                return true;
            }
        }
        return false;
    }
}
