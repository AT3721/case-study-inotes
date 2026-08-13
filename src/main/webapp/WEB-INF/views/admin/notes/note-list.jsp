<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>All Notes</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<div class="container my-5" style="max-width: 1000px;">
    <div class="card shadow-sm border-0">
        <div class="card-body p-4">

            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <a href="notes"><h3 class="fw-bold mb-0 text-primary"><i class="bi bi-journal-text me-2"></i>All notes</h3></a>
                    <small class="text-muted">Signed in as <strong><c:out value="${sessionScope.user.username}"/></strong></small>
                </div>
                <div>
                    <a href="categories" class="btn btn-outline-primary me-2">
                        <i class="bi bi-tags me-1"></i> Categories
                    </a>
                    <a href="notes?action=create" class="btn btn-primary me-2">
                        <i class="bi bi-plus-lg me-1"></i> Add new
                    </a>
                    <a href="logout" class="btn btn-outline-secondary">Logout</a>
                </div>
            </div>


            <form action="notes" method="get" class="row g-2 mb-4">
                <div class="col-sm-4">
                    <select name="typeId" class="form-select">
                        <option value="0">Categories</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.id}" ${cat.id == selectedType ? 'selected' : ''}>
                                <c:out value="${cat.name}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-sm-6">
                    <input type="text" name="title" class="form-control" placeholder="Title"
                           value="<c:out value='${searchTitle}'/>">
                </div>
                <div class="col-sm-2">
                    <button type="submit" class="btn btn-outline-primary w-100"><i class="bi bi-search me-1"></i>Search
                    </button>
                </div>
            </form>

            <div class="table-responsive">
                <table class="table table-hover table-bordered align-middle">
                    <thead class="table-secondary">
                    <tr>
                        <th style="width: 8%;">ID</th>
                        <th>Title</th>
                        <th style="width: 22%;">Category</th>
                        <th style="width: 18%;">Due</th>
                        <th style="width: 20%;" class="text-center">Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="n" items="${notes}">
                        <tr>
                            <td class="fw-bold text-secondary">${n.id}</td>
                            <td>
                                <a href="notes?action=view&id=${n.id}"
                                   class="text-decoration-none fw-semibold text-dark">
                                    <c:out value="${n.title}"/>
                                </a>
                            </td>
                            <td>
                                <span class="badge bg-info text-dark">
                                    <c:out value="${n.typeName != null ? n.typeName : 'Uncategorized'}"/>
                                </span>
                            </td>
                            <td>
                                <c:out value="${n.dueTime}"/>
                            </td>
                            <td class="text-center">
                                <a href="notes?action=edit&id=${n.id}" class="btn btn-sm btn-outline-warning me-1"
                                   title="Update">
                                    <i class="bi bi-pencil-square"></i>
                                </a>

                                <button type="button"
                                        class="btn btn-sm btn-outline-danger"
                                        data-bs-toggle="modal"
                                        data-bs-target="#deleteModal"
                                        data-note-id="${n.id}"
                                        data-note-title="<c:out value='${n.title}'/>"
                                        title="Delete">
                                    <i class="bi bi-trash"></i>
                                </button>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty notes}">
                        <tr>
                            <td colspan="5" class="text-center text-muted py-3">No notes found.</td>
                        </tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<div class="modal fade" id="deleteModal" tabindex="-1" aria-labelledby="deleteModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <div class="modal-header bg-danger text-white">
                <h5 class="modal-title fw-bold" id="deleteModalLabel">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i>Confirm Deletion
                </h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
                        aria-label="Close"></button>
            </div>
            <div class="modal-body text-center p-4">
                <p class="mb-1 text-secondary">Are you sure you want to delete this note?</p>
                <h5 id="modalNoteTitle" class="fw-bold text-dark my-2"></h5>
                <small class="text-muted">This action cannot be undone.</small>
            </div>
            <div class="modal-footer bg-light">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                <a id="confirmDeleteBtn" href="#" class="btn btn-danger px-4">Delete</a>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
    const deleteModal = document.getElementById('deleteModal');
    if (deleteModal) {
        deleteModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            const noteId = button.getAttribute('data-note-id');
            const noteTitle = button.getAttribute('data-note-title');
            deleteModal.querySelector('#modalNoteTitle').textContent = '"' + noteTitle + '"';
            deleteModal.querySelector('#confirmDeleteBtn').href = 'notes?action=delete&id=' + noteId;
        });
    }
</script>

</body>
</html>