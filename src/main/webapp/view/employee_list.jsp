<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<style>
    .dataTables_wrapper .dataTables_length {
        margin-bottom: 20px;
    }
</style>
<div class="card mb-4">
    <div class="card-header">
        <a href="${pageContext.request.contextPath}/employee?action=new" class="btn btn-success btn-sm">New</a>
        <a href="${pageContext.request.contextPath}/import/excel?action=form" class="btn btn-primary btn-sm">Import Excel</a>
        <button id="btnAdjustFactory" class="btn btn-warning btn-sm" data-bs-toggle="modal" data-bs-target="#factoryModal">Adjust Factory</button>

        <div class="float-end">
            <label>Filter Factory:</label>
            <select id="filterFactory" class="form-select form-select-sm d-inline-block w-auto">
                <option value="">Pilih Factory</option>
                <c:forEach var="fac" items="${factoryListAll}">
                    <option value="${fac.code}" ${param.factoryCode == fac.code ? 'selected' : ''}>${fac.code} - ${fac.name}</option>
                </c:forEach>
            </select>
        </div>
    </div>
        <c:if test="${not empty sessionScope.importMessage}">
            <div class="alert alert-${sessionScope.importMessageType} alert-dismissible fade show" role="alert">
                ${sessionScope.importMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
            <%
                session.removeAttribute("importMessage");
                session.removeAttribute("importMessageType");
            %>
        </c:if>
    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-bordered border-top" id="employeeTable" width="100%">
                <thead>
                    <tr>
                        <th><input type="checkbox" id="checkAll"></th>
                        <th>ID</th>
                        <th>NIK</th>
                        <th>Name</th>
                        <th>Dept Code</th>
                        <th>Group Name</th>
                        <th>Factory</th>
                        <th>Operations</th>
                    </tr>
                </thead>
                <tbody>
                    <!-- Data akan diisi oleh DataTables via AJAX -->
                </tbody>
            </table>
        </div>
    </div>
</div>

<!-- Modal Adjust Factory -->
<div class="modal fade" id="factoryModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title">Adjust Factory untuk Employee Terpilih</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
            <label>Pilih Factory Tujuan:</label>
            <select id="targetFactoryCode" class="form-select mb-3">
                <c:forEach var="fac" items="${factoryListAll}">
                    <option value="${fac.code}">${fac.name} (${fac.code})</option>
                </c:forEach>
            </select>
            <label>Employee yang akan di-adjust:</label>
            <div id="selectedEmployeesList" style="max-height: 200px; overflow-y: auto; border: 1px solid #ddd; padding: 8px; border-radius: 4px;">
                <!-- daftar NIK akan diisi via JavaScript -->
            </div>
        </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Batal</button>
                <button type="button" class="btn btn-primary" id="confirmAdjust">Simpan</button>
            </div>
        </div>
    </div>
</div>

<!-- CSS dan JS DataTables -->
<link rel="stylesheet" href="https://cdn.datatables.net/1.13.4/css/jquery.dataTables.min.css">
<script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
<script src="https://cdn.datatables.net/1.13.4/js/jquery.dataTables.min.js"></script>

<script>
// Buat object mapping dari factory code ke factory name
var factoryMap = {};
<c:forEach var="fac" items="${factoryListAll}">
    factoryMap['${fac.code}'] = '${fac.name}';
</c:forEach>
$(document).ready(function() {
    var table = $('#employeeTable').DataTable({
        processing: true,
        serverSide: true,
        ajax: {
            url: '${pageContext.request.contextPath}/employee',
            type: 'GET',
            data: function(d) {
                d.ajax = 'ajax';
                d.filterFactory = $('#filterFactory').val();
            }
        },
        columns: [
            { 
                data: null,
                orderable: false,
                render: function(data, type, row) {
                    return '<input type="checkbox" class="empCheckbox" value="' + row.id + '">';
                }
            },
            { data: "id" },
            { data: "employeeNo" },
            { data: "name" },
            { data: "deptCode" },
            { data: "groupName" },
            { 
                data: "factoryCode", 
                defaultContent: "",
                render: function(data, type, row) {
                    if (type === 'display' && data && factoryMap[data]) {
                        return data + ' - ' + factoryMap[data];
                    }
                    return data;
                }
            },
            { data: "actions", orderable: false }
        ],
        language: {
            processing: "Memuat data...",
            search: "Cari:",
            lengthMenu: " _MENU_ entries per page",
            info: "Showing _START_ to _END_ of _TOTAL_ entries",
            paginate: { first: "Awal", last: "Akhir", next: ">", previous: "<" }
        },
        pageLength: 25,
        order: [[1, 'asc']],
        drawCallback: function() {
            bindCheckboxEvents(); // pasang event setelah tabel di-redraw
            updateSelectedList(); // perbarui daftar terpilih
        }
    });
    
        function bindCheckboxEvents() {
        $('.empCheckbox').off('change').on('change', function() {
            updateSelectedList();
        });
    }

    function updateSelectedList() {
        var selected = [];
        $('.empCheckbox:checked').each(function() {
            var row = table.row($(this).closest('tr'));
            var data = row.data();
            if (data) {
                selected.push({ id: data.id, employeeNo: data.employeeNo });
            } else {
                // fallback: ambil dari value checkbox
                selected.push({ id: $(this).val(), employeeNo: $(this).val() });
            }
        });

        var html = '';
        if (selected.length === 0) {
            html = '<em>Tidak ada employee dipilih</em>';
        } else {
            html = '<ul style="margin-bottom: 0; padding-left: 20px;">';
            selected.forEach(function(emp) {
                html += '<li>' + emp.employeeNo + '</li>';
            });
            html += '</ul>';
        }
        $('#selectedEmployeesList').html(html);
        
        // simpan selected ids untuk digunakan saat konfirmasi
        window.selectedEmployeeIds = selected.map(function(emp) { return emp.id; });
    }

    // Saat tombol Adjust Factory ditekan, perbarui daftar dan cek apakah ada yang dipilih
    $('#btnAdjustFactory').on('click', function(e) {
        updateSelectedList();
        if (window.selectedEmployeeIds && window.selectedEmployeeIds.length === 0) {
            alert('Pilih minimal satu employee terlebih dahulu!');
            e.preventDefault(); // batalkan pembukaan modal
            return;
        }
        // jika ada, modal akan ditampilkan oleh data-bs-toggle="modal"
    });

    // Check all
    $('#checkAll').on('click', function() {
        $('.empCheckbox').prop('checked', this.checked);
        updateSelectedList();
    });

    // Filter change
    $('#filterFactory').on('change', function() {
        table.ajax.reload();
    });

    // Tombol konfirmasi adjust
    $('#confirmAdjust').on('click', function() {
        var selectedIds = window.selectedEmployeeIds;
        if (!selectedIds || selectedIds.length === 0) {
            alert('Pilih minimal satu employee');
            return;
        }
        var targetFactory = $('#targetFactoryCode').val();
        if (!targetFactory) {
            alert('Pilih factory tujuan');
            return;
        }
        fetch('${pageContext.request.contextPath}/adjust/factory', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: 'employeeIds=' + selectedIds.join(',') + '&factoryCode=' + targetFactory
        }).then(response => {
            if (!response.ok) throw new Error('HTTP ' + response.status);
            return response.json();
        }).then(data => {
            if (data.success) location.reload();
            else alert('Gagal: ' + data.message);
        }).catch(error => {
            console.error('Error:', error);
            alert('Terjadi kesalahan saat menghubungi server. Pastikan servlet sudah dibuat.');
        });
    });

    // Inisialisasi awal
    bindCheckboxEvents();
    updateSelectedList();
});
</script>