import java.util.List;
import java.util.Scanner;

/**
 * Handles ALL user input and output. This is the only class that uses
 * System.out and Scanner. This class is a Singleton.
 */
public class IOInterface {
    private static IOInterface instance;
    private Scanner scanner = new Scanner(System.in);

    /** Thrown when there is no more input to read (for example Ctrl+D). */
    public static class InputClosedException extends RuntimeException {
        /** Creates the exception. */
        public InputClosedException() {
            super("No more input");
        }
    }

    private IOInterface() {
    }

    /**
     * Returns the single instance of IOInterface.
     * @return IOInterface instance
     */
    public static IOInterface getInstance() {
        if (instance == null) {
            instance = new IOInterface();
        }
        return instance;
    }

    /**
     * Asks the user to type something. Arguments are separated by spaces.
     * Extra arguments are ignored; missing ones are filled with "".
     * @param message The message to display for the input prompt
     * @param numOfArgs The number of arguments expected
     * @return An array of strings containing the arguments
     */
    public String[] getUserInput(String message, int numOfArgs) {
        if (numOfArgs < 0) {
            numOfArgs = 0;
        }
        System.out.print(message);
        if (!scanner.hasNextLine()) {
            throw new InputClosedException();
        }
        String line = scanner.nextLine().trim();
        String[] typed = line.split("\\s+");
        String[] result = new String[numOfArgs];
        for (int i = 0; i < numOfArgs; i++) {
            if (i < typed.length) {
                result[i] = typed[i];
            } else {
                result[i] = "";
            }
        }
        return result;
    }

    /** Displays the login menu: (1) Login, (2) Register, (3) Quit. */
    public void mainMenu() {
        System.out.println();
        System.out.println("====== E-Commerce System ======");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Quit");
        System.out.println("===============================");
    }

    /** Displays the admin menu. */
    public void adminMenu() {
        System.out.println();
        System.out.println("====== Admin Menu ======");
        System.out.println("1. Show products");
        System.out.println("2. Add customers");
        System.out.println("3. Show customers");
        System.out.println("4. Show orders");
        System.out.println("5. Generate test data");
        System.out.println("6. Generate all statistical figures");
        System.out.println("7. Delete all data");
        System.out.println("8. Logout");
        System.out.println("========================");
    }

    /** Displays the customer menu. */
    public void customerMenu() {
        System.out.println();
        System.out.println("====== Customer Menu ======");
        System.out.println("1. Show profile");
        System.out.println("2. Update profile");
        System.out.println("3. Show products (type \"3\" or \"3 keyword\")");
        System.out.println("4. Show history orders");
        System.out.println("5. Generate consumption figure");
        System.out.println("6. Logout");
        System.out.println("===========================");
    }

    /**
     * Prints a list (Customer, Product or Order) with row numbers, the page
     * number and the total number of pages.
     * @param userRole The role of the current user ("admin" or "customer")
     * @param listType The type of list: "Customer", "Product" or "Order"
     * @param objectList The list of objects to display
     * @param pageNumber The current page number
     * @param totalPages The total number of pages
     */
    public void showList(String userRole, String listType, List<?> objectList,
                         int pageNumber, int totalPages) {
        System.out.println();
        System.out.println("====== " + listType + " List (Page " + pageNumber + "/" + totalPages + ") ======");
        if (objectList == null || objectList.isEmpty()) {
            System.out.println("(nothing to show)");
        } else {
            for (int i = 0; i < objectList.size(); i++) {
                System.out.println((i + 1) + ". " + objectList.get(i));
            }
        }
        System.out.println();
        System.out.println("Page " + pageNumber + " of " + totalPages);
        System.out.println("Enter 'n' for next page, 'p' for previous page, 'b' to go back");
        if ("admin".equals(userRole)) {
            System.out.println("Admin: enter 'd <id>' to delete an item");
        } else if ("Product".equals(listType)) {
            System.out.println("Customer: enter 'buy <product id>' to order a product");
        }
    }

    /**
     * Prints an error message and where it happened.
     * @param errorSource The source of the error
     * @param errorMessage The error message
     */
    public void printErrorMessage(String errorSource, String errorMessage) {
        System.out.println("[Error in " + errorSource + "] " + errorMessage);
    }

    /**
     * Prints a message.
     * @param message The message to print
     */
    public void printMessage(String message) {
        System.out.println(message);
    }

    /**
     * Prints an object using its toString() method.
     * @param targetObject The object to print
     */
    public void printObject(Object targetObject) {
        if (targetObject == null) {
            System.out.println("null");
        } else {
            System.out.println(targetObject.toString());
        }
    }
}
