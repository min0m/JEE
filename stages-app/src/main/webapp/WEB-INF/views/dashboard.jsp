<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Overview · Stages</title>
  <link rel="stylesheet" href="<c:url value='/css/style.css'/>?v=${initParam.assetVersion}">
</head>
<body>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>
<section class="page-heading">
  <div><p class="eyebrow">OVERVIEW</p><h1><c:choose><c:when test="${sessionScope.currentUser.role eq 'STUDENT'}">Your internship workspace</c:when><c:otherwise>Internship overview</c:otherwise></c:choose></h1>
    <p class="page-description"><c:choose><c:when test="${sessionScope.currentUser.role eq 'STUDENT'}">Track your submissions and follow each placement through review.</c:when><c:otherwise>A clear view of agreements, students and partner companies.</c:otherwise></c:choose></p></div>
  <c:if test="${sessionScope.currentUser.role ne 'TEACHER'}"><a class="button button-primary" href="<c:url value='/app/internships/new'/>"><span aria-hidden="true">+</span> New internship</a></c:if>
</section>
<section class="stats-grid" aria-label="Internship overview">
  <article class="stat-card stat-card-primary"><div class="stat-label"><c:out value="${sessionScope.currentUser.role eq 'STUDENT' ? 'My internships' : 'Total internships'}"/><span class="stat-icon">I</span></div><strong class="stat-value"><c:out value="${totalCount}"/></strong><span class="stat-foot"><c:out value="${sessionScope.currentUser.role eq 'STUDENT' ? 'Your submissions' : 'Across every status'}"/></span></article>
  <article class="stat-card"><div class="stat-label">Pending review<span class="stat-icon stat-icon-amber">P</span></div><strong class="stat-value"><c:out value="${counts.PENDING}"/></strong><span class="stat-foot">Waiting for a decision</span></article>
  <article class="stat-card"><div class="stat-label">Approved<span class="stat-icon stat-icon-green">A</span></div><strong class="stat-value"><c:out value="${counts.APPROVED}"/></strong><span class="stat-foot">Ready to get underway</span></article>
  <article class="stat-card"><div class="stat-label"><c:out value="${sessionScope.currentUser.role eq 'STUDENT' ? 'Study program' : 'Students'}"/><span class="stat-icon stat-icon-blue"><c:out value="${sessionScope.currentUser.role eq 'STUDENT' ? 'P' : 'S'}"/></span></div><strong class="stat-value"><c:out value="${sessionScope.currentUser.role eq 'STUDENT' ? student.program : studentCount}"/></strong><span class="stat-foot"><c:out value="${sessionScope.currentUser.role eq 'STUDENT' ? 'Your profile' : 'Registered in the portal'}"/></span></article>
</section>
<c:if test="${sessionScope.currentUser.role ne 'STUDENT'}">
<section class="dashboard-grid">
  <article class="panel">
    <div class="panel-heading"><div><p class="eyebrow">DISTRIBUTION</p><h2>By study program</h2></div><a class="text-link" href="<c:url value='/app/internships'/>">View internships <span aria-hidden="true">→</span></a></div>
    <c:choose><c:when test="${not empty programCounts}">
      <div class="metric-list">
        <c:forEach var="entry" items="${programCounts}">
          <div class="metric-row"><div class="metric-copy"><span><c:out value="${entry.key}"/></span><strong><c:out value="${entry.value}"/></strong></div>
            <div class="metric-track"><span style="width:${totalCount gt 0 ? entry.value * 100 / totalCount : 0}%"></span></div>
          </div>
        </c:forEach>
      </div>
    </c:when><c:otherwise><div class="empty-state compact"><strong>No program data yet</strong><span>Internship submissions will appear here.</span></div></c:otherwise></c:choose>
  </article>
  <article class="panel">
    <div class="panel-heading"><div><p class="eyebrow">PARTNERS</p><h2>Top companies</h2></div><a class="text-link" href="<c:url value='/app/companies'/>">All companies <span aria-hidden="true">→</span></a></div>
    <c:choose><c:when test="${not empty companyCounts}">
      <div class="metric-list">
        <c:forEach var="entry" items="${companyCounts}">
          <div class="metric-row"><div class="metric-copy"><span><c:out value="${entry.key}"/></span><strong><c:out value="${entry.value}"/></strong></div>
            <div class="metric-track company-track"><span style="width:${totalCount gt 0 ? entry.value * 100 / totalCount : 0}%"></span></div>
          </div>
        </c:forEach>
      </div>
    </c:when><c:otherwise><div class="empty-state compact"><strong>No partner data yet</strong><span>Add a company to get started.</span></div></c:otherwise></c:choose>
  </article>
</section>
</c:if>
<section class="panel recent-panel">
  <div class="panel-heading"><div><p class="eyebrow">LATEST ACTIVITY</p><h2><c:out value="${sessionScope.currentUser.role eq 'STUDENT' ? 'My internships' : 'Recent internships'}"/></h2></div><a class="text-link" href="<c:url value='/app/internships'/>"><c:out value="${sessionScope.currentUser.role eq 'STUDENT' ? 'View all' : 'See all'}"/> <span aria-hidden="true">→</span></a></div>
  <div class="table-wrap">
    <table class="data-table">
      <thead><tr><th>INTERNSHIP</th><th>STUDENT</th><th>COMPANY</th><th>STATUS</th><th></th></tr></thead>
      <tbody>
        <c:forEach var="i" items="${recentInternships}">
          <tr><td><a class="table-primary" href="<c:url value='/app/internships/${i.id}'/>"><c:out value="${i.subject}"/></a><span class="table-secondary">#<c:out value="${i.id}"/></span></td>
            <td><c:out value="${i.student.firstName} ${i.student.lastName}"/></td><td><c:out value="${i.company.name}"/></td>
            <td><span class="status-badge status-${i.status}"><span></span><c:out value="${i.status}"/></span></td>
            <td><a class="row-link" href="<c:url value='/app/internships/${i.id}'/>">Open <span aria-hidden="true">→</span></a></td></tr>
        </c:forEach>
        <c:if test="${empty recentInternships}"><tr><td colspan="5"><div class="empty-state"><strong><c:out value="${sessionScope.currentUser.role eq 'STUDENT' ? 'No internships yet' : 'Nothing to review yet'}"/></strong><span><c:choose><c:when test="${sessionScope.currentUser.role eq 'STUDENT'}">Your submissions will appear here.</c:when><c:when test="${sessionScope.currentUser.role eq 'TEACHER'}">Student submissions will appear here.</c:when><c:otherwise>Create an internship agreement to see it here.</c:otherwise></c:choose></span><c:if test="${sessionScope.currentUser.role ne 'TEACHER'}"><a class="text-link" href="<c:url value='/app/internships/new'/>">Create an internship <span aria-hidden="true">→</span></a></c:if></div></td></tr></c:if>
      </tbody>
    </table>
  </div>
</section>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
