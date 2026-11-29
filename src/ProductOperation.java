import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.XYChart;

/**
 * All operations related to products. This class is a Singleton.
 */
public class ProductOperation {
    private static ProductOperation instance;

    private ProductOperation() {
    }

    /**
     * Returns the single instance of ProductOperation.
     * @return ProductOperation instance
     */
    public static ProductOperation getInstance() {
        if (instance == null) {
            instance = new ProductOperation();
        }
        return instance;
    }

    /**
     * Reads every .csv file in data/product and saves the products into
     * data/products.txt. The first row of each csv is the header. Columns are
     * found by name (for example pro_id, pro_model, pro_category, pro_name,
     * pro_current_price, pro_raw_price, pro_discount, pro_likes_count).
     */
    public void extractProductsFromFiles() {
        List<String> outLines = new ArrayList<>();
        List<String> usedIds = new ArrayList<>();
        File[] files = new File(DataHelper.PRODUCT_FOLDER).listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                continue;
            }
            List<String> rows = DataHelper.readLines(DataHelper.PRODUCT_FOLDER + "/" + file.getName());
            if (rows.size() < 2) {
                continue;
            }
            List<String> header = splitCsvLine(rows.get(0));
            int idCol = findColumn(header, "pro_id", "id", "product_id");
            int modelCol = findColumn(header, "pro_model", "model");
            int categoryCol = findColumn(header, "pro_category", "category");
            int nameCol = findColumn(header, "pro_name", "name", "item_name", "product_name");
            int currentCol = findColumn(header, "pro_current_price", "current_price");
            int rawCol = findColumn(header, "pro_raw_price", "raw_price", "original_price");
            int discountCol = findColumn(header, "pro_discount", "discount");
            int likesCol = findColumn(header, "pro_likes_count", "likes_count", "likes");
            for (int i = 1; i < rows.size(); i++) {
                List<String> cols = splitCsvLine(rows.get(i));
                String id = getColumn(cols, idCol);
                if (id.isEmpty()) {
                    id = "p" + (usedIds.size() + 1);
                }
                if (usedIds.contains(id)) {
                    continue;
                }
                usedIds.add(id);
                Product product = new Product(id, getColumn(cols, modelCol),
                        getColumn(cols, categoryCol), getColumn(cols, nameCol),
                        DataHelper.toDouble(getColumn(cols, currentCol)),
                        DataHelper.toDouble(getColumn(cols, rawCol)),
                        DataHelper.toDouble(getColumn(cols, discountCol)),
                        DataHelper.toInt(getColumn(cols, likesCol)));
                outLines.add(product.toString());
            }
        }
        if (!outLines.isEmpty()) {
            DataHelper.writeLines(DataHelper.PRODUCTS_FILE, outLines);
        }
    }

    /**
     * Gets one page (max 10) of products.
     * @param pageNumber The page number to retrieve
     * @return The products on that page, the page number and total pages
     */
    public ProductListResult getProductList(int pageNumber) {
        List<Product> all = getAllProducts();
        int totalPages = DataHelper.totalPages(all.size());
        int page = DataHelper.fixPage(pageNumber, totalPages);
        int start = (page - 1) * DataHelper.PAGE_SIZE;
        int end = Math.min(start + DataHelper.PAGE_SIZE, all.size());
        List<Product> pageList = new ArrayList<>();
        for (int i = start; i < end; i++) {
            pageList.add(all.get(i));
        }
        return new ProductListResult(pageList, page, totalPages);
    }

    /**
     * Deletes a product from the system.
     * @param productId The ID of the product to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteProduct(String productId) {
        List<String> kept = new ArrayList<>();
        boolean found = false;
        for (String line : DataHelper.readLines(DataHelper.PRODUCTS_FILE)) {
            if (DataHelper.getValue(line, "pro_id").equals(productId)) {
                found = true;
            } else {
                kept.add(line);
            }
        }
        if (!found) {
            return false;
        }
        return DataHelper.writeLines(DataHelper.PRODUCTS_FILE, kept);
    }

    /**
     * Finds all products whose name contains the keyword (ignoring case).
     * @param keyword The search keyword
     * @return A list of matching products
     */
    public List<Product> getProductListByKeyword(String keyword) {
        List<Product> result = new ArrayList<>();
        if (keyword == null) {
            return result;
        }
        for (Product product : getAllProducts()) {
            if (product.getProName().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(product);
            }
        }
        return result;
    }

    /**
     * Finds one product by its id.
     * @param productId The ID of the product to retrieve
     * @return A Product object or null if not found
     */
    public Product getProductById(String productId) {
        for (Product product : getAllProducts()) {
            if (product.getProId().equals(productId)) {
                return product;
            }
        }
        return null;
    }

    /**
     * Reads all products from data/products.txt.
     * @return list of all products
     */
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        for (String line : DataHelper.readLines(DataHelper.PRODUCTS_FILE)) {
            products.add(new Product(
                    DataHelper.getValue(line, "pro_id"),
                    DataHelper.getValue(line, "pro_model"),
                    DataHelper.getValue(line, "pro_category"),
                    DataHelper.getValue(line, "pro_name"),
                    DataHelper.toDouble(DataHelper.getValue(line, "pro_current_price")),
                    DataHelper.toDouble(DataHelper.getValue(line, "pro_raw_price")),
                    DataHelper.toDouble(DataHelper.getValue(line, "pro_discount")),
                    DataHelper.toInt(DataHelper.getValue(line, "pro_likes_count"))));
        }
        return products;
    }

    /** Bar chart: number of products in each category, biggest first. */
    public void generateCategoryFigure() {
        List<Product> products = getAllProducts();
        if (products.isEmpty()) {
            return;
        }
        ChartHelper.start();
        List<String> names = new ArrayList<>();
        List<Double> counts = new ArrayList<>();
        for (Product product : products) {
            ChartHelper.addToTotal(names, counts, product.getProCategory(), 1);
        }
        ChartHelper.sortByValue(names, counts, true);
        BarChart<String, Number> chart = makeBarChart("Products per category",
                "Category", "Number of products", names, counts);
        ChartHelper.saveChart(chart, "category_figure.png");
    }

    /** Pie chart: share of products with discount below 30, 30 to 60, above 60. */
    public void generateDiscountFigure() {
        List<Product> products = getAllProducts();
        if (products.isEmpty()) {
            return;
        }
        ChartHelper.start();
        int low = 0;
        int middle = 0;
        int high = 0;
        for (Product product : products) {
            double discount = product.getProDiscount();
            if (discount < 30) {
                low++;
            } else if (discount <= 60) {
                middle++;
            } else {
                high++;
            }
        }
        PieChart chart = new PieChart();
        chart.setAnimated(false);
        chart.setTitle("Products by discount");
        chart.getData().add(new PieChart.Data("Below 30", low));
        chart.getData().add(new PieChart.Data("30 to 60", middle));
        chart.getData().add(new PieChart.Data("Above 60", high));
        ChartHelper.saveChart(chart, "discount_figure.png");
    }

    /** Bar chart: total likes in each category, smallest first. */
    public void generateLikesCountFigure() {
        List<Product> products = getAllProducts();
        if (products.isEmpty()) {
            return;
        }
        ChartHelper.start();
        List<String> names = new ArrayList<>();
        List<Double> likes = new ArrayList<>();
        for (Product product : products) {
            ChartHelper.addToTotal(names, likes, product.getProCategory(), product.getProLikesCount());
        }
        ChartHelper.sortByValue(names, likes, false);
        BarChart<String, Number> chart = makeBarChart("Total likes per category",
                "Category", "Total likes", names, likes);
        ChartHelper.saveChart(chart, "likes_count_figure.png");
    }

    /** Scatter chart: likes count against discount for every product. */
    public void generateDiscountLikesCountFigure() {
        List<Product> products = getAllProducts();
        if (products.isEmpty()) {
            return;
        }
        ChartHelper.start();
        NumberAxis xAxis = new NumberAxis();
        xAxis.setAnimated(false);
        xAxis.setLabel("Likes count");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setAnimated(false);
        yAxis.setLabel("Discount");
        ScatterChart<Number, Number> chart = new ScatterChart<>(xAxis, yAxis);
        chart.setAnimated(false);
        chart.setTitle("Likes count and discount");
        chart.setLegendVisible(false);
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        for (Product product : products) {
            series.getData().add(new XYChart.Data<>(product.getProLikesCount(), product.getProDiscount()));
        }
        chart.getData().add(series);
        ChartHelper.saveChart(chart, "discount_likes_count_figure.png");
    }

    /** Removes all products from data/products.txt. */
    public void deleteAllProducts() {
        DataHelper.writeLines(DataHelper.PRODUCTS_FILE, new ArrayList<String>());
    }

    // ---------- private helpers ----------

    private BarChart<String, Number> makeBarChart(String title, String xLabel, String yLabel,
                                                  List<String> names, List<Double> values) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setAnimated(false);
        xAxis.setLabel(xLabel);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setAnimated(false);
        yAxis.setLabel(yLabel);
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setAnimated(false);
        chart.setTitle(title);
        chart.setLegendVisible(false);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (int i = 0; i < names.size(); i++) {
            series.getData().add(new XYChart.Data<>(names.get(i), values.get(i)));
        }
        chart.getData().add(series);
        return chart;
    }

    /** Splits one csv line on commas, keeping commas that are inside "quotes". */
    private List<String> splitCsvLine(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                parts.add(current.toString().trim());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        parts.add(current.toString().trim());
        return parts;
    }

    /** Finds the position of the first header that matches one of the names. */
    private int findColumn(List<String> header, String... names) {
        for (int i = 0; i < header.size(); i++) {
            String title = header.get(i).replace("\uFEFF", "").trim().toLowerCase();
            for (String name : names) {
                if (title.equals(name)) {
                    return i;
                }
            }
        }
        return -1;
    }

    /** Gets one column of a csv row, or "" if the column does not exist. */
    private String getColumn(List<String> cols, int index) {
        if (index < 0 || index >= cols.size()) {
            return "";
        }
        return cols.get(index);
    }
}
