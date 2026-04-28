<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<div class="mt-4">
    <div class="card mb-4">
        <div class="card-header">
            <i class="fas fa-edit me-1"></i>
            <c:if test="${factory.id == 0}">Tambah Factory</c:if>
            <c:if test="${factory.id != 0}">Edit Factory</c:if>
        </div>
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/factory" method="post">
                <input type="hidden" name="action" value="${factory.id == 0 ? 'insert' : 'update'}">
                <c:if test="${factory.id != 0}">
                    <input type="hidden" name="id" value="${factory.id}">
                </c:if>

                <div class="mb-3">
                    <label for="code" class="form-label">Code</label>
                    <input type="text" class="form-control" id="code" name="code" 
                           value="${factory.code}" required maxlength="10">
                </div>

                <div class="mb-3">
                    <label for="name" class="form-label">Name</label>
                    <input type="text" class="form-control" id="name" name="name" 
                           value="${factory.name}" maxlength="10">
                </div>

                <button type="submit" class="btn btn-primary">Simpan</button>
                <a href="${pageContext.request.contextPath}/factory" class="btn btn-secondary">Batal</a>
            </form>
        </div>
    </div>
</div>