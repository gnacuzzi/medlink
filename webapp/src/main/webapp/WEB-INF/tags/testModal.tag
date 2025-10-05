<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>

<%@ attribute name="appointmentId" required="true" type="java.util.UUID" %>

<!-- Test Modal -->
<div id="testModal-${appointmentId}" class="fixed inset-0 z-50 hidden">
    <div class="fixed inset-0 bg-black/50" onclick="document.getElementById('testModal-${appointmentId}').classList.add('hidden')"></div>
    <div class="relative mx-auto mt-28 w-[92%] max-w-md rounded-2xl bg-white shadow-xl border border-border">
        <div class="p-6">
            <h3 class="text-lg font-semibold">Test Modal</h3>
            <p class="mt-1 text-sm text-muted">This is a test modal for appointment ${appointmentId}</p>
            <div class="mt-6 flex justify-end gap-2">
                <button onclick="document.getElementById('testModal-${appointmentId}').classList.add('hidden')"
                    class="px-4 py-2 text-sm font-medium text-muted hover:text-ink transition-colors">
                    Close
                </button>
            </div>
        </div>
    </div>
</div>
