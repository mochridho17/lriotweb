<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<div class="mt-4">
    <div class="card mb-4">
        <div class="card-header">
            <i class="fas fa-edit me-1"></i>
            <c:if test="${device.id == 0}">Tambah Device</c:if>
            <c:if test="${device.id != 0}">Edit Device</c:if>
        </div>
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/device" method="post">
                <input type="hidden" name="action" value="${device.id == 0 ? 'insert' : 'update'}">
                <c:if test="${device.id != 0}">
                    <input type="hidden" name="id" value="${device.id}">
                </c:if>

                <div class="mb-3">
                    <label for="name" class="form-label">Name</label>
                    <input type="text" class="form-control" id="name" name="name" 
                           value="${device.name}" maxlength="100">
                </div>
                
                 <div class="mb-3">
                    <label for="ip" class="form-label">IP</label>
                    <input type="text" class="form-control" id="ip" name="ip" 
                           value="${device.ip}" required maxlength="45">
                </div>
                
                <div class="mb-3">
                    <label for="port" class="form-label">Port</label>
                    <input type="text" class="form-control" id="port" name="port" 
                           value="${device.port}" required maxlength="5">
                </div>
                
                <div class="mb-3">
                    <select name="status" class="form-control">
                        <option value="ONLINE" ${device.status == 'ONLINE' ? 'selected' : ''}>ONLINE</option>
                        <option value="OFFLINE" ${device.status == 'OFFLINE' ? 'selected' : ''}>OFFLINE</option>
                    </select>
                </div>

                <button type="submit" class="btn btn-primary">Simpan</button>
                <a href="${pageContext.request.contextPath}/device" class="btn btn-secondary">Batal</a>
            </form>
        </div>
    </div>
</div>