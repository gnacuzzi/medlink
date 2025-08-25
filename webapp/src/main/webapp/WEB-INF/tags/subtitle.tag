<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<%@ attribute name="text"      required="false" %>
<%@ attribute name="className" required="false" %>

<t:text kind="subtitle" text="${text}" className="${className}">
  <jsp:doBody/>
</t:text>
