package ar.edu.itba.paw.model.dto;

import java.util.List;

public class PaginatedResult<T> {
    private List<T> items;
    private int totalItems;
    private int pageSize;
    private int currentPage;
    private int totalPages;

    public PaginatedResult(List<T> items, int totalItems, int pageSize, int currentPage, int totalPages) {
        this.items = items;
        this.totalItems = totalItems;
        this.pageSize = pageSize;
        this.currentPage = currentPage;
        this.totalPages = totalPages;
    }

    public List<T> getItems() {
        return items;
    }

    public void setItems(List<T> items) {
        this.items = items;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    // Métodos de utilidad para la paginación
    public boolean hasNext() {
        return currentPage < totalPages;
    }

    public boolean hasPrevious() {
        return currentPage > 1;
    }

    public int getNextPage() {
        return hasNext() ? currentPage + 1 : currentPage;
    }

    public int getPreviousPage() {
        return hasPrevious() ? currentPage - 1 : currentPage;
    }

    public boolean isEmpty() {
        return items == null || items.isEmpty();
    }

    public int getStartItem() {
        return isEmpty() ? 0 : ((currentPage - 1) * pageSize) + 1;
    }

    public int getEndItem() {
        if (isEmpty()) return 0;
        int end = currentPage * pageSize;
        return Math.min(end, totalItems);
    }
}
