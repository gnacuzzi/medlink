<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<%@ attribute name="deleteConfirm" required="true" %>
<%@ attribute name="deleteButton" required="true" %>
<%@ attribute name="examId" required="true" %>

<!-- Delete File Confirmation Modal -->
<div id="deleteFileModal" class="fixed inset-0 z-50 hidden">
    <div class="fixed inset-0 bg-black/50" onclick="closeDeleteFileModal()"></div>
    <div class="fixed inset-0 flex items-center justify-center p-4">
        <div class="relative w-full max-w-md rounded-2xl bg-white shadow-xl border border-border">
            <div class="p-6">
                <div class="flex gap-3">
                    <div class="shrink-0 rounded-full p-2 bg-red-50 flex items-center justify-center">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"
                            class="h-6 w-6 text-red-600 flex-shrink-0" fill="none" stroke="currentColor" stroke-width="1.8">
                            <path stroke-linecap="round" stroke-linejoin="round"
                                d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4c-.77-.833-1.964-.833-2.732 0L3.732 16.5c-.77.833.192 2.5 1.732 2.5z" />
                        </svg>
                    </div>
                    <div class="flex-1">
                        <h3 class="text-lg font-semibold text-gray-900"><spring:message code="file.delete.title" text="Confirm File Deletion" /></h3>
                        <p class="mt-1 text-sm text-gray-600">${deleteConfirm}</p>
                    </div>
                </div>
                <div class="mt-6 flex justify-end gap-3">
                    <button onclick="closeDeleteFileModal()"
                        class="px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-gray-500 focus:ring-offset-2 transition-colors">
                        <spring:message code="button.cancel" text="Cancel" />
                    </button>
                    <button id="confirmDeleteFileBtn"
                        class="px-4 py-2 bg-red-600 text-white text-sm font-medium rounded-lg hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-red-500 focus:ring-offset-2 transition-colors">
                        ${deleteButton}
                    </button>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
    let fileToDelete = null;
    let examId = '${examId}';

    function deleteFile(fileId) {
        fileToDelete = fileId;
        document.getElementById('deleteFileModal').classList.remove('hidden');
    }

    function closeDeleteFileModal() {
        document.getElementById('deleteFileModal').classList.add('hidden');
        fileToDelete = null;
    }

    document.getElementById('confirmDeleteFileBtn').addEventListener('click', function () {
        if (fileToDelete && examId) {
            // Create a form to submit DELETE request
            const form = document.createElement('form');
            form.method = 'POST';
            form.action = '/' + fileToDelete;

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

            document.body.appendChild(form);
            form.submit();
        }
    });
</script>
