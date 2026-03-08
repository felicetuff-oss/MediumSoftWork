(function () {
  if (!window.APP_CONFIG || !window.App) {
    return;
  }

  var form = document.getElementById("books-filter-form");
  var keywordInput = document.getElementById("search-keyword");
  var categorySelect = document.getElementById("category-filter");
  var resetButton = document.getElementById("reset-filter-button");
  var messageElement = document.getElementById("books-message");
  var tableBody = document.getElementById("books-table-body");
  var prevPageButton = document.getElementById("prev-page-button");
  var nextPageButton = document.getElementById("next-page-button");
  var paginationInfo = document.getElementById("pagination-info");
  var state = {
    page: 1,
    pageSize: 10,
    totalPages: 1
  };

  if (!form || !categorySelect || !tableBody) {
    return;
  }

  bindEvents();
  initializePage();

  function bindEvents() {
    form.addEventListener("submit", function (event) {
      event.preventDefault();
      state.page = 1;
      loadBooks();
    });

    resetButton.addEventListener("click", function () {
      form.reset();
      state.page = 1;
      loadBooks();
    });

    prevPageButton.addEventListener("click", function () {
      if (state.page > 1) {
        state.page -= 1;
        loadBooks();
      }
    });

    nextPageButton.addEventListener("click", function () {
      if (state.page < state.totalPages) {
        state.page += 1;
        loadBooks();
      }
    });

    tableBody.addEventListener("click", function (event) {
      var button = event.target;
      if (!button || button.tagName !== "BUTTON") {
        return;
      }

      var bookId = button.getAttribute("data-id");
      if (bookId) {
        window.location.href = "./bookedit.html?id=" + encodeURIComponent(bookId);
      }
    });
  }

  async function initializePage() {
    window.App.setMessage(messageElement, "正在加载图书列表...", "");

    try {
      await loadCategories();
      await loadBooks();
    } catch (error) {
      renderBooks([]);
      updatePagination(1, 1, 0);
      window.App.setMessage(messageElement, error.message || "图书列表加载失败。", "error");
    }
  }

  async function loadCategories() {
    var payload = await window.App.request(window.APP_CONFIG.endpoints.categories);
    var categories = window.App.readData(payload) || [];

    // 分类传 id
    categorySelect.innerHTML = '<option value="">全部分类</option>' + categories.map(function (category) {
      return '<option value="' + window.App.escapeHtml(category.id) + '">' + window.App.escapeHtml(category.name) + "</option>";
    }).join("");
  }

  async function loadBooks() {
    window.App.setMessage(messageElement, "正在加载图书列表...", "");

    try {
      var query = new URLSearchParams();
      var keyword = keywordInput.value.trim();
      var category = categorySelect.value;

      if (keyword) {
        query.set("keyword", keyword);
      }
      if (category) {
        query.set("category", category);
      }

      // 分页前端控
      query.set("page", state.page);
      query.set("pageSize", state.pageSize);

      var payload = await window.App.request(window.APP_CONFIG.endpoints.books + "?" + query.toString());
      var data = window.App.readData(payload) || {};

      renderBooks(Array.isArray(data.items) ? data.items : []);
      updatePagination(data.page || state.page, data.pages || 1, data.total || 0);
      window.App.setMessage(messageElement, window.App.readMessage(payload) || "图书列表加载完成。", "success");
    } catch (error) {
      renderBooks([]);
      updatePagination(state.page, state.totalPages, 0);
      window.App.setMessage(messageElement, error.message || "图书列表加载失败。", "error");
    }
  }

  function renderBooks(items) {
    if (!items.length) {
      tableBody.innerHTML = '<tr><td colspan="7" class="empty-cell">暂无图书数据</td></tr>';
      return;
    }

    // 先都进编辑
    tableBody.innerHTML = items.map(function (item) {
      return (
        "<tr>" +
        "<td>" + window.App.escapeHtml(window.App.toText(item.title, "--")) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.toText(item.author, "--")) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.toText(item.categoryName, "--")) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.toText(item.isbn, "--")) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.toText(item.stock, "0")) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.toText(item.status, "--")) + "</td>" +
        '<td><div class="table-actions">' +
        '<button type="button" data-id="' + window.App.escapeHtml(item.id) + '">编辑</button>' +
        "</div></td>" +
        "</tr>"
      );
    }).join("");
  }

  function updatePagination(page, totalPages, total) {
    state.page = window.App.toPositiveInteger(page, 1);
    state.totalPages = window.App.toPositiveInteger(totalPages, 1);
    paginationInfo.textContent = "第 " + state.page + " 页 / 共 " + state.totalPages + " 页（共 " + total + " 条）";
    prevPageButton.disabled = state.page <= 1;
    nextPageButton.disabled = state.page >= state.totalPages;
  }
})();
