<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                    <%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

                        <spring:message code="studyDetails.patient" var="patient" />

                        <spring:message code="exam.title.fallback" var="i18nExamTitle" text="Study details" />
                        <spring:message code="exam.subtitle.patient" var="i18nPatientLabel" text="Patient" />
                        <spring:message code="exam.status.completed" var="i18nCompleted" text="Completed" />
                        <spring:message code="exam.status.inprogress" var="i18nInProgress" text="In progress" />
                        <spring:message code="exam.files.title" var="i18nFilesTitle" text="Files" />
                        <spring:message code="exam.files.empty" var="i18nNoFilesOrder"
                            text="There are no order files for this study yet." />
                        <spring:message code="exam.files.result.empty" var="i18nNoFilesResult"
                            text="There are no result files for this study yet." />
                        <spring:message code="exam.back" var="i18nBack" text="Back to patient" />
                        <spring:message code="exam.meta.filesCount" var="i18nFilesCount" text="files" />
                        <spring:message code="studyFileSection.order.title" var="i18nOrderTitle" text="files" />
                        <spring:message code="exam.addComment" var="i18nAddComment" text="Add Comment" />
                        <spring:message code="exam.comment.label" var="i18nCommentLabel" text="Comment" />
                        <spring:message code="exam.updateComment" var="i18nUpdateComment" text="Update Comment" />

                        <spring:message code="exam.upload.button" var="i18nUploadButton" text="Upload Study" />

                        <c:set var="examObj" value="${exam}" />

                        <%-- TODO: arreglar esto --%>
                            <c:set var="type" value="${examObj.type}" />

                            <c:set var="patientFullName"
                                value="${examObj.patient.firstName} ${examObj.patient.lastName}" />


                            <c:set var="patientIdVal" value="${empty examObj.patient.id ? '' : examObj.patient.id}" />

                            <c:set var="medicIdVal" value="${empty examObj.medic.id ? '' : examObj.medic.id}" />

                            <sec:authorize access="hasRole('MEDIC')" var="isMedicRole" />
                            <c:choose>
                                <c:when test="${isMedicRole}">
                                    <c:url value="/patients/${patientIdVal}" var="backUrl" />
                                </c:when>
                                <c:otherwise>
                                    <c:url value="/medics/${medicIdVal}" var="backUrl" />
                                </c:otherwise>
                            </c:choose>



                            <c:set var="nameParts" value="${fn:split(patientFullName, ' ')}" />
                            <c:set var="firstPart" value="${nameParts[0]}" />
                            <c:set var="lastPart" value="${nameParts[fn:length(nameParts)-1]}" />

                            <c:set var="avatarText"
                                value="${fn:substring(examObj.patient.firstName,0,1)}${fn:substring(examObj.patient.lastName,0,1)}" />



                            <c:set var="doctorName" value="${examObj.medic.firstName} ${examObj.medic.lastName}" />

                            <c:set var="descriptionText"
                                value="${empty examObj.description ? '' : examObj.description}" />

                            <c:set var="uploadUrl" value="/exams/upload-result/${examObj.id}" />

                            <sec:authorize access="hasRole('PATIENT')" var="isPatientRole" />
                            <sec:authorize access="hasRole('MEDIC')" var="isMedicRole" />
                            
                            <c:set var="showUploadButton" value="${isPatientRole and empty examObj.resultFiles}" />

                            <paw:appLayout pageTitle="${i18nExamTitle}" pageSubtitle="${patient} ${patientFullName}"
                                activeNav="${isPatientRole ? 'exams' : 'patients'}" avatarText="${avatarText}"
                                backHref="${backUrl}" lactionHref="${showUploadButton ? uploadUrl : ''}"
                                lactionText="${showUploadButton ? i18nUploadButton : ''}"
                                lactionType="${showUploadButton ? 'primary' : ''}" isPatient="${isPatientRole}">

                                <div class="w-full max-w-5xl mx-auto space-y-6">
                                    <paw:studyOverview 
                                        description="${descriptionText}" 
                                        type="${type}"
                                        requestingdoctor="${doctorName}" 
                                        examStatus="${examObj.status}"
                                        isPatient="${isPatientRole}" />

                                    <!-- Appointment Information (if exam was created from appointment) -->
                                    <c:if test="${not empty examObj.appointment}">
                                        <div class="bg-white rounded-xl border border-border shadow-sm p-6">
                                            <div class="flex items-center gap-3 mb-4">
                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-primary"
                                                    fill="none" viewBox="0 0 24 24" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                        stroke-width="2"
                                                        d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                                                </svg>
                                                <h3 class="font-semibold text-ink">
                                                    <spring:message code="exam.appointment.associated"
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
                                                            <paw:dateFormat date="${examObj.appointment.appointmentAt}"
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
                                                        <c:out value="${examObj.appointment.reason}" />
                                                    </p>
                                                </div>

                                                <c:if test="${not empty examObj.appointment.duration}">
                                                    <div>
                                                        <label
                                                            class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">
                                                            <spring:message code="appointment.duration"
                                                                text="Duration" />
                                                        </label>
                                                        <p class="text-sm text-ink">
                                                            <c:choose>
                                                                <c:when test="${examObj.appointment.duration.hour > 0}">
                                                                    ${examObj.appointment.duration.hour}
                                                                    <spring:message code="appointment.duration.hours"
                                                                        text="hours" />
                                                                    <c:if
                                                                        test="${examObj.appointment.duration.minute > 0}">
                                                                        ${examObj.appointment.duration.minute}
                                                                        <spring:message
                                                                            code="appointment.duration.minutes"
                                                                            text="minutes" />
                                                                    </c:if>
                                                                </c:when>
                                                                <c:otherwise>
                                                                    ${examObj.appointment.duration.minute}
                                                                    <spring:message code="appointment.duration.minutes"
                                                                        text="minutes" />
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </p>
                                                    </div>
                                                </c:if>

                                                <c:choose>
                                                    <c:when test="${isPatientRole or RoleId == examObj.medic.id}">
                                                        <div class="pt-2">
                                                            <c:url value="/appointments/${examObj.appointment.id}"
                                                                var="appointmentUrl" />
                                                            <a href="${appointmentUrl}"
                                                                class="inline-flex items-center gap-2 text-sm text-primary hover:text-primary-dark font-medium">
                                                                <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4"
                                                                    fill="none" viewBox="0 0 24 24"
                                                                    stroke="currentColor">
                                                                    <path stroke-linecap="round" stroke-linejoin="round"
                                                                        stroke-width="2"
                                                                        d="M10 6H6a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2v-4M14 4h6m0 0v6m0-6L10 14" />
                                                                </svg>
                                                                <spring:message code="exam.appointment.view.details"
                                                                    text="View appointment details" />
                                                            </a>
                                                        </div>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <div>
                                                            <label
                                                                class="block text-xs font-medium text-muted uppercase tracking-wide mb-1">
                                                                <spring:message code="exam.requested.by" />
                                                            </label>
                                                            <p class="text-sm text-ink">
                                                                ${examObj.medic.firstName} ${examObj.medic.lastName}
                                                            </p>
                                                        </div>

                                                    </c:otherwise>
                                                </c:choose>

                                            </div>
                                        </div>
                                    </c:if>

                                    <c:choose>
                                        <c:when test="${empty examObj.orderFiles}">
                                            <div class="text-center py-6 text-muted">
                                                <p class="text-sm">${i18nNoFilesOrder}</p>
                                            </div>
                                        </c:when>
                                        <c:otherwise>
                                            <c:if test="${not empty examObj.orderFiles}">
                                                <paw:studyFilesSection title="${i18nOrderTitle}">
                                                    <c:forEach items="${examObj.orderFiles}" var="f">
                                                        <c:url value="/files/${f.id}" var="viewUrl" />
                                                        <c:url value="/files/${f.id}" var="dlUrl">
                                                            <c:param name="download" value="true" />
                                                        </c:url>
                                                        <paw:studyFileItem
                                                            fileName="${empty f.filename ? 'file' : f.filename}"
                                                            downloadHref="${dlUrl}" viewHref="${viewUrl}" />
                                                    </c:forEach>
                                                </paw:studyFilesSection>
                                            </c:if>
                                        </c:otherwise>
                                    </c:choose>

                                    <c:choose>
                                        <c:when test="${empty examObj.resultFiles}">
                                            <div class="text-center py-6 text-muted">
                                                <p class="text-sm">${i18nNoFilesResult}</p>
                                            </div>
                                        </c:when>
                                        <c:otherwise>
                                            <c:if test="${not empty examObj.resultFiles}">
                                                <paw:studyFilesSection>
                                                    <c:forEach items="${examObj.resultFiles}" var="f">
                                                        <c:url value="/files/${f.id}" var="viewUrl" />
                                                        <c:url value="/files/${f.id}" var="dlUrl">
                                                            <c:param name="download" value="true" />
                                                        </c:url>
                                                        <c:url value="/exams/${examObj.id}/${f.id}" var="deleteUrl" />
                                                        <paw:studyFileItem
                                                            fileName="${empty f.filename ? 'file' : f.filename}"
                                                            downloadHref="${dlUrl}" viewHref="${viewUrl}"
                                                            deleteHref="${deleteUrl}" showDelete="${isPatientRole}" />
                                                    </c:forEach>
                                                </paw:studyFilesSection>
                                            </c:if>
                                        </c:otherwise>
                                    </c:choose>

                                    <c:if test="${not empty examObj.resultFiles}">
                                        <paw:studyCommentSection observations="${examObj.resultResponse}" />
                                    </c:if>

                                    <sec:authorize access="hasRole('MEDIC')" var="isMedicRole" />
                                    <c:if
                                        test="${isMedicRole and RoleId == examObj.medic.id and not empty examObj.resultFiles}">
                                        <div class="mt-6 pt-6 border-t border-gray-200">
                                            <div class="flex justify-end">
                                                <c:url value="/exams/add-comment/${examObj.id}" var="addCommentUrl" />
                                                <a href="${addCommentUrl}"
                                                    class="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md shadow-sm text-white bg-primary hover:bg-primaryLight focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500">
                                                    <c:choose>
                                                        <c:when test="${empty examObj.resultResponse}">
                                                            <c:out value="${i18nAddComment}" />
                                                        </c:when>
                                                        <c:otherwise>
                                                            <c:out value="${i18nUpdateComment}" />
                                                        </c:otherwise>
                                                    </c:choose>
                                                </a>
                                            </div>
                                        </div>
                                    </c:if>
                                </div>


                                <spring:message code="file.delete.confirm" var="i18nDeleteConfirm"
                                    text="Are you sure you want to delete this file? This action cannot be undone." />
                                <spring:message code="file.delete.button" var="i18nDeleteButton" text="Delete File" />
                                <paw:deleteFileModal deleteConfirm="${i18nDeleteConfirm}"
                                    deleteButton="${i18nDeleteButton}" examId="${examObj.id}" />
                            </paw:appLayout>