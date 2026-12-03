<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>My profile · Stages</title><link rel="stylesheet" href="<c:url value='/css/style.css'/>?v=${initParam.assetVersion}"></head>
<body>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>
<section class="page-heading">
  <div><p class="eyebrow">STUDENT PROFILE</p><h1>My profile</h1><p class="page-description">Your student details and internship activity.</p></div>
  <a class="button button-primary" href="<c:url value='/app/internships/new'/>"><span aria-hidden="true">+</span> New internship</a>
</section>
<section class="profile-grid">
  <article class="panel profile-card">
    <span class="avatar profile-avatar" aria-hidden="true"><c:out value="${student.firstName.substring(0, 1).toUpperCase()}"/></span>
    <div><p class="eyebrow">YOUR DETAILS</p><h2><c:out value="${student.firstName} ${student.lastName}"/></h2></div>
    <dl class="profile-details">
      <div><dt>Email</dt><dd><c:out value="${student.email}"/></dd></div>
      <div><dt>Study program</dt><dd><c:out value="${student.program}"/></dd></div>
      <div><dt>Phone</dt><dd><c:out value="${not empty student.phone ? student.phone : 'Not provided'}"/></dd></div>
      <div><dt>Internships</dt><dd><c:out value="${internships.size()}"/></dd></div>
    </dl>
    <p class="profile-note">Contact an administrator if your student information needs to be changed.</p>
  </article>
  <section class="panel table-panel">
    <div class="table-caption"><div><h2>My internships</h2><span><c:out value="${internships.size()}"/> submissions</span></div></div>
    <div class="table-wrap"><table class="data-table">
      <thead><tr><th>INTERNSHIP</th><th>COMPANY</th><th>PERIOD</th><th>STATUS</th></tr></thead>
      <tbody>
        <c:forEach var="i" items="${internships}">
          <tr><td><a class="table-primary" href="<c:url value='/app/internships/${i.id}'/>"><c:out value="${i.subject}"/></a></td>
            <td><c:out value="${i.company.name}"/></td>
            <td><c:out value="${i.startDate}"/><span class="table-secondary">to <c:out value="${i.endDate}"/></span></td>
            <td><span class="status-badge status-${i.status}"><span></span><c:out value="${i.status}"/></span></td></tr>
        </c:forEach>
        <c:if test="${empty internships}"><tr><td colspan="4"><div class="empty-state"><strong>No internships yet</strong><span>Your submissions will appear here.</span><a class="button button-primary" href="<c:url value='/app/internships/new'/>">Create an internship</a></div></td></tr></c:if>
      </tbody>
    </table></div>
  </section>
</section>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
