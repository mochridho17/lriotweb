<%-- 
    Document   : upload_excel
    Created on : 27 Apr 2026, 09:31:47
    Author     : LRPC-00009
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>



<div class="card mb-4">
    <div class="card-header">
        <i class="fas fa-file-excel me-1"></i>
        Upload File Excel
    </div>
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/import/excel" method="post" enctype="multipart/form-data">
            <div class="mb-3">
                <label for="excelFile" class="form-label">Pilih File Excel (.xls atau .xlsx)</label>
                <input type="file" class="form-control" id="excelFile" name="excelFile" accept=".xls,.xlsx" required>
                <div class="form-text">Pastikan kolom: Employee No. (A), Name (B), Dept. code (L), Group name (M). Data dimulai dari baris ke-3.</div>
            </div>
            <button type="submit" class="btn btn-primary">Upload & Import</button>
            <a href="${pageContext.request.contextPath}/employee" class="btn btn-secondary">Batal</a>
        </form>
    </div>
</div>

<c:if test="${not empty message}">
    <div class="alert alert-${messageType} alert-dismissible fade show" role="alert">
        ${message}
        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
    </div>
</c:if>
