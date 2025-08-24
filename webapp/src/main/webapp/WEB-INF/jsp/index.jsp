<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>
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
