package ar.edu.itba.paw.webapp.api.provider;

import ar.edu.itba.paw.model.PaginatedResult;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;
import java.net.URI;

/**
 * Applies the common HTTP contract for collection responses.
 */
public final class ApiCollectionResponses {

    public static final String TOTAL_COUNT_HEADER = "X-Total-Count";

    private ApiCollectionResponses() {
    }

    public static Response paginated(final Object entity,
                                     final PaginatedResult<?> result,
                                     final UriInfo uriInfo) {
        return Response.ok(entity)
                .header(TOTAL_COUNT_HEADER, result.getTotalItems())
                .header("Link", paginationLinks(result, uriInfo))
                .build();
    }

    public static Response collection(final Object entity, final int totalItems) {
        return Response.ok(entity)
                .header(TOTAL_COUNT_HEADER, totalItems)
                .build();
    }

    static String paginationLinks(final PaginatedResult<?> result, final UriInfo uriInfo) {
        final int currentPage = result.getTotalPages() == 0 ? 1 : result.getCurrentPage();
        final StringBuilder links = new StringBuilder();
        append(links, pageUri(uriInfo, currentPage, result.getPageSize()), "self");

        if (result.getTotalPages() == 0) {
            return links.toString();
        }

        append(links, pageUri(uriInfo, 1, result.getPageSize()), "first");
        if (result.hasPrevious()) {
            append(links, pageUri(uriInfo, result.getPreviousPage(), result.getPageSize()), "prev");
        }
        if (result.hasNext()) {
            append(links, pageUri(uriInfo, result.getNextPage(), result.getPageSize()), "next");
        }
        append(links, pageUri(uriInfo, result.getTotalPages(), result.getPageSize()), "last");
        return links.toString();
    }

    private static URI pageUri(final UriInfo uriInfo, final int page, final int pageSize) {
        final UriBuilder builder = uriInfo.getRequestUriBuilder();
        return builder.replaceQueryParam("page", page)
                .replaceQueryParam("pageSize", pageSize)
                .build();
    }

    private static void append(final StringBuilder links, final URI uri, final String relation) {
        if (links.length() > 0) {
            links.append(", ");
        }
        links.append('<').append(uri).append(">; rel=\"").append(relation).append('"');
    }
}
