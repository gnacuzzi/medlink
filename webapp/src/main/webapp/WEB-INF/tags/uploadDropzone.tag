<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>

<spring:message code="uploadDropzone.title" var="i18ntitle"/>
<spring:message code="uploadDropzone.description" var="i18ndescription"/>
<spring:message code="uploadDropzone.formats" var="i18formats"/>
<spring:message code="uploadDropzone.choose" var="i18nchoose"/>
<spring:message code="uploadDropzone.submit" var="i18nsubmit"/>

<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <div class="p-5 md:p-6">
        <h2 class="text-base font-semibold text-ink mb-4"><c:out value="${i18ntitle}"/></h2>

        <div class="rounded-2xl border-2 border-dashed border-primary/30 bg-primary/5 p-8 md:p-12">
            <div class="flex flex-col items-center text-center gap-3">
                <svg class="h-12 w-12 text-muted" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M12 16V7m0 0l-4 4m4-4l4 4M4 17v2a1 1 0 001 1h14a1 1 0 001-1v-2"/>
                </svg>

                <p class="text-lg font-medium text-ink"><c:out value="${i18ndescription}"/></p>
                <p class="text-sm text-muted"><c:out value="${i18formats}"/></p>

                <button type="button"
                        class="mt-2 inline-flex items-center rounded-xl border border-primary/40 text-primary bg-soft px-4 py-2 text-sm font-semibold hover:bg-chip focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/20">
                    <c:out value="${i18nchoose}"/>
                </button>
            </div>
        </div>
    </div>

    <div class="px-5 md:px-6 pb-5 md:pb-6 pt-4 flex justify-end">
        <button type="button"
                class="inline-flex items-center rounded-xl bg-primary text-white px-5 py-2.5 text-sm font-semibold hover:bg-primaryLight active:bg-primaryDark focus:outline-none focus-visible:ring-4 focus-visible:ring-primary/30">
            <c:out value="${i18nsubmit}"/>
        </button>
    </div>
</section>
