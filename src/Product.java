/**
 * Model class for a product.
 */
public class Product {
    private String proId;
    private String proModel;
    private String proCategory;
    private String proName;
    private double proCurrentPrice;
    private double proRawPrice;
    private double proDiscount;
    private int proLikesCount;

    /**
     * Constructs a product object.
     * @param proId Product ID (must be unique)
     * @param proModel Product model
     * @param proCategory Product category
     * @param proName Product name
     * @param proCurrentPrice Current price of the product
     * @param proRawPrice Original price of the product
     * @param proDiscount Discount percentage
     * @param proLikesCount Number of likes
     */
    public Product(String proId, String proModel, String proCategory,
                   String proName, double proCurrentPrice, double proRawPrice,
                   double proDiscount, int proLikesCount) {
        this.proId = proId;
        this.proModel = proModel;
        this.proCategory = proCategory;
        this.proName = proName;
        this.proCurrentPrice = proCurrentPrice;
        this.proRawPrice = proRawPrice;
        this.proDiscount = proDiscount;
        this.proLikesCount = proLikesCount;
    }

    /** Default constructor with default values. */
    public Product() {
        this("", "", "", "", 0, 0, 0, 0);
    }

    /** @return the product id */
    public String getProId() {
        return proId;
    }

    /** @return the product model */
    public String getProModel() {
        return proModel;
    }

    /** @return the product category */
    public String getProCategory() {
        return proCategory;
    }

    /** @return the product name */
    public String getProName() {
        return proName;
    }

    /** @return the current price */
    public double getProCurrentPrice() {
        return proCurrentPrice;
    }

    /** @return the original price */
    public double getProRawPrice() {
        return proRawPrice;
    }

    /** @return the discount percentage */
    public double getProDiscount() {
        return proDiscount;
    }

    /** @return the number of likes */
    public int getProLikesCount() {
        return proLikesCount;
    }

    /**
     * Returns the product information as a JSON-like string.
     * @return formatted string
     */
    @Override
    public String toString() {
        return "{\"pro_id\":\"" + proId + "\", "
                + "\"pro_model\":\"" + proModel + "\", "
                + "\"pro_category\":\"" + proCategory + "\", "
                + "\"pro_name\":\"" + proName + "\", "
                + "\"pro_current_price\":" + proCurrentPrice + ", "
                + "\"pro_raw_price\":" + proRawPrice + ", "
                + "\"pro_discount\":" + proDiscount + ", "
                + "\"pro_likes_count\":" + proLikesCount + "}";
    }
}
