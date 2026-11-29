import java.util.List;

/**
 * Holds one page of customers: the list, the current page number and the total pages.
 */
public class CustomerListResult {
    private List<Customer> customers;
    private int pageNumber;
    private int totalPages;

    /**
     * Creates a result.
     * @param customers the customers on this page
     * @param pageNumber the current page number
     * @param totalPages the total number of pages
     */
    public CustomerListResult(List<Customer> customers, int pageNumber, int totalPages) {
        this.customers = customers;
        this.pageNumber = pageNumber;
        this.totalPages = totalPages;
    }

    /** @return the customers on this page */
    public List<Customer> getCustomers() {
        return customers;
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
