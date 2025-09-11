<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>


<%@ attribute name="title"         required="false" %>
<%@ attribute name="name"           required="false" %>
<%@ attribute name="phone"         required="false" %>
<%@ attribute name="email"         required="false" %>
<%@ attribute name="specialty"       required="false" %>
<%@ attribute name="licensenumber"     required="false" %>


<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <div class="px-5 py-3 border-b border-border flex items-center gap-2">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-primary" fill="none" viewBox="0 0 24 24" stroke="currentColor" aria-hidden="true">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                  d="M12 12a5 5 0 100-10 5 5 0 000 10zm7 9a7 7 0 10-14 0h14z"/>
        </svg>
        <h3 class="text-base font-semibold text-ink">
            <spring:message code="medicinfo.title" text="Información del médico"/>
        </h3>
    </div>

    <div class="p-6 grid grid-cols-1 md:grid-cols-2 gap-x-12 gap-y-6">

        <div class="space-y-6">
            <div>
                <div class="text-muted text-sm"><spring:message code="medicinfo.field.name" text="Nombre"/></div>
                <div class="text-ink font-semibold">
                    <c:out value="${name}"/>
                </div>
            </div>

            <div>
                <div class="text-muted text-sm"><spring:message code="medicinfo.field.email" text="Correo electrónico"/></div>
                <div class="text-ink font-semibold break-all">
                    <c:out value="${email}"/>
                </div>
            </div>

            <div>
                <div class="text-muted text-sm"><spring:message code="medicinfo.field.specialty" text="Especialidad"/></div>
                <div class="text-ink font-semibold">
                    <c:out value="${specialty}"/>
                </div>
            </div>
        </div>

        <div class="space-y-6">
            <div>
                <div class="text-muted text-sm"></div>
                <div class="text-ink font-semibold">
                </div>
            </div>

            <div>
                <div class="text-muted text-sm"><spring:message code="medicinfo.field.phone" text="Teléfono"/></div>
                <div class="text-ink font-semibold">
                    <c:out value="${phone}"/>
                </div>
            </div>

            <div>
                <div class="text-muted text-sm"><spring:message code="medicinfo.field.licensenumber" text="Plan"/></div>
                <div class="text-ink font-semibold">
                    <c:out value="${licensenumber}"/>
                </div>
            </div>
        </div>

    </div>
</section>