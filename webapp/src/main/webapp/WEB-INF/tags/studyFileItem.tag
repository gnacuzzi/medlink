<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring"  uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<spring:message code="studyFileItem.download" var="i18ndownload"/>
<spring:message code="studyFileItem.view" var="i18nview" text="View"/>
<spring:message code="studyFileItem.preview" var="i18npreview" text="Preview"/>
<spring:message code="studyFileItem.hide" var="i18nhide" text="Hide"/>
<spring:message code="studyFileItem.delete" var="i18ndelete" text="Delete"/>

<%@ attribute name="fileName"     required="true"  %>
<%@ attribute name="downloadHref" required="false" %>
<%@ attribute name="viewHref"     required="false" %>
<%@ attribute name="deleteHref"  required="false" %>
<%@ attribute name="showDelete"  required="false" %>

<c:set var="lowerFileName" value="${fn:toLowerCase(fileName)}"/>
<c:set var="isViewable" value="${fn:contains(lowerFileName, '.pdf') or 
                                 fn:contains(lowerFileName, '.jpg') or 
                                 fn:contains(lowerFileName, '.jpeg') or 
                                 fn:contains(lowerFileName, '.png') or 
                                 fn:contains(lowerFileName, '.gif') or 
                                 fn:contains(lowerFileName, '.webp') or 
                                 fn:contains(lowerFileName, '.svg') or 
                                 fn:contains(lowerFileName, '.txt') or 
                                 fn:contains(lowerFileName, '.html')}"/>

<div class="rounded-lg border border-border bg-soft overflow-hidden">
    <div class="flex items-center justify-between px-3 py-2">
        <div class="flex items-center gap-2 min-w-0">
            <svg class="h-4 w-4 text-muted shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path stroke-linecap="round" stroke-linejoin="round" d="M7 3h7l5 5v13a1 1 0 01-1 1H7a1 1 0 01-1-1V4a1 1 0 011-1zM14 3v6h6"/>
            </svg>
            <span class="text-ink text-sm font-medium truncate">
                <c:out value="${fileName}"/>
            </span>
        </div>

        <div class="flex items-center gap-2 shrink-0">
            <c:if test="${isViewable and not empty viewHref}">
                <button onclick="togglePreview(this)" 
                        class="inline-flex items-center gap-1 rounded-md border border-border bg-background px-2.5 py-1 text-xs text-ink hover:bg-chip focus:outline-none focus-visible:ring-2 focus-visible:ring-primary">
                    <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"/>
                        <path stroke-linecap="round" stroke-linejoin="round" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"/>
                    </svg>
                    <span class="preview-text">${i18npreview}</span>
                </button>
            </c:if>
            
            <c:if test="${not empty downloadHref}">
                <a href="${downloadHref}"
                   class="inline-flex items-center gap-1 rounded-md border border-border bg-background px-2.5 py-1 text-xs text-ink hover:bg-chip focus:outline-none focus-visible:ring-2 focus-visible:ring-primary">
                    <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M12 4v12m0 0l-4-4m4 4l4-4M4 20h16"/>
                    </svg>
                    <c:out value="${i18ndownload}"/>
                </a>
            </c:if>
            
            <c:if test="${showDelete and not empty deleteHref}">
                <form method="post" action="${deleteHref}" style="display: inline;">
                    <input type="hidden" name="_method" value="DELETE" />
                    <button type="submit"
                       class="inline-flex items-center gap-1 rounded-md border border-red-300 bg-red-50 px-2.5 py-1 text-xs text-red-700 hover:bg-red-100 focus:outline-none focus-visible:ring-2 focus-visible:ring-red-500"
                       onclick="return confirm('${i18ndelete}?')">
                        <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"/>
                        </svg>
                        <c:out value="${i18ndelete}"/>
                    </button>
                </form>
            </c:if>
        </div>
    </div>

    <c:if test="${isViewable and not empty viewHref}">
        <div class="preview-container border-t border-border bg-background" style="display: none;">
            <div class="p-3">
                <div class="rounded-lg overflow-hidden border border-border bg-white" style="height: 480px;">
                    <iframe
                            src="${viewHref}"
                            width="100%"
                            height="100%"
                            style="border:0; object-fit: contain;"
                            allow="autoplay"
                            loading="lazy">
                    </iframe>
                </div>
            </div>
        </div>
    </c:if>
</div>

<!-- Para mejorar la forma en la que se ven las imagenes en la pantalla -->
<!-- todo: ver si se puede mejorar este estilo -->
<style>
.preview-container iframe {
    background: white;
}
.preview-container iframe[src*=".jpg"],
.preview-container iframe[src*=".jpeg"], 
.preview-container iframe[src*=".png"], 
.preview-container iframe[src*=".gif"], 
.preview-container iframe[src*=".webp"], 
.preview-container iframe[src*=".svg"] {
    background: #f8f9fa;
    display: flex;
    align-items: center;
    justify-content: center;
}
</style>

<script>
function togglePreview(button) {
    const container = button.closest('.rounded-lg');
    const previewContainer = container.querySelector('.preview-container');
    const previewText = button.querySelector('.preview-text');
    
    if (previewContainer.style.display === 'none') {
        previewContainer.style.display = 'block';
        previewText.textContent = '${i18nhide}';
        button.setAttribute('aria-expanded', 'true');
    } else {
        previewContainer.style.display = 'none';
        previewText.textContent = '${i18npreview}';
        button.setAttribute('aria-expanded', 'false');
    }
}
</script>

