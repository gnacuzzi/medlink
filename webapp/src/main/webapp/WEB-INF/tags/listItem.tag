<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="price" required="true" %>
<%@ attribute name="date" required="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="card">
    <h2 class="card-title"><c:out value="${title}" /></h2>
    <div style="height: 5px"></div>
    <p class="card-price">Precio: $<span><c:out value="${price}" /></span></p>
    <div style="height: 10px"></div>
    <p class="card-date">Fecha de publicación: <span><c:out value="${date}"/></span></p>
</div>