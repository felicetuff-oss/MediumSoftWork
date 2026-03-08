(function () {
  if (!window.APP_CONFIG || !window.App) {
    return;
  }

  var loadForm = document.getElementById("bookedit-load-form");
  var editForm = document.getElementById("bookedit-form");
  var messageElement = document.getElementById("bookedit-message");
  var categorySelect = document.getElementById("edit-category");
  var bookIdInput = document.getElementById("edit-book-id");
  var loadButton = document.getElementById("bookedit-load-button");
  var saveButton = document.getElementById("bookedit-save-button");
  var disableButton = document.getElementById("bookedit-disable-button");
  var deleteButton = document.getElementById("bookedit-delete-button");
  var state = {
    bookId: ""
  };

  if (!loadForm || !editForm || !categorySelect) {
    return;
  }

  bindEvents();
  initializePage();

  function bindEvents() {
    loadForm.addEventListener("submit", function (event) {
      event.preventDefault();
      loadBook();
    });

    editForm.addEventListener("submit", async function (event) {
      event.preventDefault();

      var payload = collectPayload();
      if (!payload) {
        return;
      }

      saveButton.disabled = true;
      window.App.setMessage(messageElement, "正在保存图书信息...", "");

      try {
        var response = await window.App.request(window.APP_CONFIG.endpoints.books + "/" + encodeURIComponent(state.bookId), {
          method: "PUT",
          body: payload
        });

        window.App.setMessage(messageElement, window.App.readMessage(response) || "图书信息已保存。", "success");
        await loadBook();
      } catch (error) {
        window.App.setMessage(messageElement, error.message || "保存失败。", "error");
      } finally {
        saveButton.disabled = false;
      }
    });

    disableButton.addEventListener("click", async function () {
      if (!ensureBookId()) {
        return;
      }

      disableButton.disabled = true;
      window.App.setMessage(messageElement, "正在下架图书...", "");

      try {
        var response = await window.App.request(
          window.APP_CONFIG.endpoints.books + "/" + encodeURIComponent(state.bookId) + "/disable",
          { method: "PATCH" }
        );
        window.App.setMessage(messageElement, window.App.readMessage(response) || "图书已下架。", "success");
        await loadBook();
      } catch (error) {
        window.App.setMessage(messageElement, error.message || "下架失败。", "error");
      } finally {
        disableButton.disabled = false;
      }
    });

    deleteButton.addEventListener("click", async function () {
      if (!ensureBookId()) {
        return;
      }

      if (!window.confirm("确认删除这本图书吗？")) {
        return;
      }

      deleteButton.disabled = true;
      window.App.setMessage(messageElement, "正在删除图书...", "");

      try {
        var response = await window.App.request(window.APP_CONFIG.endpoints.books + "/" + encodeURIComponent(state.bookId), {
          method: "DELETE"
        });

        state.bookId = "";
        bookIdInput.value = "";
        editForm.reset();
        window.App.setMessage(messageElement, window.App.readMessage(response) || "图书已删除。", "success");
      } catch (error) {
        window.App.setMessage(messageElement, error.message || "删除失败。", "error");
      } finally {
        deleteButton.disabled = false;
      }
    });
  }

  async function initializePage() {
    var params = new URLSearchParams(window.location.search);
    // 列表带 id
    state.bookId = params.get("id") || "";
    bookIdInput.value = state.bookId;

    try {
      await loadCategories();
      if (state.bookId) {
        await loadBook();
      }
    } catch (error) {
      window.App.setMessage(messageElement, error.message || "页面初始化失败。", "error");
    }
  }

  async function loadCategories() {
    var payload = await window.App.request(window.APP_CONFIG.endpoints.categories);
    var categories = window.App.readData(payload) || [];

    categorySelect.innerHTML = '<option value="">请选择分类</option>' + categories.map(function (category) {
      return '<option value="' + window.App.escapeHtml(category.id) + '">' + window.App.escapeHtml(category.name) + "</option>";
    }).join("");
  }

  async function loadBook() {
    state.bookId = bookIdInput.value.trim();
    if (!ensureBookId()) {
      return;
    }

    loadButton.disabled = true;
    window.App.setMessage(messageElement, "正在加载图书信息...", "");

    try {
      var payload = await window.App.request(window.APP_CONFIG.endpoints.books + "/" + encodeURIComponent(state.bookId));
      var book = window.App.readData(payload) || {};

      // 直接吃后端字段
      fillForm(book);
      window.App.setMessage(messageElement, window.App.readMessage(payload) || "图书信息已加载。", "success");
    } catch (error) {
      window.App.setMessage(messageElement, error.message || "图书信息加载失败。", "error");
    } finally {
      loadButton.disabled = false;
    }
  }

  function fillForm(book) {
    editForm.title.value = window.App.toText(book.title);
    editForm.author.value = window.App.toText(book.author);
    editForm.publisher.value = window.App.toText(book.publisher);
    editForm.isbn.value = window.App.toText(book.isbn);
    editForm.categoryId.value = book.categoryId === null || book.categoryId === undefined ? "" : String(book.categoryId);
    editForm.stock.value = book.stock ?? 0;
    editForm.status.value = window.App.toText(book.status);
    editForm.description.value = window.App.toText(book.description);
  }

  function collectPayload() {
    state.bookId = bookIdInput.value.trim();
    if (!ensureBookId()) {
      return null;
    }

    var title = editForm.title.value.trim();
    var author = editForm.author.value.trim();

    if (!title || !author) {
      window.App.setMessage(messageElement, "图书 ID、书名和作者不能为空。", "error");
      return null;
    }

    // 表单原样回传
    return {
      title: title,
      author: author,
      publisher: emptyToNull(editForm.publisher.value),
      isbn: emptyToNull(editForm.isbn.value),
      categoryId: editForm.categoryId.value ? Number(editForm.categoryId.value) : null,
      stock: Number(editForm.stock.value || 0),
      status: emptyToNull(editForm.status.value),
      description: emptyToNull(editForm.description.value)
    };
  }

  function ensureBookId() {
    if (!state.bookId) {
      window.App.setMessage(messageElement, "请先输入图书 ID。", "error");
      return false;
    }
    return true;
  }

  function emptyToNull(value) {
    var text = String(value || "").trim();
    return text || null;
  }
})();
