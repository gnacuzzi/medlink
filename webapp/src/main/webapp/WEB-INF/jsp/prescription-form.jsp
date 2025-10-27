<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
            <%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
                <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

                    <spring:message code="prescriptionForm.title" var="i18nTitle" />
                    <spring:message code="prescriptionForm.subtitle" var="i18nSubtitle" />
                    <spring:message code="select.placeholder" var="i18nSelect" />

                    <spring:message code="prescriptionForm.section" var="i18nPrescriptionDetails" />
                    <spring:message code="prescriptionForm.frequency" var="i18nFrequency" />
                    <spring:message code="prescriptionForm.frequency.placeholder" var="i18nFrequencyPlaceholder" />
                    <spring:message code="prescriptionForm.description" var="i18nDescription" />
                    <spring:message code="prescriptionForm.description.help" var="i18nDescriptionHelp" />

                    <spring:message code="prescriptionForm.attachments.section" var="i18nAttachments" />
                    <spring:message code="prescriptionForm.files.supported" var="i18nSupported" />
                    <spring:message code="prescriptionForm.upload.browse" var="i18nBrowse" />
                    <spring:message code="prescriptionForm.upload.none" var="i18nNone" />
                    <spring:message code="prescriptionForm.upload.count" var="i18nCount" />

                    <spring:message code="prescriptionForm.actions.send" var="i18nSend" />
                    <spring:message code="prescriptionForm.actions.cancel" var="i18nCancel" />

                    <c:choose>
                        <c:when test="${not empty appointmentId}">
                            <c:set var="activeNav" value="appointments" />
                        </c:when>
                        <c:otherwise>
                            <c:set var="activeNav" value="patients" />
                        </c:otherwise>
                    </c:choose>

                    <paw:appLayout pageTitle="${i18nTitle}" pageSubtitle="${i18nSubtitle}" activeNav="${activeNav}"
                        backHref="${backUrl}">
                        <form:form modelAttribute="prescriptionForm" method="post" enctype="multipart/form-data"
                            cssClass="w-full max-w-5xl mx-auto space-y-8">

                            <c:if test="${not empty globalUploadError}">
                                <div class="alert alert-danger text-sm">
                                    <spring:message code="upload.global.error" text="${globalUploadError}" />
                                </div>
                            </c:if>

                            <c:if test="${not empty fileErrors}">
                                <div class="alert alert-danger text-sm">
                                    <ul class="list-disc list-inside">
                                        <c:forEach var="err" items="${fileErrors}">
                                            <li>
                                                <c:out value="${err}" />
                                            </li>
                                        </c:forEach>
                                    </ul>
                                </div>
                            </c:if>

                            <form:hidden path="patientId" />
                            <form:hidden path="appointmentId" />

                            <!-- Appointment Information (if creating from appointment) -->
                            <c:if test="${not empty appointment}">
                                <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                    <div class="flex items-center gap-3 mb-4">
                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-primary" fill="none"
                                            viewBox="0 0 24 24" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                                d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                                        </svg>
                                        <h3 class="font-semibold text-ink">
                                            <spring:message code="prescriptionForm.appointment.associated"
                                                text="Associated Appointment" />
                                        </h3>
                                    </div>

                                    <div class="space-y-3">
                                        <div>
                                            <label
                                                class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">
                                                <spring:message code="appointment.date" text="Date" />
                                            </label>
                                            <p class="text-sm text-ink">
                                                <c:set var="appointmentDateFormatted">
                                                    <paw:dateFormat date="${appointment.appointmentAt}"
                                                        type="datetime-long" />
                                                </c:set>
                                                <c:out value="${appointmentDateFormatted}" />
                                            </p>
                                        </div>

                                        <div>
                                            <label
                                                class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">
                                                <spring:message code="appointment.reason" text="Reason" />
                                            </label>
                                            <p class="text-sm text-ink">
                                                <c:out value="${appointment.reason}" />
                                            </p>
                                        </div>
                                    </div>
                                </div>
                            </c:if>

                            <paw:sectionCard title="${i18nPrescriptionDetails}">
                                <div class="space-y-6">
                                    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                                        <form:hidden path="medicId" />

                                        <paw:formField label="${i18nFrequency}" forId="frequency">
                                            <form:input path="frequency" id="frequency"
                                                cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"
                                                placeholder="${i18nFrequencyPlaceholder}" />
                                            <form:errors path="frequency" element="p"
                                                cssClass="text-xs text-red-600 mt-1" />
                                        </paw:formField>
                                    </div>

                                    <paw:formField label="${i18nDescription}" forId="description">
                                        <form:textarea path="description" id="description" rows="4"
                                            cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm" />
                                        <p class="text-xs text-muted mt-1">${i18nDescriptionHelp}</p>
                                        <form:errors path="description" element="p"
                                            cssClass="text-xs text-red-600 mt-1" />
                                    </paw:formField>
                                </div>
                            </paw:sectionCard>

                            <div class="space-y-3">
                                <h3 class="text-lg font-semibold text-ink">
                                    <c:out value="${i18nAttachments}" />
                                </h3>
                                <input id="prescriptionFiles" name="prescriptionFiles" type="file" multiple
                                    accept=".pdf,.jpg,.jpeg,.png"
                                    class="block w-full text-sm text-muted file:mr-3 file:rounded-lg file:border file:border-border file:bg-soft file:px-4 file:py-2.5 file:text-sm file:font-semibold hover:file:bg-chip" />
                                <p class="text-xs text-muted">${i18nSupported}</p>
                                <form:errors path="prescriptionFiles" element="p"
                                    cssClass="text-xs text-red-600 mt-1" />

                                <%-- Modal personalizado para advertencia de archivos grandes --%>
                                    <div id="prescriptionFilesTooLargeModal" class="fixed inset-0 z-50 hidden">
                                        <div class="fixed inset-0 bg-black/50" onclick="closePrescriptionFilesModal()">
                                        </div>
                                        <div
                                            class="relative mx-auto mt-28 w-[92%] max-w-md rounded-2xl bg-white shadow-xl border border-border">
                                            <div class="p-6">
                                                <div class="flex gap-3">
                                                    <div
                                                        class="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-red-100">
                                                        <svg class="h-6 w-6 text-red-600" fill="none"
                                                            viewBox="0 0 24 24" stroke-width="1.5"
                                                            stroke="currentColor">
                                                            <path stroke-linecap="round" stroke-linejoin="round"
                                                                d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />
                                                        </svg>
                                                    </div>
                                                    <div class="flex-1">
                                                        <h3 class="text-lg font-semibold text-ink">
                                                            <spring:message code="upload.inline.title"
                                                                text="Files too large" />
                                                        </h3>
                                                        <p class="mt-1 text-sm text-muted">
                                                            <spring:message code="upload.inline.description"
                                                                text="The following files exceed the 5MB limit:" />
                                                        </p>
                                                        <ul id="prescriptionFilesTooLargeList"
                                                            class="mt-2 text-sm text-ink list-disc list-inside"></ul>
                                                    </div>
                                                </div>
                                                <div class="mt-6 flex gap-3">
                                                    <button type="button" onclick="clearPrescriptionFiles()"
                                                        class="inline-flex items-center px-3 py-2 text-sm font-medium text-ink bg-white border border-border rounded-lg hover:bg-soft focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary">
                                                        <spring:message code="upload.inline.clear"
                                                            text="Clear and select new files" />
                                                    </button>
                                                    <button type="button" onclick="closePrescriptionFilesModal()"
                                                        class="inline-flex items-center px-3 py-2 text-sm font-medium text-white bg-primary border border-transparent rounded-lg hover:bg-primaryLight focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary">
                                                        <spring:message code="upload.inline.close" text="Close" />
                                                    </button>
                                                </div>
                                            </div>
                                        </div>
                                    </div>

                                    <script>
                                        (function () {
                                            var input = document.getElementById('prescriptionFiles');
                                            var MAX = 5 * 1024 * 1024;
                                            var modalId = 'prescriptionFilesTooLargeModal';
                                            var ul = document.getElementById('prescriptionFilesTooLargeList');
                                            var i18nTooLarge = '<spring:message code="upload.inline.tooLarge"><spring:argument value="{0}"/><spring:argument value="{1}"/></spring:message>';

                                            window.openPrescriptionFilesModal = function () {
                                                document.getElementById(modalId).classList.remove('hidden');
                                            };

                                            window.closePrescriptionFilesModal = function () {
                                                document.getElementById(modalId).classList.add('hidden');
                                            };

                                            window.clearPrescriptionFiles = function () {
                                                input.value = '';
                                                ul.innerHTML = '';
                                                closePrescriptionFilesModal();
                                                input.click(); // Reabrir selector de archivos
                                            };

                                            function updateFileList(files) {
                                                ul.innerHTML = ''; // Limpiar lista previa
                                                files.forEach(function (f) {
                                                    var li = document.createElement('li');
                                                    var mb = (f.size / (1024 * 1024)).toFixed(1);
                                                    li.textContent = i18nTooLarge.replace('{0}', f.name).replace('{1}', mb);
                                                    ul.appendChild(li);
                                                });
                                            }

                                            function getOverLimitFiles(fileList) {
                                                var out = [];
                                                for (var i = 0; i < fileList.length; i++) {
                                                    if (fileList[i].size > MAX) out.push(fileList[i]);
                                                }
                                                return out;
                                            }

                                            input.addEventListener('change', function () {
                                                var tooLarge = getOverLimitFiles(this.files || []);
                                                if (tooLarge.length) {
                                                    updateFileList(tooLarge);
                                                    openPrescriptionFilesModal();
                                                }
                                            });

                                            var form = input.closest('form');
                                            if (form) {
                                                form.addEventListener('submit', function (e) {
                                                    var tooLarge = getOverLimitFiles(input.files || []);
                                                    if (tooLarge.length) {
                                                        e.preventDefault();
                                                        updateFileList(tooLarge);
                                                        openPrescriptionFilesModal();
                                                    }
                                                });
                                            }
                                        })();
                                    </script>
                            </div>

                            <div class="flex items-center justify-end gap-4 pt-6 border-t border-border">
                                <a href="${backUrl}"
                                    class="inline-flex items-center px-4 py-2 text-sm font-medium text-ink bg-white border border-border rounded-lg hover:bg-soft focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary">
                                    <c:out value="${i18nCancel}" />
                                </a>
                                <button type="submit"
                                    class="inline-flex items-center px-4 py-2 text-sm font-medium text-white bg-primary border border-transparent rounded-lg hover:bg-primaryLight focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-primary">
                                    <c:out value="${i18nSend}" />
                                </button>
                            </div>
                        </form:form>
                    </paw:appLayout>