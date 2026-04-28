<%-- 
    Document   : index
    Created on : 25 Apr 2026, 10:55:29
    Author     : LRPC-00009
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // Tentukan halaman konten yang akan disisipkan ke dalam layout
    request.setAttribute("pageContent", "/view/dashboard.jsp");
%>
<jsp:forward page="/layout/layout.jsp" />
