<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<spring:message code="studyDetails.patient" var="patient"/>

<spring:message code="exam.title.fallback"            var="i18nExamTitle"        text="Study details"/>
<spring:message code="exam.subtitle.patient"          var="i18nPatientLabel"     text="Patient"/>
<spring:message code="exam.status.completed"          var="i18nCompleted"        text="Completed"/>
<spring:message code="exam.status.inprogress"         var="i18nInProgress"       text="In progress"/>
<spring:message code="exam.files.title"               var="i18nFilesTitle"       text="Files"/>
<spring:message code="exam.files.empty"               var="i18nNoFiles"          text="There are no files for this study yet."/>
<spring:message code="exam.back"                      var="i18nBack"             text="Back to patient"/>
<spring:message code="exam.meta.filesCount"           var="i18nFilesCount"       text="files"/>

<c:set var="examObj" value="${exam}"/>

<c:set var="pageTitle" value="${empty examObj.type ? (empty examObj.type ? i18nExamTitle : examObj.type) : examObj.type}"/>

<c:set var="patientFullName" value="${examObj.patient.firstName + ' ' + examObj.patient.lastName}"/>


<c:set var="patientIdVal"
       value="${empty examObj.patient.id
               ? (empty examObj.patient.id ? (empty examObj.patient.id ? '' : examObj.patient.id) : examObj.patient.id)
               : examObj.patient.id}"/>

<c:set var="avatarText"
       value="${empty patientFullName ? 'ST' : (fn:substring(patientFullName,0,1) + fn:substring(patientFullName, fn:indexOf(patientFullName,' ')+1, fn:indexOf(patientFullName,' ')+2))}"/>

<c:choose>
    <c:when test="${not empty patientIdVal}">
        <c:url value="/patients/${patientIdVal}" var="backUrl"/>
    </c:when>
    <c:otherwise>
        <c:url value="/patients" var="backUrl"/>
    </c:otherwise>
</c:choose>


<c:set var="doctorName" value="${examObj.medic.firstName + ' ' + examObj.medic.lastName}"/>
<c:set var="descriptionText" value="${empty examObj.description ? examObj.description : examObj.description}"/>


<paw:appLayout pageTitle="i18nExamTitle"
               pageSubtitle="${patient} ${patientFullName}"
               activeNav="patients"
               backHref="${backUrl}"
               avatarText="${avatarText}">

    <div class="w-full max-w-5xl mx-auto space-y-6">
        <paw:studyOverview description="${descriptionText}"
                           requestingdoctor="${doctorName}"/>

        <c:choose>
            <c:when test="${empty examObj.resultFiles}">
                <div class="text-center py-6 text-muted">
                    <p class="text-sm">${i18nNoFiles}</p>
                </div>
            </c:when>
            <c:otherwise>
                <%--
                <paw:studyFilesSection>
                    <c:forEach items="${examObj.resultFiles}" var="f">
                        <c:choose>
                            <c:when test="${not empty f.downloadUrl}">
                                <c:set var="dlUrl" value="${f.downloadUrl}"/>
                            </c:when>
                            <c:otherwise>
                                <c:url value="/exams/${e.id}/files/${f.id}" var="dlUrl"/>
                            </c:otherwise>
                        </c:choose>

                        <paw:studyFileItem
                                fileName="${empty f.fileName ? (empty f.name ? 'file' : f.name) : f.fileName}"
                                downloadHref="${dlUrl}"/>
                    </c:forEach>
                </paw:studyFilesSection>
                --%>
            </c:otherwise>
        </c:choose>
    </div>

</paw:appLayout>