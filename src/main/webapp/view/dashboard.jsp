<%-- 
    Document   : dashboard
    Created on : 25 Apr 2026, 15:08:52
    Author     : LRPC-00009
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<h1 class="mt-4">Dashboard</h1>
<ol class="breadcrumb mb-4">
    <li class="breadcrumb-item active">Dashboard</li>
</ol>
<div class="row">
    <div class="col-xl-3 col-md-6">
        <div class="card bg-primary text-white mb-4">
            <div class="card-body">Total Factory</div>
            <div class="card-footer d-flex align-items-center justify-content-between">
                <a class="small text-white stretched-link" href="${pageContext.request.contextPath}/factory">View Details</a>
                <div class="small text-white"><i class="fas fa-angle-right"></i></div>
            </div>
        </div>
    </div>
    <!-- tambahkan card lainnya sesuai keinginan -->
</div>
