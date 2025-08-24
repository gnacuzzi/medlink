<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ attribute name="title" required="false" %>
<%@ attribute name="subtitle" required="false" %>

<header class="h-20 border-b border-border bg-soft px-8 md:px-12 py-4 flex items-center justify-between">
    <div>
        <h1 class="text-2xl font-semibold"><c:out value="${empty title ? 'Dashboard' : title}"/></h1>
        <p class="text-sm text-muted"><c:out value="${empty subtitle ? 'Description' : subtitle}"/></p>
    </div>
    <div class="flex items-center gap-2">
        <paw:addButton href="<c:url value='/patients/new'/>" text="Request exam"/>
    </div>
</header>
