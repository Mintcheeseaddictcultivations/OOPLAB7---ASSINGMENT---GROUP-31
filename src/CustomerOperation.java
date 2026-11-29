import java.util.ArrayList;
import java.util.List;

/**
 * All operations related to customers. This class is a Singleton.
 */
public class CustomerOperation {
    private static CustomerOperation instance;

    private CustomerOperation() {
    }

    /**
     * Returns the single instance of CustomerOperation.
     * @return CustomerOperation instance
     */
    public static CustomerOperation getInstance() {
        if (instance == null) {
            instance = new CustomerOperation();
        }
        return instance;
    }

    /**
     * Validates an email in the form username@domain.extension.
     * @param userEmail The email to validate
     * @return true if valid, false otherwise
     */
    public boolean validateEmail(String userEmail) {
        if (userEmail == null) {
            return false;
        }
        return userEmail.matches("[A-Za-z0-9._-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+");
    }

    /**
     * Validates a mobile number: exactly 10 digits, starting with 04 or 03.
     * @param userMobile The mobile number to validate
     * @return true if valid, false otherwise
     */
    public boolean validateMobile(String userMobile) {
        if (userMobile == null) {
            return false;
        }
        return userMobile.matches("0[34][0-9]{8}");
    }

    /**
     * Registers a new customer and saves it into data/users.txt.
     * @param userName Customer's username
     * @param userPassword Customer's password
     * @param userEmail Customer's email
     * @param userMobile Customer's mobile number
     * @return true if success, false if failure
     */
    public boolean registerCustomer(String userName, String userPassword,
                                    String userEmail, String userMobile) {
        UserOperation userOp = UserOperation.getInstance();
        if (!userOp.validateUsername(userName) || !userOp.validatePassword(userPassword)
                || !validateEmail(userEmail) || !validateMobile(userMobile)) {
            return false;
        }
        if (userOp.checkUsernameExist(userName)) {
            return false;
        }
        Customer customer = new Customer(userOp.generateUniqueUserId(), userName,
                userOp.encryptPassword(userPassword), DataHelper.currentTime(),
                "customer", userEmail, userMobile);
        List<String> newLine = new ArrayList<>();
        newLine.add(customer.toString());
        return DataHelper.appendLines(DataHelper.USERS_FILE, newLine);
    }

    /**
     * Updates one attribute of a customer after validating the new value.
     * Allowed attributes: user_name, user_password, user_email, user_mobile.
     * @param attributeName The attribute to update
     * @param value The new value
     * @param customerObject The customer object to update
     * @return true if updated, false if failed
     */
    public boolean updateProfile(String attributeName, String value,
                                 Customer customerObject) {
        if (attributeName == null || value == null || customerObject == null) {
            return false;
        }
        UserOperation userOp = UserOperation.getInstance();
        Customer updated = new Customer(
                customerObject.getUserId(),
                customerObject.getUserName(),
                customerObject.getUserPassword(),
                customerObject.getUserRegisterTime(),
                customerObject.getUserRole(),
                customerObject.getUserEmail(),
                customerObject.getUserMobile());
        if (attributeName.equals("user_name")) {
            if (!userOp.validateUsername(value) || userOp.checkUsernameExist(value)) {
                return false;
            }
            updated.setUserName(value);
        } else if (attributeName.equals("user_password")) {
            if (!userOp.validatePassword(value)) {
                return false;
            }
            updated.setUserPassword(userOp.encryptPassword(value));
        } else if (attributeName.equals("user_email")) {
            if (!validateEmail(value)) {
                return false;
            }
            updated.setUserEmail(value);
        } else if (attributeName.equals("user_mobile")) {
            if (!validateMobile(value)) {
                return false;
            }
            updated.setUserMobile(value);
        } else {
            return false;
        }
        // Replace the old line of this customer with the new text.
        List<String> lines = DataHelper.readLines(DataHelper.USERS_FILE);
        boolean found = false;
        for (int i = 0; i < lines.size(); i++) {
            if (DataHelper.getValue(lines.get(i), "user_id").equals(customerObject.getUserId())) {
                lines.set(i, updated.toString());
                found = true;
            }
        }
        if (!found || !DataHelper.writeLines(DataHelper.USERS_FILE, lines)) {
            return false;
        }
        customerObject.setUserName(updated.getUserName());
        customerObject.setUserPassword(updated.getUserPassword());
        customerObject.setUserEmail(updated.getUserEmail());
        customerObject.setUserMobile(updated.getUserMobile());
        return true;
    }

    /**
     * Deletes a customer from data/users.txt.
     * @param customerId The ID of the customer to delete
     * @return true if deleted, false if failed
     */
    public boolean deleteCustomer(String customerId) {
        List<String> lines = DataHelper.readLines(DataHelper.USERS_FILE);
        List<String> kept = new ArrayList<>();
        boolean found = false;
        for (String line : lines) {
            boolean sameId = DataHelper.getValue(line, "user_id").equals(customerId);
            boolean isCustomer = DataHelper.getValue(line, "user_role").equals("customer");
            if (sameId && isCustomer) {
                found = true;
            } else {
                kept.add(line);
            }
        }
        if (!found) {
            return false;
        }
        return DataHelper.writeLines(DataHelper.USERS_FILE, kept);
    }

    /**
     * Gets one page (max 10) of customers.
     * @param pageNumber The page number to retrieve
     * @return The customers on that page, the page number and total pages
     */
    public CustomerListResult getCustomerList(int pageNumber) {
        List<Customer> all = new ArrayList<>();
        for (User user : UserOperation.getInstance().getAllUsers()) {
            if (user instanceof Customer) {
                all.add((Customer) user);
            }
        }
        int totalPages = DataHelper.totalPages(all.size());
        int page = DataHelper.fixPage(pageNumber, totalPages);
        int start = (page - 1) * DataHelper.PAGE_SIZE;
        int end = Math.min(start + DataHelper.PAGE_SIZE, all.size());
        List<Customer> pageList = new ArrayList<>();
        for (int i = start; i < end; i++) {
            pageList.add(all.get(i));
        }
        return new CustomerListResult(pageList, page, totalPages);
    }

    /** Removes all customers from data/users.txt (the admin is kept). */
    public void deleteAllCustomers() {
        List<String> kept = new ArrayList<>();
        for (String line : DataHelper.readLines(DataHelper.USERS_FILE)) {
            if (!DataHelper.getValue(line, "user_role").equals("customer")) {
                kept.add(line);
            }
        }
        DataHelper.writeLines(DataHelper.USERS_FILE, kept);
    }
}
