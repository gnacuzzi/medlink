<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>

<spring:message code="request.title" var="title"/>
<spring:message code="request.subtitle" var="subtitle"/>
<spring:message code="request.actions.submit" var="i18nSubmit"/>
<spring:message code="request.actions.cancel" var="i18nCancel"/>
<spring:message code="request.attachments.section" var="attachmentsSection"/>

<c:url value="/" var="postUrl"/>
<c:url value="/" var="backUrl"/>

<paw:appLayout
        pageTitle="${title}"
        pageSubtitle="${subtitle}"
        activeNav="studies"
        backHref="${backUrl}"
        metaRight=""
>
    <!-- IMPORTANTE: si luego agregás archivos, sumá enctype="multipart/form-data" -->
    <form:form modelAttribute="medicalRequestForm" action="${postUrl}" method="post" cssClass="w-full max-w-5xl mx-auto space-y-6">

        <!-- Patient Information -->
        <paw:sectionCard title="<spring:message code='request.patient.section' text='Patient Information'/>">
            <paw:formRow cols="2">
                <paw:formField label="<spring:message code='request.patient.name' text='Patient Name*'/>" forId="patientName">
                    <form:input path="patientFirstName" id="patientName" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="patientFirstName" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="<spring:message code='request.patient.name' text='Patient Name*'/>" forId="patientName">
                    <form:input path="patientLastName" id="patientName" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="patientLastName" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="<spring:message code='request.patient.id' text='Patient ID'/>" forId="patientId">
                    <form:input path="patientIdNumber" id="patientId" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="patientIdNumber" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>
<%--
                <paw:formField label="<spring:message code='request.patient.dob' text='Date of Birth*'/>" forId="dob">
                    <form:input path="dob" id="dob" type="date" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="dob" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>
--%>
                <paw:formField label="<spring:message code='request.patient.phone' text='Phone Number'/>" forId="phone">
                    <form:input path="patientMobile" id="phone" type="tel" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="patientMobile" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="<spring:message code='request.patient.email' text='Email Address'/>" forId="email">
                    <form:input path="patientEmail" id="email" type="email" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="patientEmail" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>
            </paw:formRow>
        </paw:sectionCard>

        <!-- Study Details -->
        <paw:sectionCard title="<spring:message code='request.study.section' text='Study Details'/>">
<%--
            <paw:formRow cols="2">
                <paw:formField label="<spring:message code='request.study.type' text='Study Type*'/>" forId="studyType">
                    <form:select path="studyType" id="studyType" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm">
                        <form:option value="" label="<spring:message code='select.placeholder' text='Select...'/>"/>
                        <form:option value="MRI" label="MRI"/>
                        <form:option value="CT" label="CT"/>
                        <form:option value="XRAY" label="X-Ray"/>
                        <form:option value="US" label="Ultrasound"/>
                    </form:select>
                    <form:errors path="studyType" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="<spring:message code='request.study.bodypart' text='Body Part/Region*'/>" forId="bodyPart">
                    <form:input path="bodyPart" id="bodyPart" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="bodyPart" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="<spring:message code='request.study.urgency' text='Urgency Level'/>" forId="urgency">
                    <form:select path="urgency" id="urgency" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm">
                        <form:option value=""  label="<spring:message code='select.placeholder' text='Select...'/>"/>
                        <form:option value="ROUTINE" label="Routine"/>
                        <form:option value="PRIORITY" label="Priority"/>
                        <form:option value="URGENT" label="Urgent"/>
                    </form:select>
                    <form:errors path="urgency" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="<spring:message code='request.study.preferreddate' text='Preferred Date'/>" forId="preferredDate">
                    <form:input path="preferredDate" id="preferredDate" type="date" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="preferredDate" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>
            </paw:formRow>

            <paw:formField label="<spring:message code='request.study.indication' text='Clinical Indication*'/>" forId="indication"
                           help="<spring:message code='request.study.indication.help' text='Describe the clinical reason for this study...'/>">
                <form:textarea path="indication" id="indication" rows="3" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                <form:errors path="indication" element="p" cssClass="text-xs text-red-600 mt-1"/>
            </paw:formField>

            <paw:formField label="<spring:message code='request.study.history' text='Relevant Clinical History'/>" forId="history">
                <form:textarea path="history" id="history" rows="3" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                <form:errors path="history" element="p" cssClass="text-xs text-red-600 mt-1"/>
            </paw:formField>
--%>
        </paw:sectionCard>

        <!-- Requesting Physician -->
        <paw:sectionCard title="<spring:message code='request.physician.section' text='Requesting Physician'/>">
            <paw:formRow cols="2">
                <paw:formField label="<spring:message code='request.physician.name' text='Doctor Name*'/>" forId="docName">
                    <form:input path="medicFirstName" id="docName" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="medicFirstName" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="<spring:message code='request.physician.name' text='Doctor Name*'/>" forId="docName">
                    <form:input path="medicLastName" id="docName" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="medicLastName" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="<spring:message code='request.physician.email' text='Email Address*'/>" forId="docEmail">
                    <form:input path="medicEmail" id="docEmail" type="email" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="medicEmail" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="<spring:message code='request.physician.email' text='Email Address*'/>" forId="docEmail">
                    <form:input path="medicMobile" id="docEmail" type="email" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="medicMobile" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="<spring:message code='request.physician.license' text='License Number*'/>" forId="license">
                    <form:input path="medicLicenseNumber" id="license" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="medicLicenseNumber" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="<spring:message code='request.physician.npi' text='NPI Number'/>" forId="npi">
                    <form:input path="medicIdNumber" id="npi" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="medicIdNumber" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>

                <paw:formField label="<spring:message code='request.physician.specialty' text='Specialty*'/>" forId="specialty">
                    <form:input path="medicSpecialty" id="specialty" cssClass="w-full bg-soft border border-border rounded-xl px-3 py-2.5 text-sm"/>
                    <form:errors path="medicSpecialty" element="p" cssClass="text-xs text-red-600 mt-1"/>
                </paw:formField>
            </paw:formRow>
        </paw:sectionCard>

        <paw:sectionCard title="${attachmentsSection}">
            <paw:uploadDropzonePrescription inputName="prescriptionFile"/>
        </paw:sectionCard>

        <!-- Actions -->
        <div class="flex items-center justify-end gap-3">
            <a href="${backUrl}"
               class="px-4 py-2 rounded-xl border border-border bg-white hover:bg-soft text-sm">${i18nCancel}</a>
            <button type="submit" class="px-4 py-2 rounded-xl bg-primary text-white text-sm hover:bg-primaryLight">
                    ${i18nSubmit}
            </button>
        </div>
    </form:form>
</paw:appLayout>


<%--
<h1>Nueva Solicitud Médica</h1>

<c:if test="${not empty error}">
    <p style="color: red;"><strong>Error:</strong> ${error}</p>
</c:if>

<c:if test="${not empty success}">
    <p style="color: green;"><strong>Éxito:</strong> ${success}</p>
    <c:if test="${not empty medicId and not empty patientId}">
        <p><small>Médico ID: ${medicId}, Paciente ID: ${patientId}</small></p>
    </c:if>
</c:if>

<c:url value="/medical-request/new" var="postPath"/>
<form:form modelAttribute="medicalRequestForm" action="${postPath}" method="post">

    <h2>Información del Médico</h2>
        <div>
            <form:label path="medicEmail">Mail: </form:label>
            <form:input type="text" path="medicEmail"/>
            <form:errors path="medicEmail" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="medicLicenseNumber">Número de licencia: </form:label>
            <form:input type="text" path="medicLicenseNumber"/>
            <form:errors path="medicLicenseNumber" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="medicSpecialty">Especialidad: </form:label>
            <form:input type="text" path="medicSpecialty"/>
            <form:errors path="medicSpecialty" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="medicIdNumber">DNI: </form:label>
            <form:input type="text" path="medicIdNumber"/>
            <form:errors path="medicIdNumber" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="medicFirstName">Nombre: </form:label>
            <form:input type="text" path="medicFirstName"/>
            <form:errors path="medicFirstName" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="medicLastName">Apellido: </form:label>
            <form:input type="text" path="medicLastName"/>
            <form:errors path="medicLastName" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="medicMobile">Celular: </form:label>
            <form:input type="text" path="medicMobile"/>
            <form:errors path="medicMobile" cssClass="formError" element="p"/>
        </div>

        <h2>Información del Paciente</h2>
        <div>
            <form:label path="patientIdNumber">DNI: </form:label>
            <form:input type="text" path="patientIdNumber"/>
            <form:errors path="patientIdNumber" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="patientFirstName">Nombre: </form:label>
            <form:input type="text" path="patientFirstName"/>
            <form:errors path="patientFirstName" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="patientLastName">Apellido: </form:label>
            <form:input type="text" path="patientLastName"/>
            <form:errors path="patientLastName" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="patientEmail">Mail: </form:label>
            <form:input type="text" path="patientEmail"/>
            <form:errors path="patientEmail" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="patientMobile">Celular: </form:label>
            <form:input type="text" path="patientMobile"/>
            <form:errors path="patientMobile" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="patientCoverageName">Covertura: </form:label>
            <form:input type="text" path="patientCoverageName"/>
            <form:errors path="patientCoverageName" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="patientCoveragePlan">Plan: </form:label>
            <form:input type="text" path="patientCoveragePlan"/>
            <form:errors path="patientCoveragePlan" cssClass="formError" element="p"/>
        </div>
        <div>
            <form:label path="patientAffiliateNumber">Número de afiliado: </form:label>
            <form:input type="text" path="patientAffiliateNumber"/>
            <form:errors path="patientAffiliateNumber" cssClass="formError" element="p"/>
        </div>

    <hr>
    <p>
        <button type="submit">Procesar Solicitud Médica</button>
        <a href="/">Cancelar</a>
    </p>
</form:form>
--%>