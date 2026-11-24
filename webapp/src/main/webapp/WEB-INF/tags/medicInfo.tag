<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>


<%@ attribute name="title"         required="false" %>
<%@ attribute name="name"           required="false" %>
<%@ attribute name="phone"         required="false" %>
<%@ attribute name="email"         required="false" %>
<%@ attribute name="specialty"       required="false" %>
<%@ attribute name="licensenumber"     required="false" %>
<%@ attribute name="locale"         required="false" %>
<%@ attribute name="editHref"     required="false" %>
<%@ attribute name="editText"     required="false" %>


<section class="rounded-2xl border border-border bg-soft shadow-sm">
    <div class="px-5 py-3 border-b border-border flex items-center justify-between">
        <div class="flex items-center gap-2">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-primary" fill="none" viewBox="0 0 24 24" stroke="currentColor" aria-hidden="true">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                      d="M12 12a5 5 0 100-10 5 5 0 000 10zm7 9a7 7 0 10-14 0h14z"/>
            </svg>
            <h3 class="text-base font-semibold text-ink">
                <spring:message code="medicinfo.title" text="Información del médico"/>
            </h3>
        </div>
        <c:if test="${not empty editHref and not empty editText}">
            <a href="<c:out value='${editHref}'/>" 
               class="flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium rounded-lg bg-primary text-white hover:bg-primaryLight transition-colors">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" aria-hidden="true">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" 
                          d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
                </svg>
                <c:out value="${editText}"/>
            </a>
        </c:if>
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
                <div class="text-muted text-sm"><spring:message code="medicinfo.field.locale" text="Idioma"/></div>
                <div class="text-ink font-semibold">
                    <c:choose>
                        <c:when test="${locale == 'es'}">
                            <spring:message code="form.field.locale.option.es" text="Español"/>
                        </c:when>
                        <c:when test="${locale == 'en'}">
                            <spring:message code="form.field.locale.option.en" text="English"/>
                        </c:when>
                        <c:otherwise>
                            <c:out value="${locale}"/>
                        </c:otherwise>
                    </c:choose>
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