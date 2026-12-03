<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Companies · Stages</title><link rel="stylesheet" href="<c:url value='/css/style.css'/>?v=${initParam.assetVersion}"></head>
<body>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>
<section class="page-heading">
  <div><p class="eyebrow">PARTNER NETWORK</p><h1>Companies</h1><p class="page-description"><c:choose><c:when test="${sessionScope.currentUser.role eq 'ADMIN'}">Keep partner organizations and their contact details organized.</c:when><c:otherwise>View partner organizations and their contact details.</c:otherwise></c:choose></p></div>
  <c:if test="${sessionScope.currentUser.role eq 'ADMIN'}"><a class="button button-primary" href="<c:url value='/app/companies/new'/>"><span aria-hidden="true">+</span> Add company</a></c:if>
</section>
<section class="panel table-panel">
  <div class="table-caption"><div><h2>Company directory</h2><span><c:out value="${companies.size()}"/> companies</span></div></div>
  <div class="table-wrap"><table class="data-table">
    <thead><tr><th>COMPANY</th><th>REGISTRATION</th><th>ADDRESS</th><th>CONTACT</th><c:if test="${sessionScope.currentUser.role eq 'ADMIN'}"><th></th><th></th></c:if></tr></thead>
    <tbody>
      <c:forEach var="company" items="${companies}">
        <tr><td><span class="table-primary"><c:out value="${company.name}"/></span><span class="table-secondary">Partner #<c:out value="${company.id}"/></span></td>
          <td><c:out value="${not empty company.siret ? company.siret : '—'}"/></td>
          <td><c:out value="${not empty company.address ? company.address : '—'}"/></td>
          <td><c:out value="${not empty company.contactEmail ? company.contactEmail : (not empty company.contactPhone ? company.contactPhone : '—')}"/></td>
          <c:if test="${sessionScope.currentUser.role eq 'ADMIN'}"><td><a class="row-link" href="<c:url value='/app/companies/edit/${company.id}'/>">Edit</a></td>
          <td><form method="post" action="<c:url value='/app/companies'/>" class="row-action-form" onsubmit="return confirm('Delete this company? Companies with internships cannot be deleted.');">
            <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${company.id}"><button type="submit" class="row-delete">Delete</button>
          </form></td></c:if></tr>
      </c:forEach>
      <c:if test="${empty companies}"><tr><td colspan="${sessionScope.currentUser.role eq 'ADMIN' ? 6 : 4}"><div class="empty-state"><strong>No partner companies yet</strong><span>Add a company before creating an internship agreement.</span><c:if test="${sessionScope.currentUser.role eq 'ADMIN'}"><a class="button button-primary" href="<c:url value='/app/companies/new'/>">Add company</a></c:if></div></td></tr></c:if>
    </tbody>
  </table></div>
</section>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
