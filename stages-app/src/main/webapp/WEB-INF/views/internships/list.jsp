<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Internships · Stages</title><link rel="stylesheet" href="<c:url value='/css/style.css'/>?v=${initParam.assetVersion}"></head>
<body>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>
<c:url var="exportUrl" value="/app/internships/export.csv">
  <c:if test="${not empty param.q}"><c:param name="q" value="${param.q}"/></c:if>
  <c:if test="${not empty param.program}"><c:param name="program" value="${param.program}"/></c:if>
  <c:if test="${not empty param.status}"><c:param name="status" value="${param.status}"/></c:if>
</c:url>
<section class="page-heading">
  <div><p class="eyebrow">AGREEMENTS</p><h1>Internships</h1><p class="page-description">Track submissions, review requests and follow every placement.</p></div>
  <div class="heading-actions"><a class="button button-quiet" href="<c:out value='${exportUrl}'/>">Export CSV</a><c:if test="${sessionScope.currentUser.role ne 'TEACHER'}"><a class="button button-primary" href="<c:url value='/app/internships/new'/>"><span aria-hidden="true">+</span> New internship</a></c:if></div>
</section>
<section class="panel filter-panel">
  <form method="get" action="<c:url value='/app/internships'/>" class="filter-form">
    <label class="search-field"><span>Search</span><input type="search" name="q" placeholder="Subject, student or company" value="<c:out value='${param.q}'/>"></label>
    <label><span>Program</span><input type="text" name="program" placeholder="Any program" value="<c:out value='${param.program}'/>"></label>
    <label><span>Status</span><select name="status"><option value="">All statuses</option>
      <c:forEach var="s" items="${statuses}"><option value="${s}" ${param.status eq s ? 'selected' : ''}><c:out value="${s}"/></option></c:forEach>
    </select></label>
    <div class="filter-actions"><button type="submit" class="button button-primary">Apply filters</button><a class="button button-quiet" href="<c:url value='/app/internships'/>">Reset</a></div>
  </form>
</section>
<section class="panel table-panel">
  <div class="table-caption"><div><h2><c:out value="${sessionScope.currentUser.role eq 'STUDENT' ? 'My internships' : 'All internships'}"/></h2><span><c:out value="${internships.size()}"/> results</span></div></div>
  <div class="table-wrap"><table class="data-table">
    <thead><tr><th>INTERNSHIP</th><th>STUDENT</th><th>COMPANY</th><th>PERIOD</th><th>STATUS</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="i" items="${internships}">
        <tr><td><a class="table-primary" href="<c:url value='/app/internships/${i.id}'/>"><c:out value="${i.subject}"/></a><span class="table-secondary">#<c:out value="${i.id}"/></span></td>
          <td><c:out value="${i.student.firstName} ${i.student.lastName}"/><span class="table-secondary"><c:out value="${i.student.program}"/></span></td>
          <td><c:out value="${i.company.name}"/></td><td><c:out value="${i.startDate}"/><span class="table-secondary">to <c:out value="${i.endDate}"/></span></td>
          <td><span class="status-badge status-${i.status}"><span></span><c:out value="${i.status}"/></span></td>
          <td><a class="row-link" href="<c:url value='/app/internships/${i.id}'/>">Details <span aria-hidden="true">→</span></a></td></tr>
      </c:forEach>
      <c:if test="${empty internships}"><tr><td colspan="6"><div class="empty-state"><span class="empty-icon" aria-hidden="true">I</span><strong>No internships match</strong><span>Try changing or clearing your filters<c:if test="${sessionScope.currentUser.role ne 'TEACHER'}">, or create a new agreement</c:if>.</span><div><a class="button button-quiet" href="<c:url value='/app/internships'/>">Clear filters</a><c:if test="${sessionScope.currentUser.role ne 'TEACHER'}"><a class="button button-primary" href="<c:url value='/app/internships/new'/>">New internship</a></c:if></div></div></td></tr></c:if>
    </tbody>
  </table></div>
</section>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
