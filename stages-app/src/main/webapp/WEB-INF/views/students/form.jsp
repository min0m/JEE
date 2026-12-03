<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>${empty student ? 'Add student' : 'Edit student'} · Stages</title><link rel="stylesheet" href="<c:url value='/css/style.css'/>?v=${initParam.assetVersion}"></head>
<body>
<jsp:include page="/WEB-INF/views/fragments/header.jsp"/>
<a class="back-link" href="<c:url value='/app/students'/>"><span aria-hidden="true">←</span> Back to students</a>
<section class="page-heading">
  <div><p class="eyebrow">STUDENT DIRECTORY</p><h1><c:out value="${empty student ? 'Add a student' : 'Edit student'}"/></h1><p class="page-description">Keep student contact and program information up to date.</p></div>
</section>
<div class="form-layout">
  <section class="panel form-card">
    <h2>Student information</h2><p class="form-intro">Fields marked as required are needed to save this profile.</p>
    <form method="post" action="<c:url value='/app/students'/>" class="form-grid">
      <c:if test="${not empty student}"><input type="hidden" name="id" value="${student.id}"></c:if>
      <label>First name <input name="firstName" autocomplete="given-name" value="<c:out value='${student.firstName}'/>" required></label>
      <label>Last name <input name="lastName" autocomplete="family-name" value="<c:out value='${student.lastName}'/>" required></label>
      <label class="field-full">Email address <input type="email" name="email" autocomplete="email" value="<c:out value='${student.email}'/>" required></label>
      <label>Study program <input name="program" value="<c:out value='${student.program}'/>" placeholder="e.g. 3BIS" required></label>
      <label>Phone <input type="tel" name="phone" autocomplete="tel" value="<c:out value='${student.phone}'/>" placeholder="Optional"></label>
      <div class="form-actions field-full"><button type="submit" class="button button-primary"><c:out value="${empty student ? 'Save student' : 'Save changes'}"/></button><a class="button button-quiet" href="<c:url value='/app/students'/>">Cancel</a></div>
    </form>
  </section>
  <aside class="form-note"><h3>Student profiles</h3><p>Accurate contact details help supervisors coordinate each placement.</p><ul><li>Email addresses must be unique.</li><li>Students linked to an internship cannot be removed.</li><li>Optional contact fields can be left blank.</li></ul></aside>
</div>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
