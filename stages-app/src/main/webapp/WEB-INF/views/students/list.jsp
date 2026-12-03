<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Students · Stages</title><link rel="stylesheet" href="<c:url value='/css/style.css'/>?v=${initParam.assetVersion}"></head>
<body>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>
<section class="page-heading">
  <div><p class="eyebrow">PEOPLE</p><h1>Students</h1><p class="page-description"><c:choose><c:when test="${sessionScope.currentUser.role eq 'ADMIN'}">Manage student profiles and the programs they belong to.</c:when><c:otherwise>Read student profiles and program details.</c:otherwise></c:choose></p></div>
  <c:if test="${sessionScope.currentUser.role eq 'ADMIN'}"><a class="button button-primary" href="<c:url value='/app/students/new'/>"><span aria-hidden="true">+</span> Add student</a></c:if>
</section>
<section class="panel table-panel">
  <div class="table-caption"><div><h2>Student directory</h2><span><c:out value="${students.size()}"/> students</span></div></div>
  <div class="table-wrap"><table class="data-table">
    <thead><tr><th>STUDENT</th><th>EMAIL</th><th>PROGRAM</th><th>PHONE</th><c:if test="${sessionScope.currentUser.role eq 'ADMIN'}"><th></th><th></th></c:if></tr></thead>
    <tbody>
      <c:forEach var="s" items="${students}">
        <tr><td><span class="table-primary"><c:out value="${s.firstName} ${s.lastName}"/></span><span class="table-secondary">Student #<c:out value="${s.id}"/></span></td>
          <td><c:out value="${s.email}"/></td><td><span class="program-chip"><c:out value="${s.program}"/></span></td>
          <td><c:out value="${not empty s.phone ? s.phone : '—'}"/></td>
          <c:if test="${sessionScope.currentUser.role eq 'ADMIN'}"><td><a class="row-link" href="<c:url value='/app/students/edit/${s.id}'/>">Edit</a></td>
          <td><form method="post" action="<c:url value='/app/students'/>" class="row-action-form" onsubmit="return confirm('Delete this student? Students with internships or linked accounts cannot be deleted.');">
            <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${s.id}"><button type="submit" class="row-delete">Delete</button>
          </form></td></c:if></tr>
      </c:forEach>
      <c:if test="${empty students}"><tr><td colspan="${sessionScope.currentUser.role eq 'ADMIN' ? 6 : 4}"><div class="empty-state"><strong>No students yet</strong><span>Add a student profile to start creating internship agreements.</span><c:if test="${sessionScope.currentUser.role eq 'ADMIN'}"><a class="button button-primary" href="<c:url value='/app/students/new'/>">Add student</a></c:if></div></td></tr></c:if>
    </tbody>
  </table></div>
</section>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
