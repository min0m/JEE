<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Internship details · Stages</title><link rel="stylesheet" href="<c:url value='/css/style.css'/>?v=${initParam.assetVersion}"></head>
<body>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>
<c:if test="${not empty internship}">
  <a class="back-link" href="<c:url value='/app/internships'/>"><span aria-hidden="true">←</span> Back to internships</a>
  <section class="page-heading">
    <div><p class="eyebrow">INTERNSHIP AGREEMENT · #<c:out value="${internship.id}"/></p><h1>Placement details</h1><p class="page-description">Review the submitted information and validation status.</p></div>
    <span class="status-badge status-${internship.status}"><span></span><c:out value="${internship.status}"/></span>
  </section>
  <div class="details-layout">
    <section class="panel details-hero">
      <div class="details-title"><div><p class="eyebrow">SUBJECT</p><h2><c:out value="${internship.subject}"/></h2><p>Created for <c:out value="${internship.student.firstName} ${internship.student.lastName}"/></p></div></div>
      <dl class="details-grid">
        <div class="details-item"><dt>Student</dt><dd><c:out value="${internship.student.firstName} ${internship.student.lastName}"/><span><c:out value="${internship.student.email}"/></span></dd></div>
        <div class="details-item"><dt>Study program</dt><dd><c:out value="${internship.student.program}"/></dd></div>
        <div class="details-item"><dt>Company</dt><dd><c:out value="${internship.company.name}"/><span><c:out value="${internship.company.contactEmail}"/></span></dd></div>
        <div class="details-item"><dt>Period</dt><dd><c:out value="${internship.startDate}"/><span>through <c:out value="${internship.endDate}"/></span></dd></div>
        <div class="details-item"><dt>Monthly allowance</dt><dd><c:choose><c:when test="${not empty internship.monthlyAllowance}"><c:out value="${internship.monthlyAllowance}"/></c:when><c:otherwise>Not specified</c:otherwise></c:choose></dd></div>
        <div class="details-item"><dt>Academic supervisor</dt><dd><c:choose><c:when test="${not empty internship.academicSupervisor}"><c:out value="${internship.academicSupervisor.fullName}"/></c:when><c:otherwise>Not assigned</c:otherwise></c:choose></dd></div>
        <div class="details-item"><dt>Company supervisor</dt><dd><c:choose><c:when test="${not empty internship.companySupervisor}"><c:out value="${internship.companySupervisor.fullName}"/></c:when><c:otherwise>Not assigned</c:otherwise></c:choose></dd></div>
      </dl>
    </section>
    <aside class="panel workflow-card">
      <p class="eyebrow">VALIDATION</p><h2><c:choose><c:when test="${internship.status eq 'PENDING'}">Review this request</c:when><c:otherwise>Review complete</c:otherwise></c:choose></h2>
      <p><c:choose><c:when test="${internship.status eq 'PENDING' and sessionScope.currentUser.role eq 'STUDENT'}">This request is waiting for review by a teacher or administrator.</c:when><c:when test="${internship.status eq 'PENDING'}">Assign both supervisors before approving this placement.</c:when><c:when test="${internship.status eq 'APPROVED'}">This agreement has been approved and is ready to proceed.</c:when><c:when test="${internship.status eq 'REJECTED'}">This agreement was rejected and is no longer awaiting review.</c:when><c:otherwise>This internship has been marked as completed.</c:otherwise></c:choose></p>
      <c:if test="${internship.status eq 'PENDING' and sessionScope.currentUser.role ne 'STUDENT'}">
        <form method="post" action="<c:url value='/app/internships'/>" class="workflow-form">
          <input type="hidden" name="action" value="approve"><input type="hidden" name="id" value="${internship.id}">
          <label>Academic supervisor <select name="academicSupervisorId" required><option value="">Choose a supervisor</option>
            <c:forEach var="s" items="${academicSupervisors}"><option value="${s.id}"><c:out value="${s.fullName}"/></option></c:forEach>
          </select></label>
          <label>Company supervisor <select name="companySupervisorId" required><option value="">Choose a supervisor</option>
            <c:forEach var="s" items="${companySupervisors}"><option value="${s.id}"><c:out value="${s.fullName}"/></option></c:forEach>
          </select></label>
          <div class="workflow-actions"><button type="submit" class="button button-primary">Approve internship</button></div>
        </form>
        <hr class="workflow-divider">
        <form method="post" action="<c:url value='/app/internships'/>" class="reject-form" onsubmit="return confirm('Reject this internship request?');">
          <input type="hidden" name="action" value="reject"><input type="hidden" name="id" value="${internship.id}">
          <button type="submit" class="button danger-button">Reject request</button>
        </form>
      </c:if>
    </aside>
  </div>
</c:if>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
