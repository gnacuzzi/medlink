<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>

<spring:message code="topbar.title" var="i18ntitle"/>
<spring:message code="topbar.addbutton" var="i18naddbutton"/>


<%@ attribute name="title"       required="false" %>
<%@ attribute name="subtitle"    required="false" %>
<%@ attribute name="backHref"    required="false" %>
<%@ attribute name="avatarText"  required="false" %>
<%@ attribute name="metaRight"   required="false" %>

<%@ attribute name="ractionHref"  required="false" %>
<%@ attribute name="ractionText"  required="false" %>
<%@ attribute name="ractionType"  required="false" %> <%-- "logout" for logout button, "add" for add button --%>
<%@ attribute name="lactionHref"  required="false" %>
<%@ attribute name="lactionText"  required="false" %>
<%@ attribute name="lactionType"  required="false" %> <%-- "logout" for logout button, "add" for add button --%>

<c:if test="${not empty ractionHref}">
    <c:url var="rHref" value="${ractionHref}" />
</c:if>
<c:if test="${not empty lactionHref}">
    <c:url var="lHref" value="${lactionHref}" />
</c:if>

<%-- Dropdown button attributes --%>
<%@ attribute name="dropdownId" required="false" description="ID for dropdown button" %>
<%@ attribute name="dropdownMainText" required="false" description="Main text for dropdown button" %>
<%@ attribute name="dropdownItem1Text" required="false" description="First dropdown item text" %>
<%@ attribute name="dropdownItem1Href" required="false" description="First dropdown item href" %>
<%@ attribute name="dropdownItem1Icon" required="false" description="First dropdown item icon" %>
<%@ attribute name="dropdownItem2Text" required="false" description="Second dropdown item text" %>
<%@ attribute name="dropdownItem2Href" required="false" description="Second dropdown item href" %>
<%@ attribute name="dropdownItem2Icon" required="false" description="Second dropdown item icon" %>
<%@ attribute name="dropdownItem3Text" required="false" description="Third dropdown item text" %>
<%@ attribute name="dropdownItem3Href" required="false" description="Third dropdown item href" %>
<%@ attribute name="dropdownItem3Icon" required="false" description="Third dropdown item icon" %>

<header class="border-b border-border bg-soft px-6 md:px-10 py-4">
    <div class="flex items-center justify-between gap-4">
        <div class="flex items-center gap-3 md:gap-4 min-w-0">
            <c:if test="${not empty backHref}">
                <a href="${backHref}" class="inline-flex h-9 w-9 items-center justify-center rounded-lg hover:bg-chip focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/30" aria-label="Back">
                    <svg class="h-5 w-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path stroke-linecap="round" stroke-linejoin="round" d="M15.75 19.5L8.25 12l7.5-7.5"/></svg>
                </a>
            </c:if>

            <c:if test="${not empty avatarText}">
                <div class="hidden sm:flex h-10 w-10 items-center justify-center rounded-full bg-primary text-white font-semibold">
                    <c:out value="${avatarText}"/>
                </div>
            </c:if>

            <div class="min-w-0">
                <div class="flex items-center gap-2">
                    <h1 class="text-xl md:text-2xl font-semibold truncate"><c:out value="${empty title ? i18ntitle : title}"/></h1>
                </div>
                <c:if test="${not empty subtitle}">
                    <p class="text-sm text-muted mt-0.5"><c:out value="${subtitle}"/></p>
                </c:if>
                <c:if test="${not empty metaRight}">
                    <span class="hidden sm:inline text-sm text-muted"><c:out value="${metaRight}"/></span>
                </c:if>
            </div>
        </div>


        <div class="flex items-center gap-2">
            <c:if test="${not empty lHref}">
                <c:choose>
                    <c:when test="${lactionType eq 'logout'}">
                        <paw:logoutButton href="${lHref}" text="${lactionText}" />
                    </c:when>
                    <c:otherwise>
                        <paw:addButton href="${lHref}" text="${empty lactionText ? i18naddbutton : lactionText}" />
                    </c:otherwise>
                </c:choose>
            </c:if>
            <c:if test="${not empty rHref}">
                <c:choose>
                    <c:when test="${ractionType eq 'logout'}">
                        <paw:logoutButton href="${rHref}" text="${ractionText}" />
                    </c:when>
                    <c:otherwise>
                        <paw:addButton href="${rHref}" text="${empty ractionText ? i18naddbutton : ractionText}" />
                    </c:otherwise>
                </c:choose>
            </c:if>
            <%-- Dropdown button support --%>
            <c:if test="${not empty dropdownId and not empty dropdownMainText}">
                <paw:dropdownButton 
                    id="${dropdownId}"
                    mainText="${dropdownMainText}"
                    buttonClass="inline-flex items-center gap-2 font-medium px-4 py-2.5 text-sm rounded-full bg-primary text-white shadow hover:bg-primaryLight active:bg-primaryDark focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/30"
                    item1Text="${dropdownItem1Text}"
                    item1Href="${dropdownItem1Href}"
                    item1Icon="${dropdownItem1Icon}"
                    item2Text="${dropdownItem2Text}"
                    item2Href="${dropdownItem2Href}"
                    item2Icon="${dropdownItem2Icon}"
                    item3Text="${dropdownItem3Text}"
                    item3Href="${dropdownItem3Href}"
                    item3Icon="${dropdownItem3Icon}" />
            </c:if>
        </div>
    </div>
</header>
