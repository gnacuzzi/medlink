<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>

<spring:message code="addButton.title.default" var="addButton"/>

<%@ attribute name="text"     required="false" %>
<%@ attribute name="href"     required="false" %>
<%@ attribute name="type"     required="false" %>
<%@ attribute name="size"     required="false" %>
<%@ attribute name="disabled" required="false" type="java.lang.Boolean" %>

<c:set var="label" value="${empty text ? addButton : text}" />
<c:set var="isDisabled" value="${disabled ne null ? disabled : false}" />
<c:set var="sz">
    <c:choose>
        <c:when test="${size eq 'sm'}">px-3 py-1.5 text-sm rounded-full</c:when>
        <c:when test="${size eq 'lg'}">px-5 py-3 text-base rounded-full</c:when>
        <c:otherwise>px-4 py-2.5 text-sm rounded-full</c:otherwise> <%-- md --%>
    </c:choose>
</c:set>

<c:set var="classes"
       value="inline-flex items-center gap-2 font-medium ${sz}
              bg-primary text-white shadow hover:bg-primaryLight active:bg-primaryDark
              focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/30
              disabled:opacity-60 disabled:pointer-events-none" />

<c:choose>
    <c:when test="${not empty href}">
        <a href="${href}" class="${classes}" aria-disabled="${isDisabled}">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16M4 12h16"/>
            </svg>
            <span><c:out value="${label}"/></span>
        </a>
    </c:when>
    <c:otherwise>
        <button type="${empty type ? 'button' : type}" class="${classes}" <c:if test="${isDisabled}">disabled</c:if>>
            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16M4 12h16"/>
            </svg>
            <span><c:out value="${label}"/></span>
        </button>
    </c:otherwise>
</c:choose>
