<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ attribute name="paginatedResult" required="true" type="ar.edu.itba.paw.model.dto.PaginatedResult" %>
<%@ attribute name="baseUrl" required="false" type="java.lang.String" %>
<%@ attribute name="searchQuery" required="false" type="java.lang.String" %>
<%@ attribute name="specialty" required="false" type="java.lang.String" %>
<%@ attribute name="licenseNumber" required="false" type="java.lang.String" %>

<c:if test="${paginatedResult.totalItems > 0}">
    <div class="text-center text-sm text-muted mt-4 mb-2">
        <spring:message code="pagination.showing"/> <span class="font-medium text-foreground">${paginatedResult.startItem} - ${paginatedResult.endItem}</span> 
        <spring:message code="pagination.of"/> <span class="font-medium text-foreground">${paginatedResult.totalItems}</span> <spring:message code="pagination.results"/>
    </div>
</c:if>

<c:if test="${paginatedResult.totalPages > 1}">
    <c:set var="basePageUrl" value="${empty baseUrl ? '' : baseUrl}"/>
    
    <div class="flex flex-col sm:flex-row justify-between items-center mt-6 gap-4">
        <div class="text-sm text-muted sm:hidden">
            <spring:message code="pagination.page"/> ${paginatedResult.currentPage} <spring:message code="pagination.of"/> ${paginatedResult.totalPages}
        </div>
        
        <div class="flex items-center space-x-1 sm:space-x-2">
            <c:choose>
                <c:when test="${paginatedResult.hasPrevious()}">
                    <c:url value="${basePageUrl}" var="firstPageUrl">
                        <c:param name="page" value="1"/>
                        <c:param name="size" value="${paginatedResult.pageSize}"/>
                        <c:if test="${not empty searchQuery}">
                            <c:param name="q" value="${searchQuery}"/>
                        </c:if>
                        <c:if test="${not empty specialty}">
                            <c:param name="specialty" value="${specialty}"/>
                        </c:if>
                        <c:if test="${not empty licenseNumber}">
                            <c:param name="licenseNumber" value="${licenseNumber}"/>
                        </c:if>
                    </c:url>
                    <a href="${firstPageUrl}" 
                       class="px-2 py-2 text-sm border border-border rounded-lg hover:bg-soft transition-colors"
                       title="<spring:message code='pagination.first'/>">
                        <svg class="w-4 h-4" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 19l-7-7 7-7m8 14l-7-7 7-7"/>
                        </svg>
                    </a>
                </c:when>
                <c:otherwise>
                    <span class="px-2 py-2 text-sm text-muted border border-border rounded-lg bg-soft cursor-not-allowed">
                        <svg class="w-4 h-4" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 19l-7-7 7-7m8 14l-7-7 7-7"/>
                        </svg>
                    </span>
                </c:otherwise>
            </c:choose>
            
            <c:choose>
                <c:when test="${paginatedResult.hasPrevious()}">
                    <c:url value="${basePageUrl}" var="prevPageUrl">
                        <c:param name="page" value="${paginatedResult.previousPage}"/>
                        <c:param name="size" value="${paginatedResult.pageSize}"/>
                        <c:if test="${not empty searchQuery}">
                            <c:param name="q" value="${searchQuery}"/>
                        </c:if>
                        <c:if test="${not empty specialty}">
                            <c:param name="specialty" value="${specialty}"/>
                        </c:if>
                        <c:if test="${not empty licenseNumber}">
                            <c:param name="licenseNumber" value="${licenseNumber}"/>
                        </c:if>
                    </c:url>
                    <a href="${prevPageUrl}" 
                       class="px-3 py-2 text-sm border border-border rounded-lg hover:bg-soft transition-colors">
                        <span class="hidden sm:inline">&laquo; <spring:message code="pagination.previous"/></span>
                        <span class="sm:hidden">
                            <svg class="w-4 h-4" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"/>
                            </svg>
                        </span>
                    </a>
                </c:when>
                <c:otherwise>
                    <span class="px-3 py-2 text-sm text-muted border border-border rounded-lg bg-soft cursor-not-allowed">
                        <span class="hidden sm:inline">&laquo; <spring:message code="pagination.previous"/></span>
                        <span class="sm:hidden">
                            <svg class="w-4 h-4" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"/>
                            </svg>
                        </span>
                    </span>
                </c:otherwise>
            </c:choose>
            
            <div class="hidden sm:flex items-center space-x-1">
                <c:set var="startPage" value="${paginatedResult.currentPage - 2 > 1 ? paginatedResult.currentPage - 2 : 1}"/>
                <c:set var="endPage" value="${paginatedResult.currentPage + 2 < paginatedResult.totalPages ? paginatedResult.currentPage + 2 : paginatedResult.totalPages}"/>
                
                <c:if test="${startPage > 1}">
                    <c:url value="${basePageUrl}" var="firstPageNumUrl">
                        <c:param name="page" value="1"/>
                        <c:param name="size" value="${paginatedResult.pageSize}"/>
                        <c:if test="${not empty searchQuery}">
                            <c:param name="q" value="${searchQuery}"/>
                        </c:if>
                        <c:if test="${not empty specialty}">
                            <c:param name="specialty" value="${specialty}"/>
                        </c:if>
                        <c:if test="${not empty licenseNumber}">
                            <c:param name="licenseNumber" value="${licenseNumber}"/>
                        </c:if>
                    </c:url>
                    <a href="${firstPageNumUrl}" 
                       class="px-3 py-2 text-sm border border-border rounded-lg hover:bg-soft transition-colors">1</a>
                    <c:if test="${startPage > 2}">
                        <span class="px-2 text-muted">...</span>
                    </c:if>
                </c:if>
                
                <c:forEach var="i" begin="${startPage}" end="${endPage}">
                    <c:choose>
                        <c:when test="${i == paginatedResult.currentPage}">
                            <span class="px-3 py-2 text-sm bg-primary text-white border border-primary rounded-lg font-medium">
                                ${i}
                            </span>
                        </c:when>
                        <c:otherwise>
                            <c:url value="${basePageUrl}" var="pageNumUrl">
                                <c:param name="page" value="${i}"/>
                                <c:param name="size" value="${paginatedResult.pageSize}"/>
                                <c:if test="${not empty searchQuery}">
                                    <c:param name="q" value="${searchQuery}"/>
                                </c:if>
                                <c:if test="${not empty specialty}">
                                    <c:param name="specialty" value="${specialty}"/>
                                </c:if>
                                <c:if test="${not empty licenseNumber}">
                                    <c:param name="licenseNumber" value="${licenseNumber}"/>
                                </c:if>
                            </c:url>
                            <a href="${pageNumUrl}" 
                               class="px-3 py-2 text-sm border border-border rounded-lg hover:bg-soft transition-colors">
                                ${i}
                            </a>
                        </c:otherwise>
                    </c:choose>
                </c:forEach>
                
                <c:if test="${endPage < paginatedResult.totalPages}">
                    <c:if test="${endPage < paginatedResult.totalPages - 1}">
                        <span class="px-2 text-muted">...</span>
                    </c:if>
                    <c:url value="${basePageUrl}" var="lastPageNumUrl">
                        <c:param name="page" value="${paginatedResult.totalPages}"/>
                        <c:param name="size" value="${paginatedResult.pageSize}"/>
                        <c:if test="${not empty searchQuery}">
                            <c:param name="q" value="${searchQuery}"/>
                        </c:if>
                        <c:if test="${not empty specialty}">
                            <c:param name="specialty" value="${specialty}"/>
                        </c:if>
                        <c:if test="${not empty licenseNumber}">
                            <c:param name="licenseNumber" value="${licenseNumber}"/>
                        </c:if>
                    </c:url>
                    <a href="${lastPageNumUrl}" 
                       class="px-3 py-2 text-sm border border-border rounded-lg hover:bg-soft transition-colors">${paginatedResult.totalPages}</a>
                </c:if>
            </div>
            
            <c:choose>
                <c:when test="${paginatedResult.hasNext()}">
                    <c:url value="${basePageUrl}" var="nextPageUrl">
                        <c:param name="page" value="${paginatedResult.nextPage}"/>
                        <c:param name="size" value="${paginatedResult.pageSize}"/>
                        <c:if test="${not empty searchQuery}">
                            <c:param name="q" value="${searchQuery}"/>
                        </c:if>
                        <c:if test="${not empty specialty}">
                            <c:param name="specialty" value="${specialty}"/>
                        </c:if>
                        <c:if test="${not empty licenseNumber}">
                            <c:param name="licenseNumber" value="${licenseNumber}"/>
                        </c:if>
                    </c:url>
                    <a href="${nextPageUrl}" 
                       class="px-3 py-2 text-sm border border-border rounded-lg hover:bg-soft transition-colors">
                        <span class="hidden sm:inline"><spring:message code="pagination.next"/> &raquo;</span>
                        <span class="sm:hidden">
                            <svg class="w-4 h-4" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7"/>
                            </svg>
                        </span>
                    </a>
                </c:when>
                <c:otherwise>
                    <span class="px-3 py-2 text-sm text-muted border border-border rounded-lg bg-soft cursor-not-allowed">
                        <span class="hidden sm:inline"><spring:message code="pagination.next"/> &raquo;</span>
                        <span class="sm:hidden">
                            <svg class="w-4 h-4" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7"/>
                            </svg>
                        </span>
                    </span>
                </c:otherwise>
            </c:choose>
            
            <c:choose>
                <c:when test="${paginatedResult.hasNext()}">
                    <c:url value="${basePageUrl}" var="lastPageUrl">
                        <c:param name="page" value="${paginatedResult.totalPages}"/>
                        <c:param name="size" value="${paginatedResult.pageSize}"/>
                        <c:if test="${not empty searchQuery}">
                            <c:param name="q" value="${searchQuery}"/>
                        </c:if>
                        <c:if test="${not empty specialty}">
                            <c:param name="specialty" value="${specialty}"/>
                        </c:if>
                        <c:if test="${not empty licenseNumber}">
                            <c:param name="licenseNumber" value="${licenseNumber}"/>
                        </c:if>
                    </c:url>
                    <a href="${lastPageUrl}" 
                       class="px-2 py-2 text-sm border border-border rounded-lg hover:bg-soft transition-colors"
                       title="<spring:message code='pagination.last'/>">
                        <svg class="w-4 h-4" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 5l7 7-7 7M5 5l7 7-7 7"/>
                        </svg>
                    </a>
                </c:when>
                <c:otherwise>
                    <span class="px-2 py-2 text-sm text-muted border border-border rounded-lg bg-soft cursor-not-allowed">
                        <svg class="w-4 h-4" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 5l7 7-7 7M5 5l7 7-7 7"/>
                        </svg>
                    </span>
                </c:otherwise>
            </c:choose>
        </div>
        
        <div class="flex items-center space-x-2 text-sm">
            <label for="pageSize" class="text-muted"><spring:message code="pagination.show"/>:</label>
            <select id="pageSize" onchange="changePageSize(this.value)" 
                    class="bg-soft border border-border rounded-lg px-2 py-1 text-sm focus:outline-none focus:border-primary focus:ring-2 focus:ring-primary/20">
                <option value="5" ${paginatedResult.pageSize == 5 ? 'selected' : ''}>5</option>
                <option value="10" ${paginatedResult.pageSize == 10 ? 'selected' : ''}>10</option>
                <option value="25" ${paginatedResult.pageSize == 25 ? 'selected' : ''}>25</option>
                <option value="50" ${paginatedResult.pageSize == 50 ? 'selected' : ''}>50</option>
            </select>
            <span class="text-muted"><spring:message code="pagination.per.page"/></span>
        </div>
    </div>
    
    <script>
        function changePageSize(newSize) {
            const url = new URL(window.location);
            url.searchParams.set('size', newSize);
            url.searchParams.set('page', '1');
            const searchQuery = "${searchQuery}";
            if (searchQuery) {
                url.searchParams.set('q', searchQuery);
            }
            window.location.href = url.toString();
        }
    </script>
</c:if>
