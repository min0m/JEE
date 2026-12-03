<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Internship Management - Sign in</title>
  <link rel="stylesheet" href="<c:url value='/css/style.css'/>?v=${initParam.assetVersion}">
  <script src="<c:url value='/js/theme.js'/>?v=${initParam.assetVersion}"></script>
</head>
<body class="login-page">
  <main class="login-shell">
    <section class="login-story">
      <div class="login-brand"><span class="brand-mark" aria-hidden="true">S</span>Stages</div>
      <div class="login-story-copy"><p class="eyebrow">UNIVERSITY INTERNSHIPS</p><h1>Make every placement count.</h1><p>A calmer way to coordinate students, partner companies and internship agreements from submission to approval.</p></div>
      <span class="login-story-foot">ESEN · Internship management</span>
    </section>
    <section class="login-card">
    <button type="button" class="theme-toggle login-theme-toggle" aria-label="Switch to dark theme" aria-pressed="false" title="Switch to dark theme">
      <svg class="theme-icon theme-icon-moon" viewBox="0 0 24 24" aria-hidden="true"><path d="M20.2 15.7A8.5 8.5 0 0 1 8.3 3.8 8.5 8.5 0 1 0 20.2 15.7Z"/></svg>
      <svg class="theme-icon theme-icon-sun" viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="4"/><path d="M12 2v2m0 16v2M4.93 4.93l1.42 1.42m11.3 11.3 1.42 1.42M2 12h2m16 0h2M4.93 19.07l1.42-1.42m11.3-11.3 1.42-1.42"/></svg>
    </button>
    <h2>Welcome back</h2>
    <p>Sign in to continue to your internship workspace.</p>
    <c:if test="${not empty sessionScope.flashMessage}">
      <div class="${sessionScope.flashError ? 'alert error' : 'alert ok'}" role="${sessionScope.flashError ? 'alert' : 'status'}"><span class="alert-mark" aria-hidden="true">${sessionScope.flashError ? '!' : '✓'}</span><c:out value="${sessionScope.flashMessage}"/></div>
      <c:remove var="flashMessage" scope="session"/>
      <c:remove var="flashError" scope="session"/>
    </c:if>
    <form method="post" action="<c:url value='/login'/>" class="login-form">
      <label>Login <input type="text" name="login" autocomplete="username" required autofocus></label>
      <label>Password <input type="password" name="password" autocomplete="current-password" required></label>
      <button type="submit" class="button button-primary">Sign in <span aria-hidden="true">→</span></button>
    </form>
    <div class="demo-note"><strong>Development demo accounts</strong>admin / admin123 · teacher or teacher2 / teacher123 · student or sara / student123. Named student logins are linked to individual profiles.</div>
    </section>
  </main>
</body>
</html>
