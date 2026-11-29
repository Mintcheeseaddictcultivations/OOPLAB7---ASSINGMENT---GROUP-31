import java.util.ArrayList;
import java.util.List;

/**
 * All operations related to the admin. This class is a Singleton.
 */
public class AdminOperation {
    private static AdminOperation instance;

    private AdminOperation() {
    }

    /**
     * Returns the single instance of AdminOperation.
     * @return AdminOperation instance
     */
    public static AdminOperation getInstance() {
        if (instance == null) {
            instance = new AdminOperation();
        }
        return instance;
    }

    /**
     * Creates the admin account (username admin, password admin123).
     * Called when the system starts. Does nothing if it already exists.
     */
    public void registerAdmin() {
        UserOperation userOp = UserOperation.getInstance();
        if (userOp.checkUsernameExist("admin")) {
            return;
        }
        Admin admin = new Admin(userOp.generateUniqueUserId(), "admin",
                userOp.encryptPassword("admin123"), DataHelper.currentTime(), "admin");
        List<String> newLine = new ArrayList<>();
        newLine.add(admin.toString());
        DataHelper.appendLines(DataHelper.USERS_FILE, newLine);
    }
}
