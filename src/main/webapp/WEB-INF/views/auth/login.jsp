<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Login"/>
<%@ include file="/WEB-INF/fragments/header.jsp" %>

<div class="container my-5" style="max-width: 420px;">
    <div class="card shadow border-0">
        <div class="card-body p-4">
            <h4 class="mb-4 text-center fw-bold">Sign in</h4>
            <c:if test="${not empty error}">
                <div class="alert alert-danger"><c:out value="${error}"/></div>
            </c:if>
            <form action="login" method="post">
                <div class="mb-3">
                    <label class="form-label">Username</label>
                    <input type="text" name="username" class="form-control" required>
                </div>
                <div class="mb-3">
                    <label class="form-label">Password</label>
                    <input type="password" name="password" class="form-control" required>
                </div>
                <div class="d-flex justify-content-between align-items-center">
                    <a href="${pageContext.request.contextPath}/admin/notes" class="btn btn-outline-secondary">Back</a>
                    <div>
                        <a href="register" class="btn btn-outline-primary me-2">Register</a>
                        <button type="submit" class="btn btn-primary">Login</button>
                    </div>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/fragments/footer.jsp" %>