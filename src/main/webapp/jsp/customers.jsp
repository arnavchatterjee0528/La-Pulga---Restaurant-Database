<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Customers</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
</head>
<body>
<%@ include file="/jsp/nav.jspf" %>

<main>
  <div class="page-header">
    <div class="page-icon hero-icon"><span class="material-symbols-outlined">groups</span></div>
    <div>
      <h1>Customers</h1>
      <p class="subheading">Manage your valued patrons</p>
    </div>
  </div>

  <c:choose>
    <c:when test="${param.msg == 'customer_saved'}">
      <div class="banner ok small">Customer added.</div>
    </c:when>
    <c:when test="${param.msg == 'customer_updated'}">
      <div class="banner ok small">Customer updated.</div>
    </c:when>
    <c:when test="${param.msg == 'customer_deleted'}">
      <div class="banner ok small">Customer deleted.</div>
    </c:when>
  </c:choose>

  <c:choose>
    <c:when test="${param.err == 'customer_fk'}">
      <div class="banner err small">Cannot delete: this customer still has orders.</div>
    </c:when>
    <c:when test="${param.err == 'customer_invalid'}">
      <div class="banner err small">Invalid input (check name/phone).</div>
    </c:when>
    <c:when test="${param.err == 'customer_db'}">
      <div class="banner err small">Database error while saving customer.</div>
    </c:when>
    <c:when test="${param.err == 'unknown_action'}">
      <div class="banner err small">Unknown action.</div>
    </c:when>
  </c:choose>

  <c:if test="${not empty dbError}">
    <div class="banner err small"><c:out value="${dbError}" /></div>
  </c:if>

  <div class="card customer-card">
    <div class="card-head">
      <span class="badge"><span class="material-symbols-outlined inline-icon">person_add</span></span>
      <h2>Add Customer</h2>
    </div>
    <form method="post" action="${pageContext.request.contextPath}/customers" class="js-validate-customer">
      <input type="hidden" name="action" value="create" />
      <div class="row">
        <div>
          <label for="name">Name</label>
          <input id="name" name="name" type="text" required maxlength="100" placeholder="Enter customer name" />
        </div>
        <div>
          <label for="phone">Phone</label>
          <input id="phone" name="phone" type="tel" required maxlength="20" placeholder="Enter phone number" />
        </div>
        <div>
          <label class="muted">&nbsp;</label>
          <button class="customer-add-btn" type="submit"><span class="material-symbols-outlined inline-icon">person_add</span>Add Customer</button>
        </div>
      </div>
    </form>
  </div>

  <div class="card customer-card">
    <div class="card-head">
      <span class="badge"><span class="material-symbols-outlined inline-icon">list_alt</span></span>
      <h2>All Customers</h2>
    </div>
    <c:choose>
      <c:when test="${empty customers}">
        <p class="muted">No customers yet.</p>
      </c:when>
      <c:otherwise>
        <table class="customers-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Phone</th>
              <th>Update</th>
              <th>Delete</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="c" items="${customers}">
              <tr>
                <td><c:out value="${c.customerId}" /></td>
                <td><c:out value="${c.name}" /></td>
                <td><c:out value="${c.phone}" /></td>
                <td>
                  <form method="post" action="${pageContext.request.contextPath}/customers" class="inline-form js-update-customer-form">
                    <input type="hidden" name="action" value="update" />
                    <input type="hidden" name="customerId" value="${c.customerId}" />
                    <input name="name" type="hidden" value="${c.name}" />
                    <input name="phone" type="hidden" value="${c.phone}" />
                    <button type="button" class="secondary customer-update-btn js-update-customer-btn">
                      <span class="material-symbols-outlined inline-icon">edit</span>Update
                    </button>
                  </form>
                </td>
                <td>
                  <form method="post" action="${pageContext.request.contextPath}/customers"
                        onsubmit="return confirm('Delete this customer?');">
                    <input type="hidden" name="action" value="delete" />
                    <input type="hidden" name="customerId" value="${c.customerId}" />
                    <button type="submit" class="danger customer-delete-btn">
                      <span class="material-symbols-outlined inline-icon">delete</span>Delete
                    </button>
                  </form>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </c:otherwise>
    </c:choose>
  </div>
</main>

<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
