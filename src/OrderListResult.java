import java.util.List;

/**
 * Holds one page of orders: the list, the current page number and the total pages.
 */
public class OrderListResult {
    private List<Order> orders;
    private int pageNumber;
    private int totalPages;

    /**
     * Creates a result.
     * @param orders the orders on this page
     * @param pageNumber the current page number
     * @param totalPages the total number of pages
     */
    public OrderListResult(List<Order> orders, int pageNumber, int totalPages) {
        this.orders = orders;
        this.pageNumber = pageNumber;
        this.totalPages = totalPages;
    }

    /** @return the orders on this page */
    public List<Order> getOrders() {
        return orders;
    }

    /** @return the current page number */
    public int getPageNumber() {
        return pageNumber;
    }

    /** @return the total number of pages */
    public int getTotalPages() {
        return totalPages;
    }
}
