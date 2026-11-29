import java.util.List;

/**
 * Holds one page of products: the list, the current page number and the total pages.
 */
public class ProductListResult {
    private List<Product> products;
    private int pageNumber;
    private int totalPages;

    /**
     * Creates a result.
     * @param products the products on this page
     * @param pageNumber the current page number
     * @param totalPages the total number of pages
     */
    public ProductListResult(List<Product> products, int pageNumber, int totalPages) {
        this.products = products;
        this.pageNumber = pageNumber;
        this.totalPages = totalPages;
    }

    /** @return the products on this page */
    public List<Product> getProducts() {
        return products;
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
