import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Small helper used by the operation classes to read and write the text
 * files (our "database") and to read values out of the JSON-like lines.
 * All paths are relative, and all files use UTF-8.
 */
public class DataHelper {
    public static final String USERS_FILE = "data/users.txt";
    public static final String PRODUCTS_FILE = "data/products.txt";
    public static final String ORDERS_FILE = "data/orders.txt";
    public static final String FIGURE_FOLDER = "data/figure";
    public static final String PRODUCT_FOLDER = "data/product";
    public static final int PAGE_SIZE = 10;

    private DataHelper() {
    }

    /** Creates the data folders if they do not exist yet. */
    public static void createFolders() {
        new File("data").mkdirs();
        new File(FIGURE_FOLDER).mkdirs();
        new File(PRODUCT_FOLDER).mkdirs();
    }

    /**
     * Reads every non-empty line of a file.
     * @param path relative path of the file
     * @return the lines (empty list if the file is missing or unreadable)
     */
    public static List<String> readLines(String path) {
        List<String> lines = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) {
            return lines;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            return new ArrayList<>();
        }
        return lines;
    }

    /**
     * Replaces the whole content of a file with the given lines.
     * @param path relative path of the file
     * @param lines the new content
     * @return true if written successfully
     */
    public static boolean writeLines(String path, List<String> lines) {
        return writeToFile(path, lines, false);
    }

    /**
     * Adds lines to the end of a file.
     * @param path relative path of the file
     * @param lines the lines to add
     * @return true if written successfully
     */
    public static boolean appendLines(String path, List<String> lines) {
        return writeToFile(path, lines, true);
    }

    private static boolean writeToFile(String path, List<String> lines, boolean append) {
        createFolders();
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(path, append), "UTF-8"))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Reads one value from a JSON-like line such as {"a":"x", "b":5}.
     * Works for both quoted values and plain numbers.
     * @param line the line to search
     * @param key the key, e.g. "user_name"
     * @return the value, or "" if the key is missing
     */
    public static String getValue(String line, String key) {
        if (line == null || key == null) {
            return "";
        }
        String marker = "\"" + key + "\":";
        int start = line.indexOf(marker);
        if (start < 0) {
            return "";
        }
        start = start + marker.length();
        while (start < line.length() && line.charAt(start) == ' ') {
            start++;
        }
        if (start < line.length() && line.charAt(start) == '"') {
            int end = line.indexOf('"', start + 1);
            if (end < 0) {
                return "";
            }
            return line.substring(start + 1, end);
        }
        int end = start;
        while (end < line.length() && line.charAt(end) != ',' && line.charAt(end) != '}') {
            end++;
        }
        return line.substring(start, end).trim();
    }

    /**
     * Converts text to a double.
     * @param text the text
     * @return the number, or 0 if the text is not a number
     */
    public static double toDouble(String text) {
        if (text == null) {
            return 0;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Converts text to an int.
     * @param text the text
     * @return the number, or 0 if the text is not a whole number
     */
    public static int toInt(String text) {
        if (text == null) {
            return 0;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Gets the current system time as DD-MM-YYYY_HH:MM:SS.
     * @return the formatted time
     */
    public static String currentTime() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy_HH:mm:ss"));
    }

    /**
     * Works out how many pages are needed.
     * @param itemCount number of items
     * @return total pages (at least 1)
     */
    public static int totalPages(int itemCount) {
        int pages = (int) Math.ceil(itemCount / (double) PAGE_SIZE);
        if (pages < 1) {
            pages = 1;
        }
        return pages;
    }

    /**
     * Keeps a page number inside the valid range.
     * @param pageNumber requested page
     * @param totalPages total number of pages
     * @return a page between 1 and totalPages
     */
    public static int fixPage(int pageNumber, int totalPages) {
        if (pageNumber < 1) {
            return 1;
        }
        if (pageNumber > totalPages) {
            return totalPages;
        }
        return pageNumber;
    }
}
