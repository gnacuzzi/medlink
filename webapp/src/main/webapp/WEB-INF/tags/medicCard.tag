<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c"  uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<spring:message code="medicCard.specialty" var="i18nSpecialty"/>

<%@ attribute name="id"          required="true"  %>
<%@ attribute name="name"        required="true"  %>
<%@ attribute name="email"       required="false" %>
<%@ attribute name="specialty"   required="false" %>
<%@ attribute name="detailsHref" required="false" %>
<%@ attribute name="initials"    required="false" %>

<c:set var="ini" value="${not empty initials ? initials : fn:toUpperCase(fn:substring(name,0,1))}" />
<c:choose>
    <c:when test="${empty detailsHref}">
        <c:url var="href" value="/medic/${id}" />
    </c:when>
    <c:otherwise>
        <c:set var="href" value="${detailsHref}" />
    </c:otherwise>
</c:choose>

<article class="w-full rounded-2xl border border-border bg-soft p-4 md:p-6 shadow-sm text-ink">
    <div class="flex items-center gap-4 md:gap-6">
        <div class="flex h-12 w-12 shrink-0 items-center justify-center rounded-full bg-primary text-white font-semibold">
            <c:out value="${ini}"/>
        </div>

        <div class="flex-1 min-w-0 text-left">
            <h3 class="text-lg font-semibold truncate text-ink">
                <c:out value="${name}"/>
            </h3>

            <div class="mt-1 flex flex-wrap items-center gap-x-3 gap-y-1 text-sm text-muted">
                <c:if test="${not empty specialty}">
                    <span><c:out value="${i18nSpecialty}"/> <c:out value="${specialty}"/></span>
                </c:if>

                <c:if test="${not empty email}">
                    <span class="hidden md:inline">-</span>
                    <span class="truncate"><c:out value="${email}"/></span>
                </c:if>
            </div>
        </div>

        <div class="flex items-center gap-3 shrink-0">

            <paw:viewDetailsButton href="${href}" />
        </div>
    </div>
</article>

