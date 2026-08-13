<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="${note != null ? 'Update note' : 'Add new note'}"/>
<%@ include file="/WEB-INF/fragments/header.jsp" %>

<div class="container my-5" style="max-width: 550px;">
    <div class="card shadow border-0">
        <div class="card-header bg-primary text-white py-3">
            <h4 class="card-title mb-0 text-center fw-bold">
                <i class="bi ${note != null ? 'bi-pencil-square' : 'bi-plus-circle'} me-2"></i>
                ${note != null ? 'Update note' : 'Add new note'}
            </h4>
        </div>
        <div class="card-body p-4">
            <c:if test="${not empty errorMsg}">
                <div class="alert alert-danger"><c:out value="${errorMsg}"/></div>
            </c:if>
            <form action="notes" method="post">
                <input type="hidden" name="id" value="<c:out value='${note.id}'/>">

                <div class="mb-3">
                    <label class="form-label fw-bold">Categories</label>
                    <select name="typeId" class="form-select" required>
                        <option value="" disabled ${note == null ? 'selected' : ''}>-- Select Category --</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.id}" ${note != null && note.typeId == cat.id ? 'selected' : ''}>
                                <c:out value="${cat.name}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-bold">Title</label>
                    <input type="text" name="title" class="form-control" placeholder="Title"
                           value="<c:out value='${note.title}'/>" required>
                </div>

                <div class="mb-4">
                    <label class="form-label fw-bold">Content</label>
                    <textarea name="content" class="form-control" rows="5" placeholder="Content"><c:out
                            value="${note.content}"/></textarea>
                </div>

                <div class="mb-3">
                    <label class="form-label fw-bold">Due time</label>
                    <input type="datetime-local" name="dueTime" class="form-control" value="<c:out value='${dueTimeValue}'/>">
                </div>

                <div class="d-flex justify-content-between">
                    <a href="notes" class="btn btn-outline-secondary px-4">
                        <i class="bi bi-arrow-left me-1"></i>Cancel
                    </a>
                    <button type="submit" class="btn btn-success px-4">
                        <i class="bi bi-check-circle me-1"></i>Save
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/fragments/footer.jsp" %>