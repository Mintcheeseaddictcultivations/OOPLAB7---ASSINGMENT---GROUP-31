import java.util.List;

/**
 * Main control class of the e-commerce system. It shows the menus, reads the
 * user's choices (through IOInterface) and calls the operation classes.
 */
public class Main {
    private static final IOInterface io = IOInterface.getInstance();
    private static final UserOperation userOp = UserOperation.getInstance();
    private static final CustomerOperation customerOp = CustomerOperation.getInstance();
    private static final AdminOperation adminOp = AdminOperation.getInstance();
    private static final ProductOperation productOp = ProductOperation.getInstance();
    private static final OrderOperation orderOp = OrderOperation.getInstance();

    /**
     * Program entry point.
     * @param args not used
     */
    public static void main(String[] args) {
        try {
            startUp();
            runMainMenu();
        } catch (IOInterface.InputClosedException e) {
            io.printMessage("\nInput closed. Goodbye!");
        } catch (Exception e) {
            io.printErrorMessage("Main", "Unexpected error: " + e.getMessage());
        }
        ChartHelper.shutdown();
    }

    /** Creates the data folders, the admin account and loads the products. */
    private static void startUp() {
        DataHelper.createFolders();
        adminOp.registerAdmin();
        if (productOp.getProductList(1).getProducts().isEmpty()) {
            productOp.extractProductsFromFiles();
            int count = productOp.getAllProducts().size();
            if (count == 0) {
                io.printMessage("No products loaded. Put your product .csv files in data/product/ and restart.");
            } else {
                io.printMessage(count + " products loaded from data/product/.");
            }
        }
    }

    /** Shows the login menu until the user chooses Quit. */
    private static void runMainMenu() {
        boolean running = true;
        while (running) {
            io.mainMenu();
            try {
                String choice = io.getUserInput("Enter your choice: ", 1)[0];
                switch (choice) {
                    case "1":
                        handleLogin();
                        break;
                    case "2":
                        handleRegister();
                        break;
                    case "3":
                        io.printMessage("Goodbye!");
                        running = false;
                        break;
                    default:
                        io.printErrorMessage("Main menu", "Please enter 1, 2 or 3.");
                }
            } catch (IOInterface.InputClosedException e) {
                throw e;
            } catch (Exception e) {
                io.printErrorMessage("Main menu", "Something went wrong: " + e.getMessage());
            }
        }
    }

    /** Asks for a username and password and opens the right menu. */
    private static void handleLogin() {
        String[] input = io.getUserInput("Enter username and password: ", 2);
        User user = userOp.login(input[0], input[1]);
        if (user == null) {
            io.printErrorMessage("Login", "Wrong username or password.");
            return;
        }
        io.printMessage("\nLogin successful. Welcome, " + user.getUserName() + "!");
        if (user instanceof Admin) {
            runAdminMenu();
        } else {
            runCustomerMenu((Customer) user);
        }
    }

    /** Asks for the details of a new customer and registers them. */
    private static void handleRegister() {
        String[] in = io.getUserInput("Enter username, password, email and mobile (separated by spaces): ", 4);
        if (!userOp.validateUsername(in[0])) {
            io.printErrorMessage("Register", "Username must be at least 5 characters, letters or underscores only.");
        } else if (userOp.checkUsernameExist(in[0])) {
            io.printErrorMessage("Register", "That username is already taken.");
        } else if (!userOp.validatePassword(in[1])) {
            io.printErrorMessage("Register", "Password must be at least 5 characters with a letter and a number (no \" allowed).");
        } else if (!customerOp.validateEmail(in[2])) {
            io.printErrorMessage("Register", "Email must look like name@domain.com.");
        } else if (!customerOp.validateMobile(in[3])) {
            io.printErrorMessage("Register", "Mobile must be 10 digits and start with 04 or 03.");
        } else if (customerOp.registerCustomer(in[0], in[1], in[2], in[3])) {
            io.printMessage("Registration successful. You can now log in.");
        } else {
            io.printErrorMessage("Register", "Could not save the customer.");
        }
    }

    /** Admin menu loop. */
    private static void runAdminMenu() {
        boolean loggedIn = true;
        while (loggedIn) {
            io.adminMenu();
            try {
                String choice = io.getUserInput("Enter your choice: ", 1)[0];
                switch (choice) {
                    case "1":
                        browseProducts("admin", null);
                        break;
                    case "2":
                        handleRegister();
                        break;
                    case "3":
                        browseCustomers();
                        break;
                    case "4":
                        browseOrders("admin", "");
                        break;
                    case "5":
                        if (productOp.getAllProducts().isEmpty()) {
                            io.printErrorMessage("Generate test data",
                                    "No products available. Add products first before generating test data.");
                        } else {
                            orderOp.generateTestOrderData();
                            io.printMessage("Test data generated (10 customers with password test12345).");
                        }
                        break;
                    case "6":
                        generateAllFigures();
                        break;
                    case "7":
                        deleteAllData();
                        break;
                    case "8":
                        io.printMessage("Logged out.");
                        loggedIn = false;
                        break;
                    default:
                        io.printErrorMessage("Admin menu", "Please enter a number from 1 to 8.");
                }
            } catch (IOInterface.InputClosedException e) {
                throw e;
            } catch (Exception e) {
                io.printErrorMessage("Admin menu", "Something went wrong: " + e.getMessage());
            }
        }
    }

    /** Customer menu loop. */
    private static void runCustomerMenu(Customer customer) {
        boolean loggedIn = true;
        while (loggedIn) {
            io.customerMenu();
            try {
                String[] input = io.getUserInput("Enter your choice: ", 2);
                switch (input[0]) {
                    case "1":
                        io.printObject(customer);
                        break;
                    case "2":
                        updateProfile(customer);
                        break;
                    case "3":
                        if (input[1].isEmpty()) {
                            browseProducts("customer", customer);
                        } else {
                            showSearchResults(customer, input[1]);
                        }
                        break;
                    case "4":
                        browseOrders("customer", customer.getUserId());
                        break;
                    case "5":
                        orderOp.generateSingleCustomerConsumptionFigure(customer.getUserId());
                        io.printMessage("Consumption figure saved in data/figure.");
                        break;
                    case "6":
                        io.printMessage("Logged out.");
                        loggedIn = false;
                        break;
                    default:
                        io.printErrorMessage("Customer menu", "Please enter a number from 1 to 6.");
                }
            } catch (IOInterface.InputClosedException e) {
                throw e;
            } catch (Exception e) {
                io.printErrorMessage("Customer menu", "Something went wrong: " + e.getMessage());
            }
        }
    }

    /** Lets the customer change one attribute of their profile. */
    private static void updateProfile(Customer customer) {
        String[] in = io.getUserInput(
                "Enter attribute (user_name, user_password, user_email, user_mobile) and new value: ", 2);
        if (in[1].isEmpty()) {
            io.printErrorMessage("Update profile", "Please type the attribute and a new value.");
        } else if (customerOp.updateProfile(in[0], in[1], customer)) {
            io.printMessage("Profile updated.");
        } else {
            io.printErrorMessage("Update profile",
                    "Update failed. Check the attribute name and the format of the new value.");
        }
    }

    /**
     * Shows products page by page. Admin can delete, customer can buy.
     * @param role "admin" or "customer"
     * @param customer the logged in customer (null for admin)
     */
    private static void browseProducts(String role, Customer customer) {
        int page = 1;
        boolean browsing = true;
        while (browsing) {
            ProductListResult result = productOp.getProductList(page);
            page = result.getPageNumber();
            io.showList(role, "Product", result.getProducts(), page, result.getTotalPages());
            String[] in = io.getUserInput("Enter your choice: ", 2);
            String command = in[0].toLowerCase();
            if (command.equals("n")) {
                if (page < result.getTotalPages()) {
                    page++;
                } else {
                    io.printMessage("This is already the last page.");
                }
            } else if (command.equals("p")) {
                if (page > 1) {
                    page--;
                } else {
                    io.printMessage("This is already the first page.");
                }
            } else if (command.equals("b")) {
                browsing = false;
            } else if (command.equals("d") && role.equals("admin")) {
                if (productOp.deleteProduct(in[1])) {
                    io.printMessage("Product deleted.");
                } else {
                    io.printErrorMessage("Delete product", "No product with id '" + in[1] + "'.");
                }
            } else if (command.equals("buy") && customer != null) {
                buyProduct(customer, in[1]);
            } else {
                io.printErrorMessage("Product list", "Unknown command. Use n, p, b, d <id> or buy <id>.");
            }
        }
    }

    /** Shows products matching a keyword; the customer can buy from the results. */
    private static void showSearchResults(Customer customer, String keyword) {
        List<Product> found = productOp.getProductListByKeyword(keyword);
        int totalPages = DataHelper.totalPages(found.size());
        int page = 1;
        boolean browsing = true;
        while (browsing) {
            page = DataHelper.fixPage(page, totalPages);
            int start = (page - 1) * DataHelper.PAGE_SIZE;
            int end = Math.min(start + DataHelper.PAGE_SIZE, found.size());
            List<Product> pageList = found.subList(start, end);
            io.showList("customer", "Product", pageList, page, totalPages);
            String[] in = io.getUserInput("Enter your choice: ", 2);
            String command = in[0].toLowerCase();
            if (command.equals("n")) {
                if (page < totalPages) {
                    page++;
                } else {
                    io.printMessage("This is already the last page.");
                }
            } else if (command.equals("p")) {
                if (page > 1) {
                    page--;
                } else {
                    io.printMessage("This is already the first page.");
                }
            } else if (command.equals("b")) {
                browsing = false;
            } else if (command.equals("buy")) {
                buyProduct(customer, in[1]);
            } else {
                io.printErrorMessage("Search", "Unknown command. Use n, p, b or buy <id>.");
            }
        }
    }

    /** Creates an order for the customer. */
    private static void buyProduct(Customer customer, String productId) {
        if (orderOp.createAnOrder(customer.getUserId(), productId, null)) {
            io.printMessage("Order placed for product " + productId + ".");
        } else {
            io.printErrorMessage("Buy", "No product with id '" + productId + "'.");
        }
    }

    /** Admin: shows customers page by page and can delete one. */
    private static void browseCustomers() {
        int page = 1;
        boolean browsing = true;
        while (browsing) {
            CustomerListResult result = customerOp.getCustomerList(page);
            page = result.getPageNumber();
            io.showList("admin", "Customer", result.getCustomers(), page, result.getTotalPages());
            String[] in = io.getUserInput("Enter your choice: ", 2);
            String command = in[0].toLowerCase();
            if (command.equals("n")) {
                if (page < result.getTotalPages()) {
                    page++;
                } else {
                    io.printMessage("This is already the last page.");
                }
            } else if (command.equals("p")) {
                if (page > 1) {
                    page--;
                } else {
                    io.printMessage("This is already the first page.");
                }
            } else if (command.equals("b")) {
                browsing = false;
            } else if (command.equals("d")) {
                if (customerOp.deleteCustomer(in[1])) {
                    io.printMessage("Customer deleted.");
                } else {
                    io.printErrorMessage("Delete customer", "No customer with id '" + in[1] + "'.");
                }
            } else {
                io.printErrorMessage("Customer list", "Unknown command. Use n, p, b or d <id>.");
            }
        }
    }

    /**
     * Shows orders page by page.
     * @param role "admin" or "customer"
     * @param customerId the customer's id, or "" to show everyone's orders
     */
    private static void browseOrders(String role, String customerId) {
        int page = 1;
        boolean browsing = true;
        while (browsing) {
            OrderListResult result = orderOp.getOrderList(customerId, page);
            page = result.getPageNumber();
            io.showList(role, "Order", result.getOrders(), page, result.getTotalPages());
            String[] in = io.getUserInput("Enter your choice: ", 2);
            String command = in[0].toLowerCase();
            if (command.equals("n")) {
                if (page < result.getTotalPages()) {
                    page++;
                } else {
                    io.printMessage("This is already the last page.");
                }
            } else if (command.equals("p")) {
                if (page > 1) {
                    page--;
                } else {
                    io.printMessage("This is already the first page.");
                }
            } else if (command.equals("b")) {
                browsing = false;
            } else if (command.equals("d") && role.equals("admin")) {
                if (orderOp.deleteOrder(in[1])) {
                    io.printMessage("Order deleted.");
                } else {
                    io.printErrorMessage("Delete order", "No order with id '" + in[1] + "'.");
                }
            } else {
                io.printErrorMessage("Order list", "Unknown command.");
            }
        }
    }

    /** Admin: makes all statistical figures. */
    private static void generateAllFigures() {
        boolean hasProducts = !productOp.getAllProducts().isEmpty();
        boolean hasOrders = !orderOp.getOrderList("", 1).getOrders().isEmpty();
        if (!hasProducts && !hasOrders) {
            io.printErrorMessage("Figures", "No products or orders found. Nothing to generate.");
            return;
        }
        io.printMessage("Generating figures, please wait...");
        if (hasProducts) {
            productOp.generateCategoryFigure();
            productOp.generateDiscountFigure();
            productOp.generateLikesCountFigure();
            productOp.generateDiscountLikesCountFigure();
        } else {
            io.printMessage("Skipped product figures because there are no products.");
        }
        if (hasOrders) {
            orderOp.generateAllCustomersConsumptionFigure();
            orderOp.generateAllTop10BestSellersFigure();
        } else {
            io.printMessage("Skipped order figures because there are no orders.");
        }
        io.printMessage("Done. Pictures are in the data/figure folder.");
    }

    /** Admin: deletes all customers, products and orders after confirmation. */
    private static void deleteAllData() {
        String answer = io.getUserInput("This deletes ALL customers, products and orders. Type 'yes' to confirm: ", 1)[0];
        if (answer.equalsIgnoreCase("yes")) {
            customerOp.deleteAllCustomers();
            productOp.deleteAllProducts();
            orderOp.deleteAllOrders();
            io.printMessage("All data deleted.");
        } else {
            io.printMessage("Cancelled. Nothing was deleted.");
        }
    }
}
