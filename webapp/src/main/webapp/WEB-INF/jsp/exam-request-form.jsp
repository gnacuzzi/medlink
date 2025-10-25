<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
  <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
      <%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
        <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

          <spring:message code="request.title" var="i18nTitle" />
          <spring:message code="request.subtitle" var="i18nSubtitle" />
          <spring:message code="select.placeholder" var="i18nSelect" />

          <spring:message code="request.study.section" var="i18nStudyDetails" />
          <spring:message code="request.physician.name" var="i18nPhysicianName" />

          <spring:message code="request.study.type" var="i18nStudyType" />
          <spring:message code="request.study.indication" var="i18nIndication" />
          <spring:message code="request.study.indication.help" var="i18nIndicationHelp" />

          <spring:message code="request.attachments.section" var="i18nAttachments" />
          <spring:message code="request.prescription.supported" var="i18nSupported" />
          <spring:message code="request.upload.browse" var="i18nBrowse" />
          <spring:message code="request.upload.none" var="i18nNone" />
          <spring:message code="request.upload.count" var="i18nCount" />

          <spring:message code="patientForm.actions.send" var="i18nSend" />
          <spring:message code="patientForm.actions.cancel" var="i18nCancel" />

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
            <form:form modelAttribute="examForm" method="post" enctype="multipart/form-data"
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
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-primary" fill="none" viewBox="0 0 24 24"
                      stroke="currentColor">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                        d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                    </svg>
                    <h3 class="font-semibold text-ink">
                      <spring:message code="prescriptionForm.appointment.associated" text="Associated Appointment" />
                    </h3>
                  </div>

                  <div class="space-y-3">
                    <div>
                      <label class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">
                        <spring:message code="appointment.date" text="Date" />
                      </label>
                      <p class="text-sm text-ink">
                        <c:set var="appointmentDateFormatted">
                          <paw:dateFormat date="${appointment.appointmentAt}" type="datetime-long" />
                        </c:set>
                        <c:out value="${appointmentDateFormatted}" />
                      </p>
                    </div>

                    <div>
                      <label class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">
                        <spring:message code="appointment.reason" text="Reason" />
                      </label>
                      <p class="text-sm text-ink">
                        <c:out value="${appointment.reason}" />
                      </p>
                    </div>
                  </div>
                </div>
              </c:if>

              <paw:sectionCard title="${i18nStudyDetails}">
                <div class="space-y-6">
                  <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                    <form:hidden path="medicId" />

                    <paw:formField label="${i18nStudyType}" forId="type">
                      <form:input path="type" id="type"
                        cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm" />
                      <form:errors path="type" element="p" cssClass="text-xs text-red-600 mt-1" />
                    </paw:formField>
                  </div>

                  <paw:formField label="${i18nIndication}" forId="description">
                    <form:textarea path="description" id="description" rows="4"
                      cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm" />
                    <p class="text-xs text-muted mt-1">${i18nIndicationHelp}</p>
                    <form:errors path="description" element="p" cssClass="text-xs text-red-600 mt-1" />
                  </paw:formField>
                </div>
              </paw:sectionCard>

              <div class="space-y-3">
                <input id="orderFiles" name="orderFiles" type="file" multiple accept=".pdf,.jpg,.jpeg,.png"
                  class="block w-full text-sm text-muted file:mr-3 file:rounded-lg file:border file:border-border file:bg-soft file:px-4 file:py-2.5 file:text-sm file:font-semibold hover:file:bg-chip" />
                <p class="text-xs text-muted">${i18nSupported}</p>
                <form:errors path="orderFiles" element="p" cssClass="text-xs text-red-600 mt-1" />

                <%-- Modal personalizado para advertencia de archivos grandes --%>
                  <div id="orderFilesTooLargeModal" class="fixed inset-0 z-50 hidden">
                    <div class="fixed inset-0 bg-black/50" onclick="closeOrderFilesModal()"></div>
                    <div
                      class="relative mx-auto mt-28 w-[92%] max-w-md rounded-2xl bg-white shadow-xl border border-border">
                      <div class="p-6">
                        <div class="flex gap-3">
                          <div class="shrink-0 w-10 h-10 rounded-full bg-red-50 flex items-center justify-center">
                            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" class="h-6 w-6 text-red-600"
                              fill="none" stroke="currentColor" stroke-width="1.8">
                              <path stroke-linecap="round" stroke-linejoin="round"
                                d="M10 10l4 4m0-4l-4 4M12 21a9 9 0 110-18 9 9 0 010 18z" />
                            </svg>
                          </div>
                          <div class="flex-1">
                            <h3 class="text-lg font-semibold">
                              <spring:message code="upload.modal.title" />
                            </h3>
                            <p class="mt-1 text-sm text-muted">
                              <spring:message code="upload.modal.body" />
                            </p>
                            <div class="mt-3">
                              <p class="text-sm font-medium text-red-600">
                                <spring:message code="upload.modal.listTitle" />
                              </p>
                              <ul id="orderFilesTooLargeList" class="list-disc list-inside text-sm text-red-600 mt-1">
                              </ul>
                            </div>
                          </div>
                        </div>
                        <div class="mt-6 flex justify-end">
                          <button type="button" onclick="clearOrderFiles()"
                            class="px-4 py-2 bg-primary text-white text-sm font-medium rounded-lg hover:bg-primary/90">
                            <spring:message code="upload.modal.change" />
                          </button>
                        </div>
                      </div>
                    </div>
                  </div>

                  <script>
                    (function () {
                      var input = document.getElementById('orderFiles');
                      var MAX = 5 * 1024 * 1024;
                      var modalId = 'orderFilesTooLargeModal';
                      var ul = document.getElementById('orderFilesTooLargeList');
                      var i18nTooLarge = '<spring:message code="upload.inline.tooLarge"><spring:argument value="{0}"/><spring:argument value="{1}"/></spring:message>';

                      window.openOrderFilesModal = function () {
                        document.getElementById(modalId).classList.remove('hidden');
                      };

                      window.closeOrderFilesModal = function () {
                        document.getElementById(modalId).classList.add('hidden');
                      };

                      window.clearOrderFiles = function () {
                        input.value = '';
                        ul.innerHTML = '';
                        closeOrderFilesModal();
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
                          openOrderFilesModal();
                        }
                      });

                      var form = input.closest('form');
                      if (form) {
                        form.addEventListener('submit', function (e) {
                          var tooLarge = getOverLimitFiles(input.files || []);
                          if (tooLarge.length) {
                            e.preventDefault();
                            updateFileList(tooLarge);
                            openOrderFilesModal();
                          }
                        });
                      }
                    })();
                  </script>
              </div>

              <div class="flex items-center justify-end gap-3">
                <a href="${backUrl}" class="px-4 py-2 rounded-xl border border-border bg-white hover:bg-soft text-sm">
                  ${i18nCancel}
                </a>
                <button type="submit" class="px-4 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight">
                  ${i18nSend}
                </button>
              </div>
            </form:form>
          </paw:appLayout>