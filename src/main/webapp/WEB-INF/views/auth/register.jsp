<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Register"/>
<%@ include file="/WEB-INF/fragments/header.jsp" %>

<div class="container my-5" style="max-width: 520px;">
    <div class="card shadow border-0">
        <div class="card-body p-4">
            <h4 class="mb-4 text-center fw-bold">Create an account</h4>
            <c:if test="${not empty error}">
                <div class="alert alert-danger"><c:out value="${error}"/></div>
            </c:if>
            <form action="register" method="post">
                <div class="mb-3">
                    <label class="form-label">Username</label>
                    <input type="text" name="username" class="form-control" required
                           value="<c:out value='${param.username}'/>">
                </div>
                <div class="mb-3">
                    <label class="form-label">Password</label>
                    <input type="password" name="password" class="form-control" required>
                </div>
                <div class="mb-3">
                    <label class="form-label">Confirm Password</label>
                    <input type="password" name="confirm" class="form-control" required>
                </div>
                <div class="d-flex justify-content-between align-items-center">
                    <a href="login" class="btn btn-outline-secondary">Back to login</a>
                    <button type="submit" class="btn btn-success">Register</button>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/fragments/footer.jsp" %>