<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
<%-- MAIN PAGE FOR PATIENTS MANAGEMENT --%>
<%--
<paw:appLayout pageTitle="Patients" activeNav="patients" pageSubTitle="Manage your patients records">

    <!-- OJO CON ESTE INPUT ES SOLO PARA VER PERO HAY QUE HACERLO SEGURO -->
    <div class="mb-6 relative w-full max-w-xl">
        <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
            <svg xmlns="http://www.w3.org/2000/svg"
                 class="h-5 w-5 text-muted"
                 fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                      d="M21 21l-4.35-4.35m0 0A7.5 7.5 0 104.5 4.5a7.5 7.5 0 0012.15 12.15z"/>
            </svg>
        </div>
        <input type="search" placeholder="Search patients..."
               class="w-full bg-soft border border-border rounded-xl pl-10 pr-4 py-2.5 text-sm
                placeholder:text-muted focus:outline-none focus:border-primary focus:ring-4 focus:ring-primary/20"/>
    </div>


    <div class="space-y-4">
        <paw:patientCard
                id="1" name="Sarah Johnson" age="34"
                email="sarah.johnson@email.com"
                lastVisit="2024-01-15"
                condition="Hypertension"
                studies="3"/>

        <paw:patientCard
                id="2" name="Michael Chen" age="45"
                email="michael.chen@email.com"
                lastVisit="2024-01-12"
                condition="Diabetes Type 2"
                studies="1"/>
    </div>

</paw:appLayout>
--%>
<%-- PATIENT DETAILS PAGE --%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>

<paw:appLayout
        pageTitle="Sarah Johnson"
        pageSubtitle="Patient ID: 000001"
        activeNav="patients"
        backHref="<c:url value='/patients'/>"
        avatarText="SJ"
        metaRight="3 total studies"
        actionHref="<c:url value='/studies/new?patient=000001'/>"
        actionText="Request New Study">

    <div class="w-full max-w-5xl mx-auto space-y-6">
        <paw:patientInfo
                age="34"
                phone="+1 (555) 123-4567"
                email="sarah.johnson@email.com"
                address="123 Main St, City, State"
                lastVisit="2024-01-15" />

        <paw:studiesSection>
            <paw:studyCard
                    title="Cardiac MRI"
                    status="Completed"
                    date="2024-01-15"
                    doctor="Dr. Smith"
                    studyType="MRI"
                    results="Normal findings"
                    viewHref="<c:url value='/studies/1001'/>" />

            <paw:studyCard
                    title="Blood Pressure Monitoring"
                    status="In Progress"
                    date="2024-01-10"
                    doctor="Dr. Johnson"
                    studyType="Monitoring"
                    results="Pending"
                    viewHref="<c:url value='/studies/1002'/>" />

            <paw:studyCard
                    title="ECG Study"
                    status="Completed"
                    date="2024-01-05"
                    doctor="Dr. Smith"
                    studyType="ECG"
                    results="Mild irregularities noted"
                    viewHref="<c:url value='/studies/1003'/>" />
        </paw:studiesSection>
    </div>
</paw:appLayout>
