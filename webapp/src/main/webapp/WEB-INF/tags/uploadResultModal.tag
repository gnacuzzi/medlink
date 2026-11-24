<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ attribute name="status" required="true" %>
<%@ attribute name="title" required="false" %>
<%@ attribute name="message" required="false" %>
<%@ attribute name="primaryHref" required="false" %>
<%@ attribute name="primaryText" required="false" %>
<%@ attribute name="closeText" required="false" %>
<%@ attribute name="visible" required="false" type="java.lang.Boolean" %> <%-- default: true --%>
<%@ attribute name="id" required="false" %>
<%@ attribute name="autoCloseMs" required="false" type="java.lang.Integer" %>

<c:set var="modalId" value="${empty id ? 'uploadModal' : id}" />
<c:set var="isVisible" value="${visible ne false}" />
<c:set var="isSuccess" value="${status eq 'success' or status eq 'ok' or status eq 'completed'}" />
<c:set var="computedTitle" value="${empty title ? (isSuccess ? 'Upload successful' : 'Upload failed') : title}" />
<c:set var="closeLabel" value="${empty closeText ? 'Close' : closeText}" />
<c:set var="primaryLabel" value="${empty primaryText ? (isSuccess ? 'View' : 'Retry') : primaryText}" />

<div id="${modalId}" class="fixed inset-0 z-50 ${isVisible ? '' : 'hidden'}">
  <div class="absolute inset-0 bg-black/40" data-close="true" aria-hidden="true"></div>

  <div role="dialog" aria-modal="true" aria-labelledby="${modalId}-title"
       class="relative mx-auto mt-28 w-[92%] max-w-md rounded-2xl bg-white shadow-xl border border-border">
    <button type="button" class="absolute right-3 top-3 text-muted hover:text-foreground" data-close="true" aria-label="Close">✕</button>

    <div class="p-6">
      <div class="flex gap-3">
        <div class="shrink-0 rounded-full p-2 ${isSuccess ? 'bg-green-50' : 'bg-red-50'}">
          <c:choose>
            <c:when test="${isSuccess}">
              <!-- Check icon -->
              <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" class="h-6 w-6 text-green-600" fill="none" stroke="currentColor" stroke-width="1.8">
                <path stroke-linecap="round" stroke-linejoin="round" d="M9 12l2 2 4-4M12 21a9 9 0 110-18 9 9 0 010 18z"/>
              </svg>
            </c:when>
            <c:otherwise>
              <!-- X-circle icon -->
              <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" class="h-6 w-6 text-red-600" fill="none" stroke="currentColor" stroke-width="1.8">
                <path stroke-linecap="round" stroke-linejoin="round" d="M10 10l4 4m0-4l-4 4M12 21a9 9 0 110-18 9 9 0 010 18z"/>
              </svg>
            </c:otherwise>
          </c:choose>
        </div>

        <div>
          <h3 id="${modalId}-title" class="text-lg font-semibold">${computedTitle}</h3>
          <c:if test="${not empty message}">
            <p class="mt-1 text-sm text-muted">${message}</p>
          </c:if>
        </div>
      </div>

      <div class="mt-6 flex justify-end gap-2">
        <c:if test="${not empty primaryHref}">
          <a href="${primaryHref}"
             class="px-3 py-2 rounded-lg bg-primary text-white hover:bg-primary/90">${primaryLabel}</a>
        </c:if>
        <button type="button" class="px-3 py-2 rounded-lg bg-soft border border-border hover:bg-soft/80" data-close="true">
          ${closeLabel}
        </button>
      </div>
    </div>
  </div>
</div>

<script>
(function(){
  var root = document.getElementById('${modalId}');
  if(!root) return;

  root.addEventListener('click', function(e){
    if (e.target.closest('[data-close="true"]')) {
      root.classList.add('hidden');
    }
  });

  var autoMs = ${empty autoCloseMs ? -1 : autoCloseMs};
  if (autoMs > 0) {
    setTimeout(function(){ root.classList.add('hidden'); }, autoMs);
  }
})();
</script>
