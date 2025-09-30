<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
    <%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

                    <spring:message code="studyDetails.patient" var="patient" />

                    <spring:message code="exam.title.fallback" var="i18nExamTitle" text="Study details" />
                    <spring:message code="exam.subtitle.patient" var="i18nPatientLabel" text="Patient" />
                    <spring:message code="exam.status.completed" var="i18nCompleted" text="Completed" />
                    <spring:message code="exam.status.inprogress" var="i18nInProgress" text="In progress" />
                    <spring:message code="exam.files.title" var="i18nFilesTitle" text="Files" />
                    <spring:message code="exam.files.empty" var="i18nNoFiles"
                        text="There are no files for this study yet." />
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

                        <c:set var="patientFullName" value="${examObj.patient.firstName} ${examObj.patient.lastName}" />


                        <c:set var="patientIdVal" value="${empty examObj.patient.id ? '' : examObj.patient.id}" />


                        <c:choose>
                            <c:when test="${isPatient}">
                                <!-- If user is a patient, go back to their exams list -->
                                <c:url value="/exams" var="backUrl" />
                            </c:when>
                            <c:when test="${not empty patientIdVal}">
                                <!-- If user is a medic and patient ID exists, go back to patient details -->
                                <c:url value="/patients/${patientIdVal}" var="backUrl" />
                            </c:when>
                            <c:otherwise>
                                <!-- If user is a medic and no patient ID, go back to patients list -->
                                <c:url value="/patients" var="backUrl" />
                            </c:otherwise>
                        </c:choose>



                        <c:set var="nameParts" value="${fn:split(patientFullName, ' ')}" />
                        <c:set var="firstPart" value="${nameParts[0]}" />
                        <c:set var="lastPart" value="${nameParts[fn:length(nameParts)-1]}" />

                        <c:set var="avatarText"
                            value="${fn:substring(examObj.patient.firstName,0,1)}${fn:substring(examObj.patient.lastName,0,1)}" />



                        <c:set var="doctorName" value="${examObj.medic.firstName} ${examObj.medic.lastName}" />

                        <c:set var="descriptionText" value="${empty examObj.description ? '' : examObj.description}" />

                        <c:url value="/exams/upload-result/${examObj.id}" var="uploadUrl" />

                        <c:set var="showUploadButton" value="${isPatient and empty examObj.resultFiles}" />

                        <paw:appLayout pageTitle="${i18nExamTitle}" pageSubtitle="${patient} ${patientFullName}"
                            activeNav="${isPatient == true ? 'exams' : 'patients'}" avatarText="${avatarText}"
                            backHref="${backUrl}" lactionHref="${showUploadButton ? uploadUrl : ''}"
                            lactionText="${showUploadButton ? i18nUploadButton : ''}"
                            lactionType="${showUploadButton ? 'primary' : ''}">

                            <div class="w-full max-w-5xl mx-auto space-y-6">
                                <paw:studyOverview description="${descriptionText}" type="${type}"
                                    requestingdoctor="${doctorName}" />

                                <c:choose>
                                    <c:when test="${empty examObj.orderFiles}">
                                        <div class="text-center py-6 text-muted">
                                            <p class="text-sm">${i18nNoFiles}</p>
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
                                            <p class="text-sm">${i18nNoFiles}</p>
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
                                                    <paw:studyFileItem
                                                        fileName="${empty f.filename ? 'file' : f.filename}"
                                                        downloadHref="${dlUrl}" viewHref="${viewUrl}" />
                                                </c:forEach>
                                            </paw:studyFilesSection>
                                        </c:if>
                                    </c:otherwise>
                                </c:choose>

                                <paw:studyCommentSection observations="${examObj.resultResponse}" />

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
                            </div>

                        </paw:appLayout>