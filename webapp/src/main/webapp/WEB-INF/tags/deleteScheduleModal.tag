<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ attribute name="deleteConfirm" required="true" %>
<%@ attribute name="deleteButton" required="true" %>
<%@ attribute name="schedulesBaseUrl" required="false" %>

<!-- Delete Confirmation Modal -->
<div id="deleteModal" class="fixed inset-0 z-50 hidden">
    <div class="fixed inset-0 bg-black/50" onclick="closeDeleteModal()"></div>
    <div class="relative mx-auto mt-28 w-[92%] max-w-md rounded-2xl bg-white shadow-xl border border-border">
        <div class="p-6">
            <div class="flex gap-3">
                <div class="shrink-0 rounded-full p-2 bg-red-50">
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"
                        class="h-6 w-6 text-red-600" fill="none" stroke="currentColor" stroke-width="1.8">
                        <path stroke-linecap="round" stroke-linejoin="round"
                            d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4c-.77-.833-1.964-.833-2.732 0L3.732 16.5c-.77.833.192 2.5 1.732 2.5z" />
                    </svg>
                </div>
                <div>
                    <h3 class="text-lg font-semibold">Confirm Deletion</h3>
                    <p class="mt-1 text-sm text-muted">${deleteConfirm}</p>
                </div>
            </div>
            <div class="mt-6 flex justify-end gap-2">
                <button onclick="closeDeleteModal()"
                    class="px-4 py-2 text-sm font-medium text-muted hover:text-ink transition-colors">
                    Cancel
                </button>
                <button id="confirmDeleteBtn"
                    class="px-4 py-2 bg-red-600 text-white text-sm font-medium rounded-lg hover:bg-red-700 focus:outline-none focus:ring-4 focus:ring-red/20 transition-colors">
                    ${deleteButton}
                </button>
            </div>
        </div>
    </div>
</div>

<script>
    let scheduleToDelete = null;

    function deleteSchedule(scheduleId) {
        scheduleToDelete = scheduleId;
        document.getElementById('deleteModal').classList.remove('hidden');
    }

    function closeDeleteModal() {
        document.getElementById('deleteModal').classList.add('hidden');
        scheduleToDelete = null;
    }

    document.getElementById('confirmDeleteBtn').addEventListener('click', function () {
        if (scheduleToDelete) {
            // Create a form to submit DELETE request
            const form = document.createElement('form');
            form.method = 'POST';
            form.action = '${not empty schedulesBaseUrl ? schedulesBaseUrl : "/schedules"}' + '/' + scheduleToDelete;

            // Add CSRF token if needed
            const csrfToken = document.querySelector('meta[name="_csrf"]');
            if (csrfToken) {
                const csrfInput = document.createElement('input');
                csrfInput.type = 'hidden';
                csrfInput.name = '_csrf';
                csrfInput.value = csrfToken.getAttribute('content');
                form.appendChild(csrfInput);
            }

            // Add method override for DELETE
            const methodInput = document.createElement('input');
            methodInput.type = 'hidden';
            methodInput.name = '_method';
            methodInput.value = 'DELETE';
            form.appendChild(methodInput);

            // Add source parameter - detect if we're on create page
            const fromInput = document.createElement('input');
            fromInput.type = 'hidden';
            fromInput.name = 'from';
            fromInput.value = window.location.pathname.includes('/create') ? 'create' : 'schedules';
            form.appendChild(fromInput);

            document.body.appendChild(form);
            form.submit();
        }
    });
</script>
