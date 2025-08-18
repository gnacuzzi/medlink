<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ attribute name="text" required="true" %>
<%@ attribute name="variant" required="false" %>
<%@ attribute name="size" required="false" %>
<%@ attribute name="cssClass" required="false" %>
<%@ attribute name="disabled" required="false" type="java.lang.Boolean" %>

<c:set var="v" value="${empty variant ? 'primary' : variant}" />
<c:choose>
    <c:when test="${v eq 'secondary'}"><c:set var="defaultSize" value="md"/></c:when>
    <c:when test="${v eq 'tertiary'}"><c:set var="defaultSize" value="sm"/></c:when>
    <c:otherwise><c:set var="defaultSize" value="lg"/></c:otherwise>
</c:choose>

<c:set var="btnSize" value="${empty size ? defaultSize : size}" />
<c:set var="btnCssClass" value="${empty cssClass ? '' : cssClass}" />
<c:set var="btnDisabled" value="${disabled ne null ? disabled : false}" />
<c:set var="classes" value="btn btn-${btnSize} btn--${v} ${btnCssClass}" />

<button type="button"
        class="${classes}"
        <c:if test="${btnDisabled}">disabled</c:if>>
    <c:out value="${text}" />
</button>

