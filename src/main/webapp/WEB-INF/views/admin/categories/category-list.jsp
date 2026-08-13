<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Categories</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<c:if test="${not empty sessionScope.errorMsg}">
    <div class="alert alert-danger alert-dismissible fade show mx-auto mt-3" style="max-width: 800px;">
            <c:out value="${sessionScope.errorMsg}"/>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
    <c:remove var="errorMsg" scope="session"/>
</c:if>

<div class="container my-5" style="max-width: 800px;">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <a href="categories">
            <h3 class="fw-bold text-primary mb-0"><i class="bi bi-tags me-2"></i>Categories Management</h3>
        </a>
        <a href="notes" class="btn btn-outline-secondary"><i class="bi bi-arrow-left me-1"></i>Back to Notes</a>
    </div>

    <div class="card shadow-sm border-0 mb-4">
        <div class="card-body p-4">
            <h5 class="fw-bold mb-3">${category != null ? 'Edit Category' : 'Add New Category'}</h5>
            <form action="categories" method="post" class="row g-3">
                <input type="hidden" name="id" value="<c:out value='${category.id}'/>">

                <div class="col-md-5">
                    <input type="text" name="name" class="form-control" placeholder="Category Name"
                           value="<c:out value='${category.name}'/>" required>
                </div>
                <div class="col-md-5">
                    <input type="text" name="description" class="form-control" placeholder="Description"
                           value="<c:out value='${category.description}'/>">
                </div>
                <div class="col-md-2">
                    <button type="submit" class="btn btn-success w-100">
                        <i class="bi bi-check-lg me-1"></i>Save
                    </button>
                </div>
            </form>
        </div>
    </div>

    <div class="card shadow-sm border-0">
        <div class="card-body p-4">
            <div class="table-responsive">
                <table class="table table-hover align-middle">
                    <thead class="table-secondary">
                    <tr>
                        <th style="width: 10%;">ID</th>
                        <th style="width: 30%;">Name</th>
                        <th>Description</th>
                        <th style="width: 20%;" class="text-center">Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="cat" items="${categories}">
                        <tr>
                            <td class="fw-bold text-secondary">${cat.id}</td>
                            <td class="fw-semibold"><c:out value="${cat.name}"/></td>
                            <td class="text-muted"><c:out value="${cat.description}"/></td>
                            <td class="text-center">
                                <a href="categories?action=edit&id=${cat.id}"
                                   class="btn btn-sm btn-outline-warning me-1" title="Edit">
                                    <i class="bi bi-pencil-square"></i>
                                </a>

                                <!-- Nút Mở Modal Xóa -->
                                <button type="button"
                                        class="btn btn-sm btn-outline-danger"
                                        data-bs-toggle="modal"
                                        data-bs-target="#deleteCategoryModal"
                                        data-cat-id="${cat.id}"
                                        data-cat-name="<c:out value='${cat.name}'/>"
                                        title="Delete">
                                    <i class="bi bi-trash"></i>
                                </button>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty categories}">
                        <tr>
                            <td colspan="4" class="text-center text-muted py-3">No categories found.</td>
                        </tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<div class="modal fade" id="deleteCategoryModal" tabindex="-1" aria-labelledby="deleteCategoryModalLabel"
     aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <div class="modal-header bg-danger text-white">
                <h5 class="modal-title fw-bold" id="deleteCategoryModalLabel">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i>Confirm Category Deletion
                </h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"
                        aria-label="Close"></button>
            </div>
            <div class="modal-body text-center p-4">
                <p class="mb-1 text-secondary">Are you sure you want to delete this category?</p>
                <h5 id="modalCatName" class="fw-bold text-dark my-2"></h5>
                <small class="text-danger fw-semibold">Note: Deleting a category may affect associated notes.</small>
            </div>
            <div class="modal-footer bg-light">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                <a id="confirmDeleteCatBtn" href="#" class="btn btn-danger px-4">Delete</a>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

<script>
    const deleteCategoryModal = document.getElementById('deleteCategoryModal');
    if (deleteCategoryModal) {
        deleteCategoryModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;

            const catId = button.getAttribute('data-cat-id');
            const catName = button.getAttribute('data-cat-name');

            deleteCategoryModal.querySelector('#modalCatName').textContent = '"' + catName + '"';
            deleteCategoryModal.querySelector('#confirmDeleteCatBtn').href = 'categories?action=delete&id=' + catId;
        });
    }
</script>

</body>
</html>