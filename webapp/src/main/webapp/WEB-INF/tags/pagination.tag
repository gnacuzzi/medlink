<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ attribute name="paginatedResult" required="true" type="ar.edu.itba.paw.model.PaginatedResult" %>
<%@ attribute name="baseUrl" required="false" type="java.lang.String" %>
<%@ attribute name="defaultSize" required="false" type="java.lang.String" %>
<%@ attribute name="pageParam" required="false" type="java.lang.String" %>
<%@ attribute name="sizeParam" required="false" type="java.lang.String" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<%-- Pagination constants - mirroring PaginationConstants.java --%>
<c:set var="DEFAULT_PAGE" value="1" />
<c:set var="SMALL_PAGE_SIZE" value="5" />
<c:set var="DEFAULT_PAGE_SIZE" value="10" />
<c:set var="MEDIUM_PAGE_SIZE" value="25" />
<c:set var="LARGE_PAGE_SIZE" value="50" />
<c:set var="PAGE_RANGE_DISPLAY" value="2" /><%-- Number of pages to show before/after current page --%>
<c:set var="PAGE_RANGE" value="2" /><%-- Number of pages to show before and after current page --%>

<c:set var="pageParamName" value="${empty pageParam ? 'page' : pageParam}" />
<c:set var="sizeParamName" value="${empty sizeParam ? 'size' : sizeParam}" />

<c:set var="rawPath" value="${empty baseUrl ? pageContext.request.requestURI : baseUrl}" />
<c:if test="${fn:startsWith(rawPath, pageContext.request.contextPath)}">
    <c:set var="rawPath"
           value="${fn:substring(rawPath, fn:length(pageContext.request.contextPath), fn:length(rawPath))}" />
</c:if>
<c:set var="path" value="${fn:startsWith(rawPath, '/') ? rawPath : '/'.concat(rawPath)}" />



<c:set var="effectiveSize" value="${empty param[sizeParamName] ? (empty defaultSize ? paginatedResult.pageSize : defaultSize) : param[sizeParamName]}"/>

<c:if test="${paginatedResult.totalItems > 0}">
    <div class="text-center text-sm text-muted mt-4 mb-2">
        <spring:message code="pagination.showing"/> <span class="font-medium text-foreground">${paginatedResult.startItem} - ${paginatedResult.endItem}</span>
        <spring:message code="pagination.of"/> <span class="font-medium text-foreground">${paginatedResult.totalItems}</span>
        <!--todo: revisar que funcione deployado porque me estan pasando cosas raras con el i18n-->
        <fmt:parseNumber var="totalItemsNum" value="${paginatedResult.totalItems}" />
        <spring:message code="pagination.results" arguments="${totalItemsNum}"/>
    </div>
</c:if>

<c:if test="${paginatedResult.totalItems > 0}">
    <c:set var="basePageUrl" value="${empty path ? '' : path}"/>
    
    <div class="flex flex-col gap-4">
        <c:if test="${paginatedResult.totalPages > 1}">
            <div class="flex flex-col items-center gap-4">
                <div class="text-sm text-muted sm:hidden">
                    <spring:message code="pagination.page"/> ${paginatedResult.currentPage} <spring:message code="pagination.of"/> ${paginatedResult.totalPages}
                </div>
                
                <div class="flex items-center space-x-1 sm:space-x-2">
            <c:choose>
                <c:when test="${paginatedResult.hasPrevious()}">
                    <c:url value="${basePageUrl}" var="firstPageUrl">
                        <c:forEach var="pv" items="${paramValues}">
                            <c:if test="${pv.key ne pageParamName && pv.key ne sizeParamName}">
                                <c:forEach var="v" items="${pv.value}">
                                    <c:param name="${pv.key}" value="${v}" />
                                </c:forEach>
                            </c:if>
                        </c:forEach>
                        <c:param name="${pageParamName}" value="${DEFAULT_PAGE}"/>
                        <c:param name="${sizeParamName}" value="${effectiveSize}"/>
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
                        <c:forEach var="pv" items="${paramValues}">
                            <c:if test="${pv.key ne pageParamName && pv.key ne sizeParamName}">
                                <c:forEach var="v" items="${pv.value}">
                                    <c:param name="${pv.key}" value="${v}" />
                                </c:forEach>
                            </c:if>
                        </c:forEach>
                        <c:param name="${pageParamName}" value="${paginatedResult.previousPage}"/>
                        <c:param name="${sizeParamName}" value="${effectiveSize}"/>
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
                <c:set var="startPage" value="${paginatedResult.currentPage - PAGE_RANGE_DISPLAY > 1 ? paginatedResult.currentPage - PAGE_RANGE_DISPLAY : 1}"/>
                <c:set var="endPage" value="${paginatedResult.currentPage + PAGE_RANGE_DISPLAY < paginatedResult.totalPages ? paginatedResult.currentPage + PAGE_RANGE_DISPLAY : paginatedResult.totalPages}"/>                <c:if test="${startPage > 1}">
                    <c:url value="${basePageUrl}" var="firstPageNumUrl">
                        <c:forEach var="pv" items="${paramValues}">
                            <c:if test="${pv.key ne pageParamName && pv.key ne sizeParamName}">
                                <c:forEach var="v" items="${pv.value}">
                                    <c:param name="${pv.key}" value="${v}" />
                                </c:forEach>
                            </c:if>
                        </c:forEach>
                        <c:param name="${pageParamName}" value="${DEFAULT_PAGE}"/>
                        <c:param name="${sizeParamName}" value="${effectiveSize}"/>
                        <c:if test="${not empty param.q}">
                            <c:param name="q" value="${param.q}"/>
                        </c:if>
                    </c:url>
                    <a href="${firstPageNumUrl}" 
                       class="px-3 py-2 text-sm border border-border rounded-lg hover:bg-soft transition-colors">${DEFAULT_PAGE}</a>
                    <c:if test="${startPage > DEFAULT_PAGE + 1}">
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
                                <c:forEach var="pv" items="${paramValues}">
                                    <c:if test="${pv.key ne pageParamName && pv.key ne sizeParamName}">
                                        <c:forEach var="v" items="${pv.value}">
                                            <c:param name="${pv.key}" value="${v}" />
                                        </c:forEach>
                                    </c:if>
                                </c:forEach>
                                <c:param name="${pageParamName}" value="${i}"/>
                                <c:param name="${sizeParamName}" value="${effectiveSize}"/>
                                <c:if test="${not empty param.q}">
                                    <c:param name="q" value="${param.q}"/>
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
                        <c:forEach var="pv" items="${paramValues}">
                            <c:if test="${pv.key ne pageParamName && pv.key ne sizeParamName}">
                                <c:forEach var="v" items="${pv.value}">
                                    <c:param name="${pv.key}" value="${v}" />
                                </c:forEach>
                            </c:if>
                        </c:forEach>
                        <c:param name="${pageParamName}" value="${paginatedResult.totalPages}"/>
                        <c:param name="${sizeParamName}" value="${effectiveSize}"/>
                        <c:if test="${not empty param.q}">
                            <c:param name="q" value="${param.q}"/>
                        </c:if>
                    </c:url>
                    <a href="${lastPageNumUrl}" 
                       class="px-3 py-2 text-sm border border-border rounded-lg hover:bg-soft transition-colors">${paginatedResult.totalPages}</a>
                </c:if>
            </div>
            
            <c:choose>
                <c:when test="${paginatedResult.hasNext()}">
                    <c:url value="${basePageUrl}" var="nextPageUrl">
                        <c:forEach var="pv" items="${paramValues}">
                            <c:if test="${pv.key ne pageParamName && pv.key ne sizeParamName}">
                                <c:forEach var="v" items="${pv.value}">
                                    <c:param name="${pv.key}" value="${v}" />
                                </c:forEach>
                            </c:if>
                        </c:forEach>
                        <c:param name="${pageParamName}" value="${paginatedResult.nextPage}"/>
                        <c:param name="${sizeParamName}" value="${effectiveSize}"/>
                        <c:if test="${not empty param.q}">
                            <c:param name="q" value="${param.q}"/>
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
                        <c:forEach var="pv" items="${paramValues}">
                            <c:if test="${pv.key ne pageParamName && pv.key ne sizeParamName}">
                                <c:forEach var="v" items="${pv.value}">
                                    <c:param name="${pv.key}" value="${v}" />
                                </c:forEach>
                            </c:if>
                        </c:forEach>
                        <c:param name="${pageParamName}" value="${paginatedResult.totalPages}"/>
                        <c:param name="${sizeParamName}" value="${effectiveSize}"/>
                        <c:if test="${not empty param.q}">
                            <c:param name="q" value="${param.q}"/>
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
            </div>
        </c:if>
        
        <div class="flex justify-center">
  <form method="get" action="${baseUrl}" class="flex items-center justify-center space-x-2 text-sm">

    <c:forEach var="e" items="${paramValues}">
      <c:if test="${e.key ne pageParamName && e.key ne sizeParamName}">
        <c:forEach var="v" items="${e.value}">
          <input type="hidden" name="${e.key}" value="${fn:escapeXml(v)}" />
        </c:forEach>
      </c:if>
    </c:forEach>

    <input type="hidden" name="${pageParamName}" value="${DEFAULT_PAGE}"/>

    <label class="text-muted"><spring:message code="pagination.show"/>:</label>
    <select name="${sizeParamName}"
            onchange="this.form.submit()"
            class="bg-soft border border-border rounded-lg px-2 py-1 text-sm focus:outline-none focus:border-primary focus:ring-2 focus:ring-primary/20">
      <%-- Page size options: Using JSTL variables that mirror PaginationConstants.java --%>
      <option value="${SMALL_PAGE_SIZE}"  ${effectiveSize == SMALL_PAGE_SIZE  ? 'selected' : ''}>${SMALL_PAGE_SIZE}</option>
      <option value="${DEFAULT_PAGE_SIZE}" ${effectiveSize == DEFAULT_PAGE_SIZE ? 'selected' : ''}>${DEFAULT_PAGE_SIZE}</option>
      <option value="${MEDIUM_PAGE_SIZE}" ${effectiveSize == MEDIUM_PAGE_SIZE ? 'selected' : ''}>${MEDIUM_PAGE_SIZE}</option>
      <option value="${LARGE_PAGE_SIZE}" ${effectiveSize == LARGE_PAGE_SIZE ? 'selected' : ''}>${LARGE_PAGE_SIZE}</option>
    </select>
    <span class="text-muted"><spring:message code="pagination.per.page"/></span>
  </form>
</div>
    </div>
    
    <script>
    (function(){
        var script = document.currentScript;
        var container = script && script.previousElementSibling ? script.previousElementSibling : script.parentElement;
        if (!container) return;
        var sel = container.querySelector('select[name="${sizeParamName}"]');
        if (!sel) return;

        function sync() {
            var paramValue = new URLSearchParams(location.search).get('${sizeParamName}');
            var defaultVal = '${empty defaultSize ? paginatedResult.pageSize : defaultSize}';
            var s = paramValue !== null ? paramValue : defaultVal;
            if (sel.value !== s) sel.value = s;
        }

        sync();
        window.addEventListener('pageshow', sync);
    })();
    </script>



</c:if>
