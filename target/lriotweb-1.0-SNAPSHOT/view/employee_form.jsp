<%-- 
    Document   : employee_form
    Created on : 27 Apr 2026, 08:40:19
    Author     : LRPC-00009
--%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<div class="mt-4">
    <div class="card mb-4">
        <div class="card-header">
            <i class="fas fa-edit me-1"></i>
            <c:if test="${employee.id == 0}">Tambah Employee</c:if>
            <c:if test="${employee.id != 0}">Edit Employee</c:if>
        </div>
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/employee" method="post">
                <input type="hidden" name="action" value="${employee.id == 0 ? 'insert' : 'update'}">
                <c:if test="${employee.id != 0}">
                    <input type="hidden" name="id" value="${employee.id}">
                </c:if>

                <div class="mb-3">
                    <label for="employee_no" class="form-label">Employee No</label>
                    <input type="text" class="form-control" id="employee_no" name="employee_no" 
                           value="${employee.employeeNo}" required maxlength="6">
                </div>

                <div class="mb-3">
                    <label for="name" class="form-label">Name</label>
                    <input type="text" class="form-control" id="name" name="name" 
                           value="${employee.name}" maxlength="150">
                </div>
                
                <div class="mb-3">
                    <label for="dept_code" class="form-label">Dept Code</label>
                    <input type="text" class="form-control" id="dept_code" name="dept_code" 
                           value="${employee.deptCode}" maxlength="6">
                </div>
                
                <div class="mb-3">
                    <label for="group_name" class="form-label">Group Name</label>
                    <input type="text" class="form-control" id="group_name" name="group_name" 
                           value="${employee.groupName}" maxlength="150">
                </div>

                <button type="submit" class="btn btn-primary">Simpan</button>
                <a href="${pageContext.request.contextPath}/employee" class="btn btn-secondary">Batal</a>
            </form>
        </div>
    </div>
</div>
