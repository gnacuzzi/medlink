<%@ tag description="Form field wrapper" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ attribute name="label" required="true" type="java.lang.String" %>
<%@ attribute name="forId" required="true" type="java.lang.String" %>
<%@ attribute name="help" required="false" type="java.lang.String" %>
<div class="flex flex-col gap-1.5">
    <label for="${forId}" class="text-sm font-medium text-ink"><c:out value="${label}"/></label>
    <jsp:doBody/>
    <c:if test="${not empty help}">
        <p class="text-xs text-muted"><c:out value="${help}"/></p>
    </c:if>
</div>
