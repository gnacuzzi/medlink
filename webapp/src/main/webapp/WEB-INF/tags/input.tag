<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c"  uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<%@ attribute name="name"        required="true"  %>
<%@ attribute name="label"       required="false" %>
<%@ attribute name="id"          required="false" %>
<%@ attribute name="value"       required="false" %>
<%@ attribute name="placeholder" required="false" %>
<%@ attribute name="type"        required="false" %> <%-- default: text --%>

<%@ attribute name="size"     required="false" %>  <%-- sm | md | lg --%>
<%@ attribute name="cssClass" required="false" %>

<%@ attribute name="disabled" required="false" type="java.lang.Boolean" %>
<%@ attribute name="readonly" required="false" type="java.lang.Boolean" %>
<%@ attribute name="required" required="false" type="java.lang.Boolean" %>

<%@ attribute name="pattern"   required="false" %>
<%@ attribute name="min"       required="false" %>
<%@ attribute name="max"       required="false" %>
<%@ attribute name="minlength" required="false" %>
<%@ attribute name="maxlength" required="false" %>
<%@ attribute name="step"      required="false" %>

<c:set var="inputType" value="${not empty type ? type : 'text'}" />
<c:set var="inputSize" value="${not empty size ? size : 'md'}" />
<c:set var="extraCls"  value="${not empty cssClass ? cssClass : ''}" />
<c:set var="isDisabled" value="${disabled ne null ? disabled : false}" />
<c:set var="isReadonly" value="${readonly ne null ? readonly : false}" />
<c:set var="isRequired" value="${required ne null ? required : false}" />

<c:set var="inputId" value="${not empty id ? id : fn:replace(name, ' ', '_')}" />

<c:set var="classes"
       value="form-control form-control-${inputSize} ${extraCls}" />


<div class="form-group">
    <c:if test="${not empty label}">
        <label for="${inputId}">
            <c:out value="${label}" />
            <c:if test="${isRequired}"><span class="required-indicator">*</span></c:if>
        </label>
    </c:if>

    <input
            id="${inputId}"
            name="${name}"
            type="${inputType}"
            class="${classes}"
            <c:if test="${not empty value}">value="<c:out value='${value}'/>"</c:if>
            <c:if test="${not empty placeholder}">placeholder="<c:out value='${placeholder}'/>"</c:if>
            <c:if test="${isDisabled}">disabled</c:if>
            <c:if test="${isReadonly}">readonly</c:if>
            <c:if test="${isRequired}">required</c:if>
            <c:if test="${not empty pattern}">pattern="${pattern}"</c:if>
            <c:if test="${not empty minlength}">minlength="${minlength}"</c:if>
            <c:if test="${not empty maxlength}">maxlength="${maxlength}"</c:if>
            <c:if test="${not empty min}">min="${min}"</c:if>
            <c:if test="${not empty max}">max="${max}"</c:if>
            <c:if test="${not empty step}">step="${step}"</c:if>
    />
</div>
