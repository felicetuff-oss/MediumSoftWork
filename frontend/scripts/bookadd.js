(function () {
  if (!window.APP_CONFIG || !window.App) {
    return;
  }

  var form = document.getElementById("bookadd-form");
  var messageElement = document.getElementById("bookadd-message");
  var categorySelect = document.getElementById("book-category");
  var submitButton = document.getElementById("bookadd-submit-button");
  var resetButton = document.getElementById("bookadd-reset-button");

  if (!form || !categorySelect) {
    return;
  }

  bindEvents();
  loadCategories();

  function bindEvents() {
    form.addEventListener("submit", async function (event) {
      event.preventDefault();

      var payload = collectPayload();
      if (!payload) {
        return;
      }

      submitButton.disabled = true;
      window.App.setMessage(messageElement, "正在提交图书信息...", "");

      try {
        var response = await window.App.request(window.APP_CONFIG.endpoints.books, {
          method: "POST",
          body: payload
        });

        form.reset();
        window.App.setMessage(messageElement, window.App.readMessage(response) || "图书新增成功。", "success");
      } catch (error) {
        window.App.setMessage(messageElement, error.message || "图书新增失败。", "error");
      } finally {
        submitButton.disabled = false;
      }
    });

    resetButton.addEventListener("click", function () {
      form.reset();
      window.App.setMessage(messageElement, "", "");
    });
  }

  async function loadCategories() {
    try {
      var payload = await window.App.request(window.APP_CONFIG.endpoints.categories);
      var categories = window.App.readData(payload) || [];

      categorySelect.innerHTML = '<option value="">请选择分类</option>' + categories.map(function (category) {
        return '<option value="' + window.App.escapeHtml(category.id) + '">' + window.App.escapeHtml(category.name) + "</option>";
      }).join("");
    } catch (error) {
      categorySelect.innerHTML = '<option value="">请选择分类</option>';
      window.App.setMessage(messageElement, error.message || "分类列表加载失败。", "error");
    }
  }

  function collectPayload() {
    var title = form.title.value.trim();
    var author = form.author.value.trim();

    if (!title || !author) {
      window.App.setMessage(messageElement, "书名和作者不能为空。", "error");
      return null;
    }

    return {
      title: title,
      author: author,
      publisher: emptyToNull(form.publisher.value),
      isbn: emptyToNull(form.isbn.value),
      categoryId: form.categoryId.value ? Number(form.categoryId.value) : null,
      stock: Number(form.stock.value || 0),
      description: emptyToNull(form.description.value)
    };
  }

  function emptyToNull(value) {
    var text = String(value || "").trim();
    return text || null;
  }
})();
