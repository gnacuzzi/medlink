<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn"  uri="http://java.sun.com/jsp/jstl/functions" %>

<%@ attribute name="kind"           required="false" %>  <%-- h1|h2|h3|h4|p|span|date|price (default p) --%>
<%@ attribute name="text"           required="false" %>  <%-- para h1..h4/p/span --%>
<%@ attribute name="className"      required="false" %>

<%@ attribute name="value"          required="false" %>  <%-- date/price: value --%>
<%@ attribute name="input"          required="false" %>
<%@ attribute name="output"         required="false" %>

<%@ attribute name="symbol"         required="false" %>  <%-- price: simbol (default "$") --%>
<%@ attribute name="fractionDigits" required="false" type="java.lang.Integer" %> <%-- price: decimals (default 0) --%>

<c:set var="k"        value="${empty kind ? 'p' : kind}"/>
<c:set var="classes"  value="${empty className ? '' : className}"/>

<c:choose>

  <c:when test="${k == 'h1'}">
    <h1 class="${classes}">
      <c:choose><c:when test="${not empty text}"><c:out value="${text}"/></c:when><c:otherwise><jsp:doBody/></c:otherwise></c:choose>
    </h1>
  </c:when>

  <c:when test="${k == 'h2'}">
    <h2 class="${classes}">
      <c:choose><c:when test="${not empty text}"><c:out value="${text}"/></c:when><c:otherwise><jsp:doBody/></c:otherwise></c:choose>
    </h2>
  </c:when>

  <c:when test="${k == 'h3'}">
    <h3 class="${classes}">
      <c:choose><c:when test="${not empty text}"><c:out value="${text}"/></c:when><c:otherwise><jsp:doBody/></c:otherwise></c:choose>
    </h3>
  </c:when>

  <c:when test="${k == 'h4'}">
    <h4 class="${classes}">
      <c:choose><c:when test="${not empty text}"><c:out value="${text}"/></c:when><c:otherwise><jsp:doBody/></c:otherwise></c:choose>
    </h4>
  </c:when>

  <c:when test="${k == 'span'}">
    <span class="${classes}">
      <c:choose><c:when test="${not empty text}"><c:out value="${text}"/></c:when><c:otherwise><jsp:doBody/></c:otherwise></c:choose>
    </span>
  </c:when>

  <c:when test="${k == 'p'}">
    <p class="${classes}">
      <c:choose><c:when test="${not empty text}"><c:out value="${text}"/></c:when><c:otherwise><jsp:doBody/></c:otherwise></c:choose>
    </p>
  </c:when>

  <c:when test="${k == 'date'}">
    <c:set var="outPat" value="${empty output ? 'dd/MM/yyyy' : output}" />
    <c:choose>
      <c:when test="${not empty input}">
        <fmt:parseDate value="${value}" pattern="${input}" var="__d"/>
        <fmt:formatDate value="${__d}" pattern="yyyy-MM-dd" var="__iso"/>
        <time datetime="${__iso}" class="${classes}">
          <fmt:formatDate value="${__d}" pattern="${outPat}"/>
        </time>
      </c:when>
      <c:otherwise>
        <!-- value ya es java.util.Date -->
        <fmt:formatDate value="${value}" pattern="yyyy-MM-dd" var="__iso"/>
        <time datetime="${__iso}" class="${classes}">
          <fmt:formatDate value="${value}" pattern="${outPat}"/>
        </time>
      </c:otherwise>
    </c:choose>
  </c:when>

  <c:when test="${k == 'price'}">
    <c:set var="sym" value="${empty symbol ? '$' : symbol}"/>

    <!-- Acepta: 1000 o 1.000 (enteros). Nada de decimales. -->
    <c:set var="__raw"   value="${value}"/>
    <c:set var="__clean" value="${fn:replace(fn:replace(__raw, '.', ''), ',', '')}"/>
    <fmt:parseNumber value="${__clean}" type="number" var="__amt"/>

    <span class="${classes} price">
      <c:out value="${sym}"/>
      <fmt:formatNumber value="${__amt}" type="number" minFractionDigits="0" maxFractionDigits="0"/>
    </span>
  </c:when>

  <c:otherwise>
    <p class="${classes}">
      <c:choose><c:when test="${not empty text}"><c:out value="${text}"/></c:when><c:otherwise><jsp:doBody/></c:otherwise></c:choose>
    </p>
  </c:otherwise>

</c:choose>
