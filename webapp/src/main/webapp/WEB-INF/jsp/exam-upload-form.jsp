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

            <div class="space-y-3">
                <input id="resultFiles" name="resultFiles" type="file" multiple
                       class="block w-full text-sm text-muted file:mr-3 file:rounded-lg file:border file:border-border file:bg-soft file:px-4 file:py-2.5 file:text-sm file:font-semibold hover:file:bg-chip"/>
                <p class="text-xs text-muted">${i18nSupported}</p>
                <form:errors path="resultFiles" element="p" cssClass="text-xs text-red-600 mt-1"/>
            </div>

            <button type="submit" class="px-4 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight">
                ${i18nSend}
            </button>
        </form:form>
    </div>

</paw:appLayout>