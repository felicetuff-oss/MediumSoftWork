(function () {
  if (!window.APP_CONFIG || !window.App) {
    return;
  }

  var messageElement = document.getElementById("dashboard-message");
  var recordsBody = document.getElementById("recent-records-body");
  var statElements = {
    totalBooks: document.getElementById("stat-total-books"),
    inStock: document.getElementById("stat-in-stock"),
    borrowed: document.getElementById("stat-borrowed"),
    readers: document.getElementById("stat-readers")
  };

  if (!recordsBody) {
    return;
  }

  loadDashboard();

  async function loadDashboard() {
    window.App.setMessage(messageElement, "正在加载首页数据...", "");

    try {
      var results = await Promise.all([
        window.App.request(window.APP_CONFIG.endpoints.dashboardSummary),
        window.App.request(window.APP_CONFIG.endpoints.recentBorrows)
      ]);

      renderSummary(window.App.readData(results[0]) || {});
      renderRecords(window.App.readData(results[1]) || []);
      window.App.setMessage(messageElement, "首页数据已更新。", "success");
    } catch (error) {
      renderSummary({});
      renderRecords([]);
      window.App.setMessage(messageElement, error.message || "首页数据加载失败。", "error");
    }
  }

  function renderSummary(summary) {
    statElements.totalBooks.textContent = summary.totalBooks ?? 0;
    statElements.inStock.textContent = summary.inStock ?? 0;
    statElements.borrowed.textContent = summary.borrowed ?? 0;
    statElements.readers.textContent = summary.readers ?? 0;
  }

  function renderRecords(records) {
    if (!Array.isArray(records) || !records.length) {
      recordsBody.innerHTML = '<tr><td colspan="4" class="empty-cell">暂无借阅记录</td></tr>';
      return;
    }

    recordsBody.innerHTML = records.map(function (record) {
      return (
        "<tr>" +
        "<td>" + window.App.escapeHtml(window.App.toText(record.bookName, "--")) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.toText(record.readerName, "--")) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.formatDateTime(record.borrowDate)) + "</td>" +
        "<td>" + window.App.escapeHtml(readBorrowStatus(record.status)) + "</td>" +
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
