<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="rf" uri="http://restaurant.local/jsp/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Orders</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,400,0,0" rel="stylesheet" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
</head>
<body>
<%@ include file="/jsp/nav.jspf" %>

<main data-app-ctx="${pageContext.request.contextPath}">
  <div class="page-header orders-page-header">
    <div class="page-icon hero-icon"><span class="material-symbols-outlined">receipt_long</span></div>
    <div>
      <h1>Orders</h1>
      <p class="subheading">Process and manage customer orders</p>
    </div>
  </div>

  <c:choose>
    <c:when test="${param.msg == 'order_placed'}">
      <div class="banner ok small">Order placed and bill generated.</div>
    </c:when>
    <c:when test="${param.msg == 'order_deleted'}">
      <div class="banner ok small">Order deleted.</div>
    </c:when>
  </c:choose>

  <c:choose>
    <c:when test="${param.err == 'order_empty'}">
      <div class="banner err small">Pick at least one item with quantity greater than 0.</div>
    </c:when>
    <c:when test="${param.err == 'order_invalid'}">
      <div class="banner err small">Invalid order input.</div>
    </c:when>
    <c:when test="${param.err == 'order_db'}">
      <div class="banner err small">Database error while placing order.</div>
    </c:when>
    <c:when test="${param.err == 'order_stock'}">
      <div class="banner err small">
        Not enough stock for <c:out value="${param.item}" /> (requested <c:out value="${param.requested}" />, available <c:out value="${param.available}" />).
      </div>
    </c:when>
    <c:when test="${param.err == 'unknown_action'}">
      <div class="banner err small">Unknown action.</div>
    </c:when>
  </c:choose>

  <c:if test="${not empty dbError}">
    <div class="banner err small"><c:out value="${dbError}" /></div>
  </c:if>

  <div class="card order-card">
    <div class="card-head">
      <span class="badge"><span class="material-symbols-outlined inline-icon">shopping_cart</span></span>
      <h2>Place Order</h2>
    </div>
    <c:choose>
      <c:when test="${empty customers}">
        <p class="muted">Add a customer first.</p>
      </c:when>
      <c:when test="${empty menuItems}">
        <p class="muted">Add menu items first.</p>
      </c:when>
      <c:otherwise>
        <form method="post" action="${pageContext.request.contextPath}/orders" class="js-validate-order">
          <input type="hidden" name="action" value="create" />

          <label for="customerId">Customer</label>
          <select id="customerId" name="customerId" required>
            <c:forEach var="c" items="${customers}">
              <option value="${c.customerId}"><c:out value="${c.name}" /> (#<c:out value="${c.customerId}" />)</option>
            </c:forEach>
          </select>

          <h2 class="muted" style="margin-top: 18px;">Quantities</h2>
          <p class="small muted">Enter 0 to skip an item.</p>

          <table class="orders-entry-table">
            <thead>
              <tr>
                <th class="orders-entry-img-col">Photo</th>
                <th>Item</th>
                <th>Price</th>
                <th>In Stock</th>
                <th>Qty</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="m" items="${menuItems}">
                <c:set var="orderItemImg" value="${rf:menuItemImageUrl(pageContext, m.itemName)}" />
                <tr data-unit-inr="${rf:inrPlain(m.price)}">
                  <td class="orders-entry-img-col">
                    <img
                      src="${orderItemImg}"
                      alt=""
                      class="order-entry-thumb"
                      loading="lazy"
                      decoding="async"
                      data-placeholder="${pageContext.request.contextPath}/images/menu-placeholder.svg"
                      onerror="if(this.src!==this.dataset.placeholder){this.onerror=null;this.src=this.dataset.placeholder;}" />
                  </td>
                  <td><c:out value="${m.itemName}" /></td>
                  <td><c:out value="${rf:inr(m.price)}" /></td>
                  <td><c:out value="${m.stockQty}" /></td>
                  <td style="max-width: 160px;">
                    <input
                      type="number"
                      min="0"
                      max="${m.stockQty}"
                      step="1"
                      class="qty-box"
                      name="qty_${m.itemId}"
                      value="0"
                      inputmode="numeric"
                      <c:if test="${m.stockQty == 0}">disabled</c:if> />
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>

          <div class="order-summary-row">
            <div class="order-total-chip">
              TOTAL: <span id="liveOrderTotal">₹0.00</span>
            </div>
          </div>

          <div style="margin-top: 12px;">
            <button type="submit"><span class="material-symbols-outlined inline-icon">check_circle</span>Place order</button>
          </div>
        </form>
      </c:otherwise>
    </c:choose>
  </div>

  <div class="card orders-bills-card">
    <div class="card-head">
      <span class="badge" aria-hidden="true"><span class="material-symbols-outlined">history</span></span>
      <h2>Orders + Bills</h2>
    </div>
    <c:choose>
      <c:when test="${empty orders}">
        <p class="muted">No orders yet.</p>
      </c:when>
      <c:otherwise>
        <p class="small muted orders-bills-hint">Click any row to view detailed bill.</p>
        <div class="table-wrap">
          <table class="orders-bills-table">
            <thead>
              <tr>
                <th>Order</th>
                <th>Customer</th>
                <th>Date</th>
                <th>Bill</th>
                <th>Total</th>
                <th>Delete</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="o" items="${orders}">
                <tr
                  class="js-order-bill-row"
                  data-order-id="${o.orderId}"
                  tabindex="0"
                  role="button"
                  aria-label="View bill for order ${o.orderId}">
                  <td><c:out value="${o.orderId}" /></td>
                  <td><c:out value="${o.customerName}" /></td>
                  <td class="small"><c:out value="${rf:ist(o.orderDate)}" /></td>
                  <td><c:out value="${o.billId}" /></td>
                  <td><c:out value="${rf:inr(o.totalAmount)}" /></td>
                  <td class="js-order-actions">
                    <form method="post" action="${pageContext.request.contextPath}/orders"
                          onsubmit="return confirm('Delete this order (and its bill/line items)?');">
                      <input type="hidden" name="action" value="delete" />
                      <input type="hidden" name="orderId" value="${o.orderId}" />
                      <button type="submit" class="danger">Delete</button>
                    </form>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </c:otherwise>
    </c:choose>
  </div>

  <div id="orderBillModal" class="bill-modal hidden" aria-hidden="true">
    <div class="bill-modal-backdrop js-bill-modal-close"></div>
    <div class="bill-receipt-card" role="dialog" aria-modal="true" aria-labelledby="billReceiptTitle">
      <button type="button" class="bill-modal-close js-bill-modal-close" aria-label="Close bill">&times;</button>

      <div class="bill-receipt-toolbar" role="toolbar" aria-label="Receipt actions">
        <button type="button" class="bill-toolbar-btn js-bill-download" title="Download receipt as PDF">
          <span class="material-symbols-outlined" aria-hidden="true">download</span>
          <span class="bill-toolbar-label">PDF</span>
        </button>
        <button type="button" class="bill-toolbar-btn js-bill-send-sms" title="Text receipt summary to customer">
          <span class="material-symbols-outlined" aria-hidden="true">sms</span>
          <span class="bill-toolbar-label">Text</span>
        </button>
      </div>

      <div id="billPdfSource">
      <div class="bill-receipt-header">
        <div class="bill-receipt-brand-wrap">
          <img
            class="bill-receipt-brand-logo"
            src="${pageContext.request.contextPath}/images/La%20Pulga%20white%20logo.png"
            alt="La Pulga"
            loading="eager"
            decoding="async" />
        </div>
        <div class="bill-receipt-divider bill-receipt-divider--light"></div>
        <div id="billReceiptTitle" class="bill-receipt-title">BILL RECEIPT</div>
      </div>

      <div class="bill-receipt-body">
        <div class="bill-receipt-loading hidden" id="billReceiptLoading">Loading…</div>
        <div class="bill-receipt-content hidden" id="billReceiptContent">
          <div class="bill-meta-row">
            <span class="bill-meta-label"># ORDER #</span>
            <span class="bill-meta-value" id="billModalOrderId"></span>
          </div>
          <div class="bill-meta-row">
            <span class="bill-meta-label"># BILL #</span>
            <span class="bill-meta-value" id="billModalBillId"></span>
          </div>
          <div class="bill-meta-row bill-meta-row--date">
            <span class="bill-meta-label">DATE</span>
            <span class="bill-meta-value bill-meta-value--date">
              <span class="material-symbols-outlined bill-date-icon" aria-hidden="true">schedule</span>
              <span id="billModalDateText"></span>
            </span>
          </div>

          <div class="bill-rule bill-rule--dashed"></div>

          <div class="bill-section-label">CUSTOMER</div>
          <div class="bill-customer-name" id="billModalCustomerName"></div>
          <div class="bill-customer-phone">
            <span class="material-symbols-outlined bill-phone-icon" aria-hidden="true">call</span>
            <span id="billModalCustomerPhone"></span>
          </div>

          <div class="bill-rule bill-rule--dashed"></div>

          <div class="bill-section-label">ITEMS ORDERED</div>
          <div id="billModalLines" class="bill-lines"></div>

          <div class="bill-rule bill-rule--thick"></div>

          <div class="bill-total-row">
            <span class="bill-total-label">TOTAL</span>
            <span class="bill-total-amount" id="billModalTotal"></span>
          </div>

          <div class="bill-rule bill-rule--dashed"></div>

          <p class="bill-footer-thanks">Thank you for dining with us!</p>
          <div class="bill-footer-brand-wrap">
            <img
              class="bill-footer-brand-logo"
              src="${pageContext.request.contextPath}/images/La%20Pulga%20white%20logo.png"
              alt=""
              loading="lazy"
              decoding="async" />
          </div>
        </div>
      </div>
      </div>
    </div>
  </div>
</main>

<script src="https://cdnjs.cloudflare.com/ajax/libs/jspdf/2.5.1/jspdf.umd.min.js" crossorigin="anonymous" referrerpolicy="no-referrer"></script>
<script src="https://cdnjs.cloudflare.com/ajax/libs/html2canvas/1.4.1/html2canvas.min.js" crossorigin="anonymous" referrerpolicy="no-referrer"></script>
<script src="${pageContext.request.contextPath}/js/app.js" charset="UTF-8"></script>
</body>
</html>
