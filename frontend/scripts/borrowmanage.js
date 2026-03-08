(function () {
  if (!window.APP_CONFIG || !window.App) {
    return;
  }

  var messageElement = document.getElementById("borrow-message");
  var tableBody = document.getElementById("borrow-table-body");
  var addForm = document.getElementById("borrow-add-form");
  var searchForm = document.getElementById("borrow-search-form");
  var readerIdInput = document.getElementById("borrow-reader-id");
  var bookIdInput = document.getElementById("borrow-book-id");
  var statusSelect = document.getElementById("search-status");
  var searchReaderIdInput = document.getElementById("search-reader-id");
  var resetButton = document.getElementById("reset-search-button");

  if (!tableBody || !addForm || !searchForm) {
    return;
  }

  bindEvents();
  loadBorrows();

  function bindEvents() {
    addForm.addEventListener("submit", async function (event) {
      event.preventDefault();

      // 暂时录 id
      var readerId = Number(readerIdInput.value.trim());
      var bookId = Number(bookIdInput.value.trim());

      if (!readerId || !bookId) {
        window.App.setMessage(messageElement, "读者 ID 和图书 ID 不能为空。", "error");
        return;
      }

      try {
        var response = await window.App.request(window.APP_CONFIG.endpoints.borrows, {
          method: "POST",
          body: {
            readerId: readerId,
            bookId: bookId
          }
        });

        addForm.reset();
        window.App.setMessage(messageElement, window.App.readMessage(response) || "借书成功。", "success");
        await loadBorrows();
      } catch (error) {
        window.App.setMessage(messageElement, error.message || "借书失败。", "error");
      }
    });

    searchForm.addEventListener("submit", function (event) {
      event.preventDefault();
      loadBorrows();
    });

    resetButton.addEventListener("click", function () {
      statusSelect.value = "";
      searchReaderIdInput.value = "";
      loadBorrows();
    });

    tableBody.addEventListener("click", async function (event) {
      var button = event.target;
      if (!button || button.tagName !== "BUTTON") {
        return;
      }

      var borrowId = button.getAttribute("data-id");
      if (!borrowId) {
        return;
      }

      if (!window.confirm("确认办理还书吗？")) {
        return;
      }

      try {
        var response = await window.App.request(
          window.APP_CONFIG.endpoints.borrows + "/" + encodeURIComponent(borrowId) + "/return",
          { method: "POST" }
        );

        window.App.setMessage(messageElement, window.App.readMessage(response) || "还书成功。", "success");
        await loadBorrows();
      } catch (error) {
        window.App.setMessage(messageElement, error.message || "还书失败。", "error");
      }
    });
  }

  async function loadBorrows() {
    window.App.setMessage(messageElement, "正在加载借阅记录...", "");

    try {
      var query = new URLSearchParams();
      if (statusSelect.value) {
        query.set("status", statusSelect.value);
      }
      if (searchReaderIdInput.value.trim()) {
        query.set("readerId", searchReaderIdInput.value.trim());
      }

      // 状态跟后端
      var endpoint = window.APP_CONFIG.endpoints.borrows + (query.toString() ? "?" + query.toString() : "");
      var payload = await window.App.request(endpoint);
      var borrows = window.App.readData(payload) || [];

      renderBorrows(borrows);
      window.App.setMessage(messageElement, window.App.readMessage(payload) || "借阅记录加载完成。", "success");
    } catch (error) {
      renderBorrows([]);
      window.App.setMessage(messageElement, error.message || "借阅记录加载失败。", "error");
    }
  }

  function renderBorrows(borrows) {
    if (!Array.isArray(borrows) || !borrows.length) {
      tableBody.innerHTML = '<tr><td colspan="7" class="empty-cell">暂无借阅记录</td></tr>';
      return;
    }

    // 逾期也能还
    tableBody.innerHTML = borrows.map(function (borrow) {
      var statusText = readBorrowStatus(borrow.status);
      var canReturn = borrow.status === "BORROWED" || borrow.status === "OVERDUE";

      return (
        "<tr>" +
        "<td>" + window.App.escapeHtml(borrow.id) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.toText(borrow.bookName, "--")) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.toText(borrow.readerName, "--")) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.formatDateTime(borrow.borrowDate)) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.formatDateTime(borrow.dueDate)) + "</td>" +
        "<td>" + window.App.escapeHtml(statusText) + "</td>" +
        "<td>" + (canReturn
          ? '<button type="button" data-id="' + window.App.escapeHtml(borrow.id) + '">办理还书</button>'
          : "--") + "</td>" +
        "</tr>"
      );
    }).join("");
  }

  function readBorrowStatus(status) {
    if (status === "BORROWED") {
      return "借阅中";
    }
    if (status === "RETURNED") {
      return "已归还";
    }
    if (status === "OVERDUE") {
      return "已逾期";
    }
    return window.App.toText(status, "--");
  }
})();
