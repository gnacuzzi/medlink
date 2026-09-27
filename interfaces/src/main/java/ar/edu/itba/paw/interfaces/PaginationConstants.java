package ar.edu.itba.paw.interfaces;

/**
 * Constants for pagination across the application.
 * These values define the contract for pagination behavior in service and DAO layers.
 */
public final class PaginationConstants {
    
    private PaginationConstants() {
        throw new AssertionError("Cannot instantiate constants class");
    }
    
    // Page number constants
    public static final int DEFAULT_PAGE = 1;
    public static final String DEFAULT_PAGE_PARAM = "1";
    public static final int MIN_PAGE = 1;
    
    // Page size constants
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final String DEFAULT_PAGE_SIZE_PARAM = "10";
    public static final int MIN_PAGE_SIZE = 1;
    public static final int MAX_PAGE_SIZE = 100;
    
    // Alternate page sizes for specific use cases
    public static final int SMALL_PAGE_SIZE = 5;
    public static final int MEDIUM_PAGE_SIZE = 25;
    public static final int LARGE_PAGE_SIZE = 50;
    
    /**
     * Sanitizes a page number to be within valid bounds.
     * 
     * @param page the page number to sanitize
     * @return a valid page number (>= MIN_PAGE)
     */
    public static int safePage(int page) {
        return Math.max(MIN_PAGE, page);
    }
    
    /**
     * Sanitizes a page size to be within valid bounds.
     * 
     * @param pageSize the page size to sanitize
     * @return a valid page size (between MIN_PAGE_SIZE and MAX_PAGE_SIZE)
     */
    public static int safePageSize(int pageSize) {
        if (pageSize < MIN_PAGE_SIZE) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }
    
    /**
     * Calculates the offset for database pagination.
     * 
     * @param page the current page (1-indexed)
     * @param pageSize the size of each page
     * @return the offset for the query
     */
    public static int calculateOffset(int page, int pageSize) {
        return (safePage(page) - 1) * safePageSize(pageSize);
    }
}
