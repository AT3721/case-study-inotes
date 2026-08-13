<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Note's detail"/>
<%@ include file="/WEB-INF/fragments/header.jsp" %>

<div class="container my-5" style="max-width: 500px;">
    <div class="card shadow border-0">
        <div class="card-body p-4">

            <div class="d-flex justify-content-between align-items-center mb-3">
                <span class="badge bg-info text-dark">
                    <c:out value="${note.typeName != null ? note.typeName : 'Uncategorized'}"/>
                </span>
                <a href="notes" class="btn btn-sm btn-outline-secondary" title="Back to notes">
                    <i class="bi bi-arrow-left me-1"></i>Back
                </a>
            </div>

            <h3 class="fw-bold text-dark mb-3">
                <c:out value="${note.title}"/>
            </h3>

            <div class="mb-2 text-muted">
                <c:if test="${not empty dueTimeDisplay}">
                    Due: <c:out value='${dueTimeDisplay}'/>
                </c:if>
            </div>

            <div class="p-3 mb-4 rounded border"
                 style="background-color: #fffde7; border-color: #ffe082 !important; min-height: 120px; white-space: pre-wrap;">
                <c:out value="${note.content}"/></div>

            <div class="d-flex justify-content-between">
                <button type="button" class="btn btn-outline-danger px-4" data-bs-toggle="modal"
                        data-bs-target="#deleteModal">
                    <i class="bi bi-trash me-1"></i>Delete
                </button>
                <div>
                    <a href="notes?action=edit&id=${note.id}" class="btn btn-warning px-4 text-white">
                        <i class="bi bi-pencil me-1"></i>Update
                    </a>
                </div>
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
                <h5 class="fw-bold text-dark my-2">"<c:out value='${note.title}'/>"</h5>
                <small class="text-muted">This action cannot be undone.</small>
            </div>
            <div class="modal-footer bg-light">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                <a href="notes?action=delete&id=${note.id}" class="btn btn-danger px-4">Delete</a>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/fragments/footer.jsp" %>