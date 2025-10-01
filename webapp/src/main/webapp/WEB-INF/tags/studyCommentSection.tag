<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>

<spring:message code="exam.comment.title" var="i18ntitle"/>
<spring:message code="exam.comment.notAvailable" var="i18nNoComments"/>

<%@ attribute name="observations" required="true" %>

<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <header class="flex items-center gap-2 px-5 py-3 border-b border-border">
        <svg class="h-5 w-5 text-primary" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" d="M7.5 8.25h9m-9 3H12m-9.75 1.51c0 1.6 1.123 2.994 2.707 3.227 1.129.166 2.27.293 3.423.379.35.026.67.21.865.501L12 21l2.755-4.133a1.14 1.14 0 01.865-.501 48.172 48.172 0 003.423-.379c1.584-.233 2.707-1.626 2.707-3.228V6.741c0-1.602-1.123-2.995-2.707-3.228A48.394 48.394 0 0012 3c-2.392 0-4.744.175-7.043.513C3.373 3.746 2.25 5.14 2.25 6.741v6.018z"/>
        </svg>
        <h2 class="text-sm font-semibold text-ink"><c:out value="${i18ntitle}"/></h2>
    </header>

    <div class="p-5 space-y-4">
        <c:if test="${not empty observations}">
            <p class="text-ink mb-4 whitespace-pre-wrap break-all"><c:out value="${observations}"/></p>
        </c:if>
        <c:if test="${empty observations}">
            <p class="text-ink mb-4"><c:out value="${i18nNoComments}"/></p>
        </c:if>
    </div>
</section>
