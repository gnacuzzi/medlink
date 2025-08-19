<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>

<html>
<head>
    <meta charset="UTF-8">
    <title>Grupo 9</title>
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/component.css'/>">
</head>
<body>
<fmt:setLocale value="es_AR"/>

<paw:text kind="h2" text="Hello ${user.username}!"/>
<paw:text kind="h4" text="Tu ID en la base de datos es ${user.id}!"/>
<paw:button text="Default tipo primario" />

<paw:button text="Primario"   variant="primary"/>
<paw:button text="Secundario" variant="secondary"/>
<paw:button text="Terciario"  variant="tertiary"/>

<paw:button text="Primario mediano" variant="primary" size="md"/>

<paw:text kind="h1" text="Título H1"/>
<paw:text kind="h2" text="Título H2"/>
<paw:text kind="h3" text="Título H3"/>
<paw:text kind="h4" text="Título H4"/>

<paw:text kind="p">Este es un párrafo con texto en <strong>negrita</strong>.</paw:text>
<paw:text kind="p">Este es un párrafo con <paw:text kind="span" className="muted" text="texto tenue"/>.</paw:text>

<paw:text kind="p">Fecha: <paw:text kind="date"  value="2024-12-03" input="yyyy-MM-dd" className="date"/></paw:text>
<paw:text kind="p">Precio: <paw:text kind="price" value="1.000" className="price"/></paw:text>

<paw:listItem title="Calculadora" price="1.000" date="2024-12-03"/>
</body>
</html>