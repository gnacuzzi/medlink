<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<spring:message code="studyUpload.upload" var="upload"/>
<spring:message code="studyUpload.upload.description" var="description"/>
<spring:message code="request.prescription.supported" var="i18nSupported"/>
<spring:message code="patientForm.actions.send" var="i18nSend"/>

<%--TODO: chequear studytype null--%>
<c:set var="studytype" value="${empty exam.type ? 'N/A' : exam.type}"/>
<c:set var="patientName" value="${exam.patient.firstName} ${exam.patient.lastName}"/>
<c:set var="doctorName" value="${empty exam.medic ? '-' : (exam.medic.firstName)} ${empty exam.medic ? '' : (exam.medic.lastName)}"/>

<%-- Set up avatar text --%>
<c:set var="avatarText" value="${fn:substring(exam.patient.firstName,0,1)}${fn:substring(exam.patient.lastName,0,1)}"/>

<%-- Back URL to exam detail --%>
<c:url value="/exams/${exam.id}" var="backUrl"/>

<paw:appLayout pageTitle="${upload}"
               pageSubtitle="${description}"
               activeNav="exams"
               avatarText="${avatarText}"
               backHref="${backUrl}">

    <div class="w-full max-w-5xl mx-auto space-y-6">
        <paw:uploadInfo
                patient="${patientName}"
                requestedBy="${doctorName}"
                studyType="${studytype}"/>

        <form:form modelAttribute="examResultForm" method="post" enctype="multipart/form-data"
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

            <div class="space-y-3">
                <input id="resultFiles" name="resultFiles" type="file" multiple accept=".pdf,.jpg,.jpeg,.png"
                       class="block w-full text-sm text-muted file:mr-3 file:rounded-lg file:border file:border-border file:bg-soft file:px-4 file:py-2.5 file:text-sm file:font-semibold hover:file:bg-chip"/>
                <p class="text-xs text-muted">${i18nSupported}</p>
                <form:errors path="resultFiles" element="p" cssClass="text-xs text-red-600 mt-1"/>

                <%-- Modal personalizado para advertencia de archivos grandes --%>
                <div id="resultFilesTooLargeModal" class="fixed inset-0 z-50 hidden">
                  <div class="fixed inset-0 bg-black/50" onclick="closeResultFilesModal()"></div>
                  <div class="relative mx-auto mt-28 w-[92%] max-w-md rounded-2xl bg-white shadow-xl border border-border">
                    <div class="p-6">
                      <div class="flex gap-3">
                        <div class="shrink-0 w-10 h-10 rounded-full bg-red-50 flex items-center justify-center">
                          <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" class="h-6 w-6 text-red-600" fill="none" stroke="currentColor" stroke-width="1.8">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M10 10l4 4m0-4l-4 4M12 21a9 9 0 110-18 9 9 0 010 18z"/>
                          </svg>
                        </div>
                        <div class="flex-1">
                          <h3 class="text-lg font-semibold"><spring:message code="upload.modal.title"/></h3>
                          <p class="mt-1 text-sm text-muted">
                            <spring:message code="upload.modal.body"/>
                          </p>
                          <div class="mt-3">
                            <p class="text-sm font-medium text-red-600"><spring:message code="upload.modal.listTitle"/></p>
                            <ul id="resultFilesTooLargeList" class="list-disc list-inside text-sm text-red-600 mt-1"></ul>
                          </div>
                        </div>
                      </div>
                      <div class="mt-6 flex justify-end">
                        <button type="button" onclick="clearResultFiles()" class="px-4 py-2 bg-primary text-white text-sm font-medium rounded-lg hover:bg-primary/90">
                          <spring:message code="upload.modal.change"/>
                        </button>
                      </div>
                    </div>
                  </div>
                </div>

                <script>
                  (function () {
                    var input = document.getElementById('resultFiles');
                    var MAX = 5 * 1024 * 1024;
                    var modalId = 'resultFilesTooLargeModal';
                    var ul = document.getElementById('resultFilesTooLargeList');
                    var i18nTooLarge = '<spring:message code="upload.inline.tooLarge"><spring:argument value="{0}"/><spring:argument value="{1}"/></spring:message>';
                    
                    window.openResultFilesModal = function() {
                      document.getElementById(modalId).classList.remove('hidden');
                    };
                    
                    window.closeResultFilesModal = function() {
                      document.getElementById(modalId).classList.add('hidden');
                    };
                    
                    window.clearResultFiles = function() {
                      input.value = '';
                      ul.innerHTML = '';
                      closeResultFilesModal();
                      input.click(); // Reabrir selector de archivos
                    };
                    
                    function updateFileList(files) {
                      ul.innerHTML = ''; // Limpiar lista previa
                      files.forEach(function(f) {
                        var li = document.createElement('li');
                        var mb = (f.size / (1024*1024)).toFixed(1);
                        li.textContent = i18nTooLarge.replace('{0}', f.name).replace('{1}', mb);
                        ul.appendChild(li);
                      });
                    }
                    
                    function getOverLimitFiles(fileList) {
                      var out = [];
                      for (var i=0; i<fileList.length; i++) {
                        if (fileList[i].size > MAX) out.push(fileList[i]);
                      }
                      return out;
                    }
                    
                    input.addEventListener('change', function() {
                      var tooLarge = getOverLimitFiles(this.files || []);
                      if (tooLarge.length) {
                        updateFileList(tooLarge);
                        openResultFilesModal();
                      }
                    });
                    
                    var form = input.closest('form');
                    if (form) {
                      form.addEventListener('submit', function(e) {
                        var tooLarge = getOverLimitFiles(input.files || []);
                        if (tooLarge.length) {
                          e.preventDefault();
                          updateFileList(tooLarge);
                          openResultFilesModal();
                        }
                      });
                    }
                  })();
                </script>
            </div>

            <button type="submit" class="px-4 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight">
                ${i18nSend}
            </button>
        </form:form>
    </div>

</paw:appLayout>