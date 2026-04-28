/**
 * Small client-side checks (server still validates).
 */
(function () {
  function onSubmitCustomer(e) {
    var form = e.target;
    var name = form.querySelector('input[name="name"]');
    var phone = form.querySelector('input[name="phone"]');
    if (!name || !phone) return;
    if (!name.value.trim() || !phone.value.trim()) {
      e.preventDefault();
      alert("Please enter both name and phone.");
    }
  }

  function onSubmitMenuItem(e) {
    var form = e.target;
    var price = form.querySelector('input[name="price"]');
    if (!price) return;
    var v = Number(price.value);
    if (!(v >= 0)) {
      e.preventDefault();
      alert("Price must be a number >= 0.");
    }
  }

  function onSubmitOrder(e) {
    var form = e.target;
    var inputs = form.querySelectorAll("input[name^='qty_']");
    var any = false;
    var invalid = false;
    inputs.forEach(function (inp) {
      if (inp.disabled) return;
      var n = Number(inp.value);
      var max = Number(inp.max);
      if (Number.isFinite(max) && n > max) {
        invalid = true;
      }
      if (n > 0) any = true;
    });
    if (invalid) {
      e.preventDefault();
      alert("Requested quantity exceeds available stock for one or more items.");
      return;
    }
    if (!any) {
      e.preventDefault();
      alert("Pick at least one item with quantity > 0.");
    }
  }

  function wireCustomerUpdateButtons() {
    document.querySelectorAll(".js-update-customer-form").forEach(function (form) {
      var btn = form.querySelector(".js-update-customer-btn");
      if (!btn) return;
      btn.addEventListener("click", function () {
        var nameInput = form.querySelector('input[name="name"]');
        var phoneInput = form.querySelector('input[name="phone"]');
        if (!nameInput || !phoneInput) return;
        var newName = window.prompt("Update customer name:", nameInput.value || "");
        if (newName === null) return;
        var trimmedName = newName.trim();
        if (!trimmedName) {
          alert("Name cannot be empty.");
          return;
        }
        var newPhone = window.prompt("Update customer phone:", phoneInput.value || "");
        if (newPhone === null) return;
        var trimmedPhone = newPhone.trim();
        if (!trimmedPhone) {
          alert("Phone cannot be empty.");
          return;
        }
        nameInput.value = trimmedName;
        phoneInput.value = trimmedPhone;
        form.submit();
      });
    });
  }

  function wireMenuModal() {
    var modal = document.getElementById("menuDetailModal");
    if (!modal) return;
    var rows = document.querySelectorAll(".js-menu-row");
    var closeButtons = modal.querySelectorAll(".js-menu-modal-close");
    var modalName = document.getElementById("menuModalName");
    var modalPrice = document.getElementById("menuModalPrice");
    var modalStock = document.getElementById("menuModalStock");
    var modalIdText = document.getElementById("menuModalIdText");
    var modalImage = document.getElementById("menuModalImage");
    var updateId = document.getElementById("menuModalUpdateId");
    var stockId = document.getElementById("menuModalStockId");
    var deleteId = document.getElementById("menuModalDeleteId");
    var updatePrice = document.getElementById("menuModalUpdatePrice");
    var updateStock = document.getElementById("menuModalUpdateStock");

    function openModal() {
      modal.classList.remove("hidden");
      modal.setAttribute("aria-hidden", "false");
      document.body.style.overflow = "hidden";
    }

    function closeModal() {
      modal.classList.add("hidden");
      modal.setAttribute("aria-hidden", "true");
      document.body.style.overflow = "";
    }

    rows.forEach(function (row) {
      row.addEventListener("click", function () {
        var itemId = row.getAttribute("data-item-id") || "";
        var itemName = row.getAttribute("data-item-name") || "";
        var itemPrice = Number(row.getAttribute("data-item-price")) || 0;
        var itemStock = Number(row.getAttribute("data-item-stock")) || 0;
        var imageUrl = row.getAttribute("data-item-image") || "";

        if (modalName) modalName.textContent = itemName;
        if (modalPrice) modalPrice.textContent = formatMoney(String(itemPrice));
        if (modalStock) modalStock.textContent = String(itemStock);
        if (modalIdText) modalIdText.textContent = itemId;
        if (updateId) updateId.value = itemId;
        if (stockId) stockId.value = itemId;
        if (deleteId) deleteId.value = itemId;
        if (updatePrice) updatePrice.value = itemPrice.toFixed(2);
        if (updateStock) updateStock.value = String(itemStock);
        if (modalImage && imageUrl) modalImage.src = imageUrl;
        openModal();
      });
    });

    closeButtons.forEach(function (btn) {
      btn.addEventListener("click", closeModal);
    });

    document.addEventListener("keydown", function (e) {
      if (e.key === "Escape" && !modal.classList.contains("hidden")) {
        closeModal();
      }
    });
  }

  function wireMenuTabs() {
    var tabButtons = document.querySelectorAll(".menu-tab");
    var menuRows = document.querySelectorAll(".js-menu-row");
    if (!tabButtons.length || !menuRows.length) return;

    function applyFilter(activeTab) {
      menuRows.forEach(function (row) {
        var category = row.getAttribute("data-item-category") || "appetizers";
        var show = activeTab === "full" || category === activeTab;
        row.style.display = show ? "" : "none";
      });
    }

    tabButtons.forEach(function (btn) {
      btn.addEventListener("click", function () {
        tabButtons.forEach(function (b) {
          b.classList.remove("active");
        });
        btn.classList.add("active");
        applyFilter(btn.getAttribute("data-tab") || "full");
      });
    });

    var active = document.querySelector(".menu-tab.active");
    applyFilter(active ? (active.getAttribute("data-tab") || "full") : "full");
  }

  function getAppContextPath() {
    var main = document.querySelector("main[data-app-ctx]");
    if (main) {
      return main.getAttribute("data-app-ctx") || "";
    }
    return "";
  }

  function formatBillDateTime(iso) {
    if (!iso) return "";
    try {
      var normalized = String(iso).indexOf("T") > 0 ? iso : String(iso).replace(" ", "T");
      var d = new Date(normalized);
      if (Number.isNaN(d.getTime())) return iso;
      return (
        d.toLocaleString("en-IN", {
          timeZone: "Asia/Kolkata",
          month: "short",
          day: "numeric",
          year: "numeric",
          hour: "numeric",
          minute: "2-digit",
          second: "2-digit",
          hour12: true,
        }) + " IST"
      );
    } catch (e) {
      return iso;
    }
  }

  function formatMoney(amountStr) {
    var n = Number(amountStr);
    if (!Number.isFinite(n)) return String(amountStr || "");
    try {
      return n.toLocaleString("en-IN", {
        style: "currency",
        currency: "INR",
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
      });
    } catch (e) {
      return "₹" + n.toFixed(2);
    }
  }

  function wireOrderBillModal() {
    var modal = document.getElementById("orderBillModal");
    if (!modal) return;

    var rows = document.querySelectorAll(".js-order-bill-row");
    var closeEls = modal.querySelectorAll(".js-bill-modal-close");
    var loading = document.getElementById("billReceiptLoading");
    var content = document.getElementById("billReceiptContent");
    var elOrder = document.getElementById("billModalOrderId");
    var elBill = document.getElementById("billModalBillId");
    var elDate = document.getElementById("billModalDateText");
    var elName = document.getElementById("billModalCustomerName");
    var elPhone = document.getElementById("billModalCustomerPhone");
    var elLines = document.getElementById("billModalLines");
    var elTotal = document.getElementById("billModalTotal");
    var btnPdf = modal.querySelector(".js-bill-download");
    var btnSms = modal.querySelector(".js-bill-send-sms");
    var pdfSource = document.getElementById("billPdfSource");
    var lastBillOrderId = null;

    function setToolbarBusy(isBusy) {
      if (btnPdf) btnPdf.disabled = !!isBusy;
      if (btnSms) btnSms.disabled = !!isBusy;
    }

    function openModal() {
      modal.classList.remove("hidden");
      modal.setAttribute("aria-hidden", "false");
      document.body.style.overflow = "hidden";
    }

    function closeModal() {
      modal.classList.add("hidden");
      modal.setAttribute("aria-hidden", "true");
      document.body.style.overflow = "";
    }

    function setLoading(isLoading) {
      if (loading) loading.classList.toggle("hidden", !isLoading);
      if (content) content.classList.toggle("hidden", isLoading);
    }

    function renderReceipt(data) {
      lastBillOrderId =
        data.orderId !== undefined && data.orderId !== null ? Number(data.orderId) : null;
      if (!Number.isFinite(lastBillOrderId)) {
        lastBillOrderId = null;
      }
      if (elOrder) elOrder.textContent = String(data.orderId || "");
      if (elBill) elBill.textContent = String(data.billId || "");
      if (elDate) elDate.textContent = data.orderDateIst || formatBillDateTime(data.orderDate || "");
      if (elName) elName.textContent = data.customerName || "";
      if (elPhone) elPhone.textContent = data.customerPhone || "";
      if (elTotal) elTotal.textContent = formatMoney(data.totalAmount || "0");
      if (elLines) {
        elLines.innerHTML = "";
        var lines = data.lines || [];
        var lineCtx = getAppContextPath();
        var linePh = lineCtx + "/images/menu-placeholder.svg";
        lines.forEach(function (line) {
          var block = document.createElement("div");
          block.className = "bill-line-block";

          var row = document.createElement("div");
          row.className = "bill-line-row";
          var nameWrap = document.createElement("span");
          nameWrap.className = "bill-line-name-wrap";
          var thumb = document.createElement("img");
          thumb.className = "bill-line-thumb";
          thumb.alt = "";
          thumb.decoding = "async";
          thumb.loading = "lazy";
          thumb.dataset.placeholder = linePh;
          thumb.src = line.itemImageUrl || linePh;
          thumb.onerror = function () {
            if (thumb.src !== thumb.dataset.placeholder) {
              thumb.onerror = null;
              thumb.src = thumb.dataset.placeholder;
            }
          };
          var name = document.createElement("span");
          name.className = "bill-line-name";
          name.textContent = line.itemName || "";
          nameWrap.appendChild(thumb);
          nameWrap.appendChild(name);
          var amt = document.createElement("span");
          amt.className = "bill-line-amount";
          amt.textContent = formatMoney(line.lineTotal || "0");
          row.appendChild(nameWrap);
          row.appendChild(amt);

          var sub = document.createElement("div");
          sub.className = "bill-line-sub";
          // ASCII "x" only (avoid UTF-8 multiply sign, which can show as "Ã—" if encoding mismatches)
          var qtyNum = Number(line.quantity) || 0;
          sub.textContent = qtyNum + " x " + formatMoney(line.unitPrice || "0");

          block.appendChild(row);
          block.appendChild(sub);
          elLines.appendChild(block);
        });
      }
    }

    function openForOrderId(orderId) {
      var ctx = getAppContextPath();
      var url = ctx + "/orders/receipt?orderId=" + encodeURIComponent(orderId);
      setLoading(true);
      setToolbarBusy(true);
      openModal();
      fetch(url, { headers: { Accept: "application/json" } })
        .then(function (res) {
          if (!res.ok) throw new Error("Could not load bill (" + res.status + ")");
          return res.json();
        })
        .then(function (data) {
          renderReceipt(data);
          setLoading(false);
          setToolbarBusy(false);
        })
        .catch(function (err) {
          setLoading(false);
          setToolbarBusy(false);
          closeModal();
          alert(err.message || "Could not load bill.");
        });
    }

    if (btnPdf && pdfSource) {
      btnPdf.addEventListener("click", function () {
        var JsPdf = window.jspdf && window.jspdf.jsPDF;
        if (typeof window.html2canvas !== "function" || typeof JsPdf !== "function") {
          alert("PDF libraries failed to load. Check your network and reload the page.");
          return;
        }
        var name =
          lastBillOrderId !== null && Number.isFinite(lastBillOrderId)
            ? "bill-order-" + lastBillOrderId + ".pdf"
            : "bill-receipt.pdf";

        var clone = pdfSource.cloneNode(true);
        clone.classList.add("bill-pdf-export-clone");
        clone.querySelectorAll("[id]").forEach(function (el) {
          el.removeAttribute("id");
        });
        clone.querySelectorAll(".bill-receipt-loading").forEach(function (el) {
          el.classList.add("hidden");
        });
        clone.querySelectorAll(".bill-receipt-content").forEach(function (el) {
          el.classList.remove("hidden");
        });

        var host = document.createElement("div");
        host.className = "bill-pdf-export-host";
        host.setAttribute("aria-hidden", "true");
        var w = Math.max(pdfSource.offsetWidth || 0, 420);
        host.style.width = w + "px";
        clone.style.width = "100%";
        clone.style.boxSizing = "border-box";
        host.appendChild(clone);
        document.body.appendChild(host);

        function cleanup() {
          if (host.parentNode) {
            host.parentNode.removeChild(host);
          }
        }

        function runPdf() {
          var winW = Math.max(host.offsetWidth, clone.scrollWidth, w);
          var winH = Math.max(host.scrollHeight, clone.scrollHeight, 200);
          host.style.width = winW + "px";
          window
            .html2canvas(clone, {
              scale: 2,
              useCORS: true,
              logging: false,
              scrollX: 0,
              scrollY: 0,
              backgroundColor: "#ffffff",
              windowWidth: winW,
              windowHeight: winH,
            })
            .then(function (canvas) {
              // Page size in "px" matching canvas pixels is mis-sized in most PDF viewers (looks ~4× too zoomed in).
              // Use A4 in mm, fit the bitmap to the printable width, and slice extra height onto further pages.
              var margin = 10;
              var pdf = new JsPdf({ orientation: "p", unit: "mm", format: "a4" });
              var pageW = pdf.internal.pageSize.getWidth();
              var pageH = pdf.internal.pageSize.getHeight();
              var maxW = pageW - 2 * margin;
              var maxH = pageH - 2 * margin;
              var cw = canvas.width;
              var ch = canvas.height;
              var pxPerPage = (maxH * cw) / maxW;
              var imgData = canvas.toDataURL("image/jpeg", 0.92);

              if (ch <= pxPerPage + 1) {
                var drawH = (ch / cw) * maxW;
                var y = margin + (maxH - drawH) / 2;
                pdf.addImage(imgData, "JPEG", margin, y, maxW, drawH, undefined, "FAST");
              } else {
                var yPx = 0;
                var first = true;
                while (yPx < ch) {
                  if (!first) {
                    pdf.addPage();
                  }
                  first = false;
                  var sliceH = Math.max(1, Math.min(Math.floor(pxPerPage), ch - yPx));
                  var sliceCanvas = document.createElement("canvas");
                  sliceCanvas.width = cw;
                  sliceCanvas.height = sliceH;
                  var sctx = sliceCanvas.getContext("2d");
                  sctx.fillStyle = "#ffffff";
                  sctx.fillRect(0, 0, cw, sliceH);
                  sctx.drawImage(canvas, 0, yPx, cw, sliceH, 0, 0, cw, sliceH);
                  var sliceData = sliceCanvas.toDataURL("image/jpeg", 0.92);
                  var sliceMmH = (sliceH / cw) * maxW;
                  pdf.addImage(sliceData, "JPEG", margin, margin, maxW, sliceMmH, undefined, "FAST");
                  yPx += sliceH;
                }
              }

              pdf.save(name);
              cleanup();
            })
            .catch(function (err) {
              cleanup();
              alert(err && err.message ? err.message : "Could not create PDF.");
            });
        }

        window.requestAnimationFrame(function () {
          window.requestAnimationFrame(runPdf);
        });
      });
    }

    if (btnSms) {
      btnSms.addEventListener("click", function () {
        if (lastBillOrderId === null || !Number.isFinite(lastBillOrderId)) {
          alert("Open a bill first.");
          return;
        }
        var ctx = getAppContextPath();
        var body = "orderId=" + encodeURIComponent(String(lastBillOrderId));
        btnSms.disabled = true;
        fetch(ctx + "/orders/receipt-sms", {
          method: "POST",
          headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
          body: body,
          credentials: "same-origin",
        })
          .then(function (res) {
            return res.text().then(function (text) {
              var data = null;
              try {
                data = text ? JSON.parse(text) : null;
              } catch (ignore) {
                data = null;
              }
              if (!res.ok) {
                var msg =
                  (data && (data.message || data.error)) ||
                  text ||
                  "Request failed (" + res.status + ")";
                throw new Error(String(msg).replace(/<[^>]+>/g, "").slice(0, 500));
              }
              return data || {};
            });
          })
          .then(function (data) {
            if (data.sent) {
              alert(data.message || "SMS sent.");
              return;
            }
            if (data.fallbackSmsUri) {
              var a = document.createElement("a");
              a.href = data.fallbackSmsUri;
              a.style.display = "none";
              document.body.appendChild(a);
              a.click();
              document.body.removeChild(a);
              if (data.message) {
                window.setTimeout(function () {
                  alert(data.message);
                }, 300);
              }
              return;
            }
            alert(data.message || "Could not send SMS.");
          })
          .catch(function (err) {
            alert(err.message || "Could not send SMS.");
          })
          .then(function () {
            if (btnSms) btnSms.disabled = false;
          });
      });
    }

    rows.forEach(function (row) {
      row.addEventListener("click", function (e) {
        if (e.target.closest(".js-order-actions")) return;
        var orderId = row.getAttribute("data-order-id");
        if (!orderId) return;
        openForOrderId(orderId);
      });
      row.addEventListener("keydown", function (e) {
        if (e.key !== "Enter" && e.key !== " ") return;
        if (e.target.closest(".js-order-actions")) return;
        e.preventDefault();
        var orderId = row.getAttribute("data-order-id");
        if (!orderId) return;
        openForOrderId(orderId);
      });
    });

    closeEls.forEach(function (el) {
      el.addEventListener("click", closeModal);
    });

    document.addEventListener("keydown", function (e) {
      if (e.key === "Escape" && !modal.classList.contains("hidden")) {
        closeModal();
      }
    });
  }

  function parseCurrency(text) {
    if (!text) return 0;
    var s = String(text).replace(/\u00a0/g, " ").trim();
    s = s.replace(/[₹]/g, "").replace(/Rs\.?/gi, "").replace(/\s/g, "");
    s = s.replace(/,/g, "");
    var n = Number(s);
    return Number.isFinite(n) ? n : 0;
  }

  function updateLiveOrderTotal(form) {
    var totalNode = form.querySelector("#liveOrderTotal");
    if (!totalNode) return;
    var total = 0;
    form.querySelectorAll("tbody tr").forEach(function (row) {
      var qtyInput = row.querySelector("input[name^='qty_']");
      var cells = row.querySelectorAll("td");
      if (!qtyInput || cells.length < 2) return;
      var qty = Number(qtyInput.value) || 0;
      var unitAttr = row.getAttribute("data-unit-inr");
      var price =
        unitAttr !== null && unitAttr !== ""
          ? Number(unitAttr)
          : parseCurrency(cells[1].textContent);
      if (!Number.isFinite(price)) {
        price = parseCurrency(cells[1].textContent);
      }
      total += qty * price;
    });
    totalNode.textContent = formatMoney(String(total));
  }

  document.querySelectorAll("form.js-validate-customer").forEach(function (f) {
    f.addEventListener("submit", onSubmitCustomer);
  });
  document.querySelectorAll("form.js-validate-menu-item").forEach(function (f) {
    f.addEventListener("submit", onSubmitMenuItem);
  });
  document.querySelectorAll("form.js-validate-order").forEach(function (f) {
    f.addEventListener("submit", onSubmitOrder);
    f.querySelectorAll("input[name^='qty_']").forEach(function (inp) {
      inp.addEventListener("input", function () {
        updateLiveOrderTotal(f);
      });
      inp.addEventListener("change", function () {
        updateLiveOrderTotal(f);
      });
    });
    updateLiveOrderTotal(f);
  });

  wireCustomerUpdateButtons();
  wireMenuModal();
  wireMenuTabs();
  wireOrderBillModal();
})();
