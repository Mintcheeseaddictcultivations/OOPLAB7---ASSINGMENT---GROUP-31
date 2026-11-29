/**
 * Model class for an order. Each order contains exactly one product.
 */
public class Order {
    private String orderId;
    private String userId;
    private String proId;
    private String orderTime;

    /**
     * Constructs an order object.
     * @param orderId Unique id, format o_ followed by 5 digits, e.g. o_12345
     * @param userId ID of the user who placed the order
     * @param proId ID of the product ordered
     * @param orderTime Format: DD-MM-YYYY_HH:MM:SS
     */
    public Order(String orderId, String userId, String proId, String orderTime) {
        this.orderId = orderId;
        this.userId = userId;
        this.proId = proId;
        this.orderTime = orderTime;
    }

    /** Default constructor with default values. */
    public Order() {
        this("o_00000", "", "", "00-00-0000_00:00:00");
    }

    /** @return the order id */
    public String getOrderId() {
        return orderId;
    }

    /** @return the id of the user who placed the order */
    public String getUserId() {
        return userId;
    }

    /** @return the id of the ordered product */
    public String getProId() {
        return proId;
    }

    /** @return the time the order was placed */
    public String getOrderTime() {
        return orderTime;
    }

    /**
     * Returns the order information as a JSON-like string.
     * @return formatted string
     */
    @Override
    public String toString() {
        return "{\"order_id\":\"" + orderId + "\", "
                + "\"user_id\":\"" + userId + "\", "
                + "\"pro_id\":\"" + proId + "\", "
                + "\"order_time\":\"" + orderTime + "\"}";
    }
}
