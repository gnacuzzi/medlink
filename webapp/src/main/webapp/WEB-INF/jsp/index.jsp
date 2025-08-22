<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
        <%@ taglib prefix="paw" tagdir="/WEB-INF/tags" %>

            <html>

            <head>
                <meta charset="UTF-8">
                <title>Grupo 9</title>
                <link rel="stylesheet" type="text/css" href="<c:url value='/css/component.css'/>">
                <link rel="stylesheet" type="text/css" href="<c:url value='/css/container.css'/>">
            </head>

            <body>
                <fmt:setLocale value="es_AR" />

                <div class="container">
                    <!-- Sección de bienvenida -->
                    <div class="section">
                        <paw:text kind="h2" text="Hello ${user.email}!" />
                        <paw:text kind="h4" text="Tu ID en la base de datos es ${user.id}!" />
                    </div>

                    <!-- Sección de botones -->
                    <div class="section">
                        <paw:text kind="h2" text="Botones" />
                        <div class="component-row">
                            <paw:button text="Default tipo primario" />
                            <paw:button text="Primario" variant="primary" />
                            <paw:button text="Secundario" variant="secondary" />
                            <paw:button text="Terciario" variant="tertiary" />
                            <paw:button text="Primario mediano" variant="primary" size="md" />
                        </div>
                    </div>

                    <!-- Sección de textos -->
                    <div class="section">
                        <paw:text kind="h2" text="Textos" />
                        <div class="component-row">
                            <paw:text kind="h1" text="Título H1" />
                            <paw:text kind="h2" text="Título H2" />
                            <paw:text kind="h3" text="Título H3" />
                            <paw:text kind="h4" text="Título H4" />
                        </div>
                        <paw:text kind="p">Este es un párrafo con texto en <strong>negrita</strong>.</paw:text>
                        <paw:text kind="p">Este es un párrafo con
                            <paw:text kind="span" className="muted" text="texto tenue" />.
                        </paw:text>
                    </div>

                    <!-- Sección de formatos especiales -->
                    <div class="section">
                        <paw:text kind="h2" text="Formatos Especiales" />
                        <paw:text kind="p">Fecha:
                            <paw:text kind="date" value="2024-12-03" input="yyyy-MM-dd" className="date" />
                        </paw:text>
                        <paw:text kind="p">Precio:
                            <paw:text kind="price" value="1.000" className="price" />
                        </paw:text>
                    </div>

                    <!-- Sección de Card -->
                    <div class="card-section">
                        <paw:text kind="h2" text="Card" />
                        <paw:listItem title="Calculadora" price="1.000" date="2024-12-03" />
                    </div>
                </div>
            </body>

            </html>