<%@ tag description="Card section" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ attribute name="title" required="true" type="java.lang.String" %>
<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <header class="px-5 py-3 border-b border-border">
        <h2 class="text-sm font-semibold tracking-wide text-ink"><c:out value="${title}"/></h2>
    </header>
    <div class="p-5">
        <jsp:doBody/>
    </div>
</section>
