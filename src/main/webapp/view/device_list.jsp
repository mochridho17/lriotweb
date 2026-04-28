<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>



<div class="card mb-4">
    <div class="card-header">
        
        <a href="${pageContext.request.contextPath}/device?action=new" class="btn btn-success btn-sm">New</a>
        
    </div>
    <div class="card-body">
        
        <div class="table-responsive">
            <table class="table table-bordered" id="datatablesSimple" width="100%" cellspacing="0">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>IP</th>
                        <th>Port</th>
                        <th>Status</th>
                        <th>Created At</th>
                        <th>Updated At</th>
                        <th>Operations</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="item" items="${dataList}">
                        <tr>
                            <td>${item.id}</td>
                            <td>${item.name}</td>
                            <td>${item.ip}</td>
                            <td>${item.port}</td>
                            <td>${item.status}</td>
                            <td>${item.createdAt}</td>
                            <td>${item.updatedAt}</td>
                            <td>
                                <a href="${pageContext.request.contextPath}/device?action=edit&id=${item.id}" class="btn btn-warning btn-sm">Edit</a>
                                <a href="${pageContext.request.contextPath}/device?action=delete&id=${item.id}" class="btn btn-danger btn-sm" onclick="return confirm('Yakin hapus?')">Hapus</a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>