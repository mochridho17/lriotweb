<%-- 
    Document   : sidebar
    Created on : 25 Apr 2026, 14:59:14
    Author     : LRPC-00009
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div id="layoutSidenav_nav">
    <nav class="sb-sidenav accordion sb-sidenav-dark" id="sidenavAccordion">
        <div class="sb-sidenav-menu">
            <div class="nav">
<!--                <div class="sb-sidenav-menu-heading">Core</div>-->
                <a class="nav-link" href="${pageContext.request.contextPath}/">
                    <div class="sb-nav-link-icon"><i class="fas fa-tachometer-alt"></i></div>
                    Dashboard
                </a>
                <!--<div class="sb-sidenav-menu-heading">Factory</div>-->
                <a class="nav-link" href="${pageContext.request.contextPath}/factory">
                    <div class="sb-nav-link-icon"><i class="fas fa-table"></i></div>
                    Factory
                </a>
                <a class="nav-link" href="${pageContext.request.contextPath}/employee">
                    <div class="sb-nav-link-icon"><i class="fas fa-user"></i></div>
                    Employee
                </a>
                <a class="nav-link" href="${pageContext.request.contextPath}/device">
                    <div class="sb-nav-link-icon"><i class="fas fa-desktop"></i></div>
                    Device
                </a>
            </div>
        </div>
        <div class="sb-sidenav-footer">
            <div class="small">Logged in as:</div>
            User Demo
        </div>
    </nav>
</div>