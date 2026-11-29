import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

/**
 * All operations related to orders. This class is a Singleton.
 */
public class OrderOperation {
    private static OrderOperation instance;
    private Random random = new Random();
    private static final String[] MONTHS =
            {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    private OrderOperation() {
    }

    /**
     * Returns the single instance of OrderOperation.
     * @return OrderOperation instance
     */
    public static OrderOperation getInstance() {
        if (instance == null) {
            instance = new OrderOperation();
        }
        return instance;
    }

    /**
     * Generates a 5-digit unique order id starting with "o_".
     * @return A string such as o_12345
     */
    public String generateUniqueOrderId() {
        List<String> usedIds = new ArrayList<>();
        for (Order order : getAllOrders()) {
            usedIds.add(order.getOrderId());
        }
        return makeOrderId(usedIds);
    }

    /**
     * Creates a new order and saves it to data/orders.txt.
     * @param customerId The ID of the customer making the order
     * @param productId The ID of the product being ordered
     * @param createTime The time of order creation (null for current time)
     * @return true if successful, false otherwise
     */
    public boolean createAnOrder(String customerId, String productId, String createTime) {
        if (customerId == null || productId == null) {
            return false;
        }
        if (!UserOperation.getInstance().getUserIdExists(customerId)) {
            return false;
        }
        if (ProductOperation.getInstance().getProductById(productId) == null) {
            return false;
        }
        String time = createTime;
        if (time == null || time.isEmpty()) {
            time = DataHelper.currentTime();
        }
        Order order = new Order(generateUniqueOrderId(), customerId, productId, time);
        List<String> newLine = new ArrayList<>();
        newLine.add(order.toString());
        return DataHelper.appendLines(DataHelper.ORDERS_FILE, newLine);
    }

    /**
     * Deletes an order from data/orders.txt.
     * @param orderId The ID of the order to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteOrder(String orderId) {
        List<String> kept = new ArrayList<>();
        boolean found = false;
        for (String line : DataHelper.readLines(DataHelper.ORDERS_FILE)) {
            if (DataHelper.getValue(line, "order_id").equals(orderId)) {
                found = true;
            } else {
                kept.add(line);
            }
        }
        if (!found) {
            return false;
        }
        return DataHelper.writeLines(DataHelper.ORDERS_FILE, kept);
    }

    /**
     * Gets one page (max 10) of orders. If customerId is null or empty, the
     * orders of all customers are used (this is what the admin sees).
     * @param customerId The ID of the customer (null or "" for everyone)
     * @param pageNumber The page number to retrieve
     * @return The orders on that page, the page number and total pages
     */
    public OrderListResult getOrderList(String customerId, int pageNumber) {
        List<Order> matching = new ArrayList<>();
        for (Order order : getAllOrders()) {
            if (customerId == null || customerId.isEmpty()
                    || order.getUserId().equals(customerId)) {
                matching.add(order);
            }
        }
        int totalPages = DataHelper.totalPages(matching.size());
        int page = DataHelper.fixPage(pageNumber, totalPages);
        int start = (page - 1) * DataHelper.PAGE_SIZE;
        int end = Math.min(start + DataHelper.PAGE_SIZE, matching.size());
        List<Order> pageList = new ArrayList<>();
        for (int i = start; i < end; i++) {
            pageList.add(matching.get(i));
        }
        return new OrderListResult(pageList, page, totalPages);
    }

    /**
     * Creates 10 test customers and 50 to 200 random orders for each one.
     * Order times are spread over the 12 months of this year.
     * Test customers have password test12345.
     */
    public void generateTestOrderData() {
        List<Product> products = ProductOperation.getInstance().getAllProducts();
        if (products.isEmpty()) {
            return;
        }
        CustomerOperation customerOp = CustomerOperation.getInstance();
        UserOperation userOp = UserOperation.getInstance();
        List<String> usedIds = new ArrayList<>();
        for (Order order : getAllOrders()) {
            usedIds.add(order.getOrderId());
        }
        List<String> newLines = new ArrayList<>();
        int year = LocalDate.now().getYear();
        for (int c = 0; c < 10; c++) {
            String name;
            do {
                name = "test_" + randomLetters(5);
            } while (userOp.checkUsernameExist(name));
            String mobile = "04" + String.format("%08d", random.nextInt(100000000));
            if (!customerOp.registerCustomer(name, "test12345", name + "@gmail.com", mobile)) {
                continue;
            }
            String customerId = userOp.getUserIdByName(name);
            int orderCount = 50 + random.nextInt(151);
            for (int i = 0; i < orderCount && usedIds.size() < 90000; i++) {
                Product product = products.get(random.nextInt(products.size()));
                String time = String.format("%02d-%02d-%d_%02d:%02d:%02d",
                        1 + random.nextInt(28), 1 + random.nextInt(12), year,
                        random.nextInt(24), random.nextInt(60), random.nextInt(60));
                String orderId = makeOrderId(usedIds);
                usedIds.add(orderId);
                newLines.add(new Order(orderId, customerId, product.getProId(), time).toString());
            }
        }
        DataHelper.appendLines(DataHelper.ORDERS_FILE, newLines);
    }

    /**
     * Bar chart of how much one customer spent in each of the 12 months.
     * @param customerId The ID of the customer
     */
    public void generateSingleCustomerConsumptionFigure(String customerId) {
        double[] totals = monthlyTotals(customerId);
        makeMonthlyChart("Monthly consumption of customer " + customerId, totals,
                "consumption_" + customerId + ".png");
    }

    /** Bar chart of how much all customers spent in each of the 12 months. */
    public void generateAllCustomersConsumptionFigure() {
        double[] totals = monthlyTotals(null);
        makeMonthlyChart("Monthly consumption of all customers", totals,
                "consumption_all_customers.png");
    }

    /** Bar chart of the 10 best selling products, biggest first. */
    public void generateAllTop10BestSellersFigure() {
        List<Order> orders = getAllOrders();
        if (orders.isEmpty()) {
            return;
        }
        ChartHelper.start();
        List<String> ids = new ArrayList<>();
        List<Double> counts = new ArrayList<>();
        for (Order order : orders) {
            ChartHelper.addToTotal(ids, counts, order.getProId(), 1);
        }
        ChartHelper.sortByValue(ids, counts, true);
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setAnimated(false);
        xAxis.setLabel("Product");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setAnimated(false);
        yAxis.setLabel("Number of orders");
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setAnimated(false);
        chart.setTitle("Top 10 best selling products");
        chart.setLegendVisible(false);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (int i = 0; i < ids.size() && i < 10; i++) {
            Product product = ProductOperation.getInstance().getProductById(ids.get(i));
            String label = ids.get(i);
            if (product != null) {
                label = ids.get(i) + ": " + product.getProModel();
            }
            series.getData().add(new XYChart.Data<>(label, counts.get(i)));
        }
        chart.getData().add(series);
        ChartHelper.saveChart(chart, "top10_best_sellers.png");
    }

    /** Removes all orders from data/orders.txt. */
    public void deleteAllOrders() {
        DataHelper.writeLines(DataHelper.ORDERS_FILE, new ArrayList<String>());
    }

    // ---------- private helpers ----------

    /** Reads all orders from data/orders.txt. */
    private List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        for (String line : DataHelper.readLines(DataHelper.ORDERS_FILE)) {
            orders.add(new Order(
                    DataHelper.getValue(line, "order_id"),
                    DataHelper.getValue(line, "user_id"),
                    DataHelper.getValue(line, "pro_id"),
                    DataHelper.getValue(line, "order_time")));
        }
        return orders;
    }

    /** Makes a random order id that is not in the given list. */
    private String makeOrderId(List<String> usedIds) {
        String newId;
        do {
            newId = "o_" + String.format("%05d", random.nextInt(100000));
        } while (usedIds.contains(newId));
        return newId;
    }

    /** Makes a string of random lowercase letters. */
    private String randomLetters(int length) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append((char) ('a' + random.nextInt(26)));
        }
        return text.toString();
    }

    /**
     * Adds up the money spent in each month (index 0 = January).
     * @param customerId the customer, or null for all customers
     */
    private double[] monthlyTotals(String customerId) {
        Map<String, Double> priceById = new HashMap<>();
        for (Product product : ProductOperation.getInstance().getAllProducts()) {
            priceById.put(product.getProId(), product.getProCurrentPrice());
        }
        double[] totals = new double[12];
        for (Order order : getAllOrders()) {
            if (customerId != null && !order.getUserId().equals(customerId)) {
                continue;
            }
            if (order.getOrderTime().length() < 5) {
                continue;
            }
            int month = DataHelper.toInt(order.getOrderTime().substring(3, 5));
            Double price = priceById.get(order.getProId());
            if (month >= 1 && month <= 12 && price != null) {
                totals[month - 1] += price;
            }
        }
        return totals;
    }

    /** Draws the 12 month bar chart and saves it. */
    private void makeMonthlyChart(String title, double[] totals, String fileName) {
        ChartHelper.start();
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setAnimated(false);
        xAxis.setLabel("Month");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setAnimated(false);
        yAxis.setLabel("Total spent");
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setAnimated(false);
        chart.setTitle(title);
        chart.setLegendVisible(false);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (int i = 0; i < 12; i++) {
            series.getData().add(new XYChart.Data<>(MONTHS[i], totals[i]));
        }
        chart.getData().add(series);
        ChartHelper.saveChart(chart, fileName);
    }
}
