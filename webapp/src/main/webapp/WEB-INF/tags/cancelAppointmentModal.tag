<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<%@ attribute name="appointmentId" required="false" type="java.lang.String" %>
<%@ attribute name="cancelConfirm" required="true" %>
<%@ attribute name="cancelButton" required="true" %>

<spring:message code="form.actions.no" var="noButton" />
<spring:message code="form.actions.yes" var="yesButton" />

<!-- Cancel Appointment Modal -->
<div id="cancelModal" class="fixed inset-0 z-50 hidden">
    <div class="fixed inset-0 bg-black/50" onclick="closeCancelModal()"></div>
    <div class="relative mx-auto mt-28 w-[92%] max-w-md rounded-2xl bg-white shadow-xl border border-border">
        <div class="p-6">
            <div class="flex gap-3">
                <div class="shrink-0 w-10 h-10 rounded-full bg-red-50 flex items-center justify-center">
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"
                        class="h-6 w-6 text-red-600" fill="none" stroke="currentColor" stroke-width="1.8">
                        <path stroke-linecap="round" stroke-linejoin="round"
                            d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4c-.77-.833-1.964-.833-2.732 0L3.732 16.5c-.77.833.192 2.5 1.732 2.5z" />
                    </svg>
                </div>
                <div>
                    <h3 class="text-lg font-semibold">${cancelButton}</h3>
                    <p class="mt-1 text-sm text-muted">${cancelConfirm}</p>
                </div>
            </div>
            <div class="mt-6 flex justify-end gap-2">
                <button onclick="closeCancelModal()"
                    class="px-4 py-2 text-sm font-medium text-muted hover:text-ink transition-colors">
                    ${noButton}
                </button>
                <form method="post" id="cancelForm" style="display: inline;">
                    <button type="submit"
                        class="px-4 py-2 bg-red-600 text-white text-sm font-medium rounded-lg hover:bg-red-700 focus:outline-none focus:ring-4 focus:ring-red/20 transition-colors">
                        ${yesButton}
                    </button>
                </form>
            </div>
        </div>
    </div>
</div>

<script>
let appointmentToCancel = null;

function showCancelModal(appointmentId) {
    appointmentToCancel = appointmentId;
    // Set the form action dynamically
    const cancelBaseUrl = '<c:url value="/appointments/" />';
    document.getElementById('cancelForm').action = cancelBaseUrl + appointmentId + '/cancel';
    document.getElementById('cancelModal').classList.remove('hidden');
}

function closeCancelModal() {
    document.getElementById('cancelModal').classList.add('hidden');
    appointmentToCancel = null;
}
</script>
