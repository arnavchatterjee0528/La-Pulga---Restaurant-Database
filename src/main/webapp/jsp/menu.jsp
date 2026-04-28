<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="rf" uri="http://restaurant.local/jsp/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Menu</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,400,0,0" rel="stylesheet" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
</head>
<body>
<%@ include file="/jsp/nav.jspf" %>

<main>
  <div class="page-header">
    <div class="page-icon hero-icon"><span class="material-symbols-outlined" aria-hidden="true">menu_book</span></div>
    <div>
      <h1>Menu</h1>
      <p class="subheading">Curate your culinary offerings</p>
    </div>
  </div>

  <div class="card menu-tabs-card">
    <div class="menu-tabs" role="tablist" aria-label="Menu category tabs">
      <button type="button" class="menu-tab active" data-tab="full"><span class="material-symbols-outlined">menu</span>Full Menu</button>
      <button type="button" class="menu-tab" data-tab="appetizers"><span class="material-symbols-outlined">ramen_dining</span>Appetizers</button>
      <button type="button" class="menu-tab" data-tab="main-course"><span class="material-symbols-outlined">restaurant</span>Main Course</button>
      <button type="button" class="menu-tab" data-tab="desserts"><span class="material-symbols-outlined">icecream</span>Desserts</button>
      <button type="button" class="menu-tab" data-tab="beverages"><span class="material-symbols-outlined">local_cafe</span>Beverages</button>
    </div>
  </div>

  <c:choose>
    <c:when test="${param.msg == 'menu_saved'}">
      <div class="banner ok small">Menu item added.</div>
    </c:when>
    <c:when test="${param.msg == 'menu_updated'}">
      <div class="banner ok small">Price updated.</div>
    </c:when>
    <c:when test="${param.msg == 'menu_stock_updated'}">
      <div class="banner ok small">Stock updated.</div>
    </c:when>
    <c:when test="${param.msg == 'menu_deleted'}">
      <div class="banner ok small">Menu item deleted.</div>
    </c:when>
  </c:choose>

  <c:choose>
    <c:when test="${param.err == 'menu_fk'}">
      <div class="banner err small">Cannot delete: item is referenced by past orders.</div>
    </c:when>
    <c:when test="${param.err == 'menu_invalid'}">
      <div class="banner err small">Invalid input (check item name and price).</div>
    </c:when>
    <c:when test="${param.err == 'menu_db'}">
      <div class="banner err small">Database error while saving menu.</div>
    </c:when>
    <c:when test="${param.err == 'unknown_action'}">
      <div class="banner err small">Unknown action.</div>
    </c:when>
  </c:choose>

  <c:if test="${not empty dbError}">
    <div class="banner err small"><c:out value="${dbError}" /></div>
  </c:if>

  <div class="card menu-search-card">
    <div class="card-head">
      <span class="badge" aria-hidden="true"><span class="material-symbols-outlined">search</span></span>
      <div>
        <h2>Search / Filter</h2>
        <p class="menu-search-lede small muted">Find a dish by typing part of its name.</p>
      </div>
    </div>
    <form method="get" action="${pageContext.request.contextPath}/menu" class="menu-search-form">
      <label class="visually-hidden" for="menuSearchQ">Search menu by name</label>
      <div class="menu-search-input-wrap">
        <span class="material-symbols-outlined menu-search-field-ico" aria-hidden="true">search</span>
        <input
          id="menuSearchQ"
          type="text"
          name="q"
          value="${q}"
          class="menu-search-input"
          placeholder="e.g. pizza, salad, cola…"
          autocomplete="off" />
      </div>
      <div class="menu-search-actions">
        <button type="submit" class="secondary menu-search-btn">Search</button>
        <a class="btn secondary menu-search-btn" href="${pageContext.request.contextPath}/menu">Clear</a>
      </div>
    </form>
  </div>

  <div class="card">
    <div class="card-head">
      <span class="badge" aria-hidden="true"><span class="material-symbols-outlined">add</span></span>
      <h2>Add Menu Item</h2>
    </div>
    <form method="post" action="${pageContext.request.contextPath}/menu" class="js-validate-menu-item menu-add-item-form">
      <input type="hidden" name="action" value="create" />
      <div class="menu-add-grid">
        <div class="menu-add-field">
          <label class="menu-add-label" for="itemName">Item name</label>
          <span class="menu-add-grow" aria-hidden="true"></span>
          <input id="itemName" name="itemName" type="text" required maxlength="120" class="menu-add-control" placeholder="e.g. Margherita Pizza" />
        </div>
        <div class="menu-add-field">
          <label class="menu-add-label" for="price">Price (₹)</label>
          <span class="menu-add-grow" aria-hidden="true"></span>
          <input id="price" name="price" type="number" step="0.01" min="0" required class="menu-add-control" placeholder="0.00" />
        </div>
        <div class="menu-add-field">
          <label class="menu-add-label" for="itemCategory">Category</label>
          <span class="menu-add-grow" aria-hidden="true"></span>
          <select id="itemCategory" name="itemCategory" class="menu-add-control">
            <option value="appetizers">Appetizers</option>
            <option value="main-course">Main Course</option>
            <option value="desserts">Desserts</option>
            <option value="beverages">Beverages</option>
          </select>
        </div>
        <div class="menu-add-field menu-add-field--submit">
          <span class="menu-add-label menu-add-label--dummy" aria-hidden="true">Category</span>
          <span class="menu-add-grow" aria-hidden="true"></span>
          <button type="submit" class="menu-add-submit menu-search-btn"><span class="material-symbols-outlined menu-add-submit-ico" aria-hidden="true">add</span>Add to menu</button>
        </div>
      </div>
    </form>
  </div>

  <div class="card">
    <div class="card-head">
      <span class="badge" aria-hidden="true"><span class="material-symbols-outlined">list</span></span>
      <h2>Menu Items <span class="small muted">(${empty menuItems ? 0 : fn:length(menuItems)})</span></h2>
    </div>
    <c:choose>
      <c:when test="${empty menuItems}">
        <p class="muted">No items match this search.</p>
      </c:when>
      <c:otherwise>
        <p class="small muted">Click any row to view details.</p>
        <table class="menu-items-table">
          <thead>
            <tr>
              <th>Image</th>
              <th>ID</th>
              <th>Name</th>
              <th>Price</th>
              <th>Stock</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="m" items="${menuItems}">
              <c:set var="itemImgUrl" value="${rf:menuItemImageUrl(pageContext, m.itemName)}" />
              <c:set var="nameLower" value="${fn:toLowerCase(m.itemName)}" />
              <c:set var="category" value="main-course" />
              <c:choose>
                <c:when test="${fn:contains(nameLower, 'brownie') or fn:contains(nameLower, 'cheesecake') or fn:contains(nameLower, 'ice cream') or fn:contains(nameLower, 'cake') or fn:contains(nameLower, 'tart') or fn:contains(nameLower, 'pudding') or fn:contains(nameLower, 'mousse') or fn:contains(nameLower, 'sorbet') or fn:contains(nameLower, 'waffle') or fn:contains(nameLower, 'gelato') or fn:contains(nameLower, 'sundae')}">
                  <c:set var="category" value="desserts" />
                </c:when>
                <c:when test="${fn:contains(nameLower, 'cola') or fn:contains(nameLower, 'coffee') or fn:contains(nameLower, 'juice') or fn:contains(nameLower, 'water') or fn:contains(nameLower, 'soda') or fn:contains(nameLower, 'shake') or fn:contains(nameLower, 'drink') or fn:contains(nameLower, 'latte') or fn:contains(nameLower, 'espresso') or fn:contains(nameLower, 'cappuccino') or fn:contains(nameLower, 'smoothie') or fn:contains(nameLower, 'lemonade') or fn:contains(nameLower, 'milkshake') or fn:contains(nameLower, ' frappe') or fn:contains(nameLower, 'wine') or fn:contains(nameLower, 'beer') or fn:contains(nameLower, 'cocktail') or fn:contains(nameLower, 'mojito') or fn:contains(nameLower, 'chai') or (fn:contains(nameLower, 'tea') and not fn:contains(nameLower, 'steak'))}">
                  <c:set var="category" value="beverages" />
                </c:when>
                <c:when test="${fn:contains(nameLower, 'salad') or fn:contains(nameLower, 'bread') or fn:contains(nameLower, 'soup') or fn:contains(nameLower, 'sushi') or fn:contains(nameLower, 'wings') or fn:contains(nameLower, 'fries') or fn:contains(nameLower, 'nachos') or fn:contains(nameLower, 'bruschetta') or fn:contains(nameLower, 'calamari') or fn:contains(nameLower, 'spring roll') or fn:contains(nameLower, 'nugget') or fn:contains(nameLower, 'mozzarella') or fn:contains(nameLower, 'dip') or fn:contains(nameLower, 'starter') or fn:contains(nameLower, 'crostini') or fn:contains(nameLower, 'edamame') or fn:contains(nameLower, 'samosa') or fn:contains(nameLower, 'pakora')}">
                  <c:set var="category" value="appetizers" />
                </c:when>
                <c:when test="${fn:contains(nameLower, 'burger') or fn:contains(nameLower, 'biryani') or fn:contains(nameLower, 'pizza') or fn:contains(nameLower, 'pasta') or fn:contains(nameLower, 'steak') or fn:contains(nameLower, 'chilli chicken') or fn:contains(nameLower, 'fried chicken') or fn:contains(nameLower, 'curry') or fn:contains(nameLower, 'noodles') or fn:contains(nameLower, 'thali') or fn:contains(nameLower, 'wrap') or fn:contains(nameLower, 'sandwich') or fn:contains(nameLower, 'taco') or fn:contains(nameLower, 'burrito') or fn:contains(nameLower, 'grill') or fn:contains(nameLower, 'platter') or fn:contains(nameLower, 'risotto') or fn:contains(nameLower, 'lasagna') or fn:contains(nameLower, 'ramen') or fn:contains(nameLower, 'pho') or fn:contains(nameLower, 'dosa') or fn:contains(nameLower, 'kebab') or fn:contains(nameLower, 'tikka') or fn:contains(nameLower, 'kathi roll') or fn:contains(nameLower, 'bowl')}">
                  <c:set var="category" value="main-course" />
                </c:when>
              </c:choose>
              <tr
                class="js-menu-row"
                data-item-id="${m.itemId}"
                data-item-name="${fn:escapeXml(m.itemName)}"
                data-item-price="${rf:inrPlain(m.price)}"
                data-item-stock="${m.stockQty}"
                data-item-category="${category}"
                data-item-image="${fn:escapeXml(itemImgUrl)}">
                <td>
                  <img
                    src="${fn:escapeXml(itemImgUrl)}"
                    alt=""
                    class="menu-thumb"
                    loading="lazy"
                    decoding="async"
                    data-placeholder="${pageContext.request.contextPath}/images/menu-placeholder.svg"
                    onerror="if(this.src!==this.dataset.placeholder){this.onerror=null;this.src=this.dataset.placeholder;}" />
                </td>
                <td><c:out value="${m.itemId}" /></td>
                <td><c:out value="${m.itemName}" /></td>
                <td><c:out value="${rf:inr(m.price)}" /></td>
                <td><c:out value="${m.stockQty}" /></td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </c:otherwise>
    </c:choose>
  </div>

  <div id="menuDetailModal" class="menu-modal hidden" aria-hidden="true">
    <div class="menu-modal-backdrop js-menu-modal-close"></div>
    <div class="menu-modal-card" role="dialog" aria-modal="true" aria-label="Menu item details">
      <div class="menu-modal-head">
        <h2>Menu Item Details</h2>
      </div>

      <div class="menu-modal-hero">
        <img
          id="menuModalImage"
          src="${pageContext.request.contextPath}/images/menu-placeholder.svg"
          alt="Selected menu item image"
          data-placeholder="${pageContext.request.contextPath}/images/menu-placeholder.svg"
          onerror="if(this.src!==this.dataset.placeholder){this.onerror=null;this.src=this.dataset.placeholder;}" />
        <div class="menu-modal-id">ID: <span id="menuModalIdText"></span></div>
      </div>

      <div class="menu-modal-body">
        <h2 id="menuModalName">Item Name</h2>
        <div class="menu-modal-current-row">
          <p class="small muted menu-modal-current-item">Current Price: <span id="menuModalPrice" class="modal-price">₹0.00</span></p>
          <p class="small muted menu-modal-current-item menu-modal-current-item--right">Current Stock: <span id="menuModalStock" class="modal-price">0</span></p>
        </div>

        <div class="menu-modal-update-grid">
          <form method="post" action="${pageContext.request.contextPath}/menu" class="menu-modal-update-form">
            <input type="hidden" name="action" value="updatePrice" />
            <input type="hidden" name="itemId" id="menuModalUpdateId" />
            <label for="menuModalUpdatePrice">Update price (₹)</label>
            <div class="menu-modal-actions">
              <input
                id="menuModalUpdatePrice"
                name="price"
                type="number"
                min="0"
                step="0.01"
                required />
              <button type="submit" class="secondary">Save Price</button>
            </div>
          </form>

          <form method="post" action="${pageContext.request.contextPath}/menu" class="menu-modal-update-form">
            <input type="hidden" name="action" value="updateStock" />
            <input type="hidden" name="itemId" id="menuModalStockId" />
            <label for="menuModalUpdateStock">Update stock</label>
            <div class="menu-modal-actions">
              <input
                id="menuModalUpdateStock"
                name="stockQty"
                type="number"
                min="0"
                step="1"
                required />
              <button type="submit" class="secondary">Save Stock</button>
            </div>
          </form>
        </div>
      </div>

      <div class="menu-modal-footer">
        <span class="small muted">Remove this item from the menu</span>
        <form method="post" action="${pageContext.request.contextPath}/menu"
              onsubmit="return confirm('Delete this menu item?');">
          <input type="hidden" name="action" value="delete" />
          <input type="hidden" name="itemId" id="menuModalDeleteId" />
          <button type="submit" class="danger">Delete Item</button>
        </form>
      </div>

      <button type="button" class="menu-modal-close-btn js-menu-modal-close" aria-label="Close details">×</button>
    </div>
  </div>
</main>

<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
