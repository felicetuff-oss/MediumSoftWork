(function () {
  if (!window.APP_CONFIG || !window.App) {
    return;
  }

  var messageElement = document.getElementById("category-message");
  var tableBody = document.getElementById("category-table-body");
  var addForm = document.getElementById("category-add-form");
  var nameInput = document.getElementById("new-category-name");
  var editSection = document.getElementById("category-edit-section");
  var editForm = document.getElementById("category-edit-form");
  var editIdInput = document.getElementById("edit-category-id");
  var editNameInput = document.getElementById("edit-category-name");
  var cancelEditButton = document.getElementById("cancel-category-edit-button");

  if (!tableBody || !addForm || !editForm) {
    return;
  }

  bindEvents();
  loadCategories();

  function bindEvents() {
    addForm.addEventListener("submit", async function (event) {
      event.preventDefault();

      var name = nameInput.value.trim();
      if (!name) {
        window.App.setMessage(messageElement, "分类名称不能为空。", "error");
        return;
      }

      try {
        var response = await window.App.request(window.APP_CONFIG.endpoints.categories, {
          method: "POST",
          body: { name: name }
        });

        // 成功就整表刷
        nameInput.value = "";
        window.App.setMessage(messageElement, window.App.readMessage(response) || "分类新增成功。", "success");
        await loadCategories();
      } catch (error) {
        window.App.setMessage(messageElement, error.message || "分类新增失败。", "error");
      }
    });

    editForm.addEventListener("submit", async function (event) {
      event.preventDefault();

      var id = editIdInput.value.trim();
      var name = editNameInput.value.trim();
      if (!id || !name) {
        window.App.setMessage(messageElement, "请先选择分类并填写名称。", "error");
        return;
      }

      try {
        var response = await window.App.request(window.APP_CONFIG.endpoints.categories + "/" + encodeURIComponent(id), {
          method: "PUT",
          body: { name: name }
        });

        resetEditForm();
        window.App.setMessage(messageElement, window.App.readMessage(response) || "分类修改成功。", "success");
        await loadCategories();
      } catch (error) {
        window.App.setMessage(messageElement, error.message || "分类修改失败。", "error");
      }
    });

    cancelEditButton.addEventListener("click", function () {
      resetEditForm();
      window.App.setMessage(messageElement, "", "");
    });

    tableBody.addEventListener("click", async function (event) {
      var button = event.target;
      if (!button || button.tagName !== "BUTTON") {
        return;
      }

      var action = button.getAttribute("data-action");
      var id = button.getAttribute("data-id");
      if (!action || !id) {
        return;
      }

      if (action === "edit") {
        // 先表内改
        editSection.hidden = false;
        editIdInput.value = id;
        editNameInput.value = button.getAttribute("data-name") || "";
        editNameInput.focus();
        return;
      }

      if (action === "delete") {
        if (!window.confirm("确认删除这个分类吗？")) {
          return;
        }

        try {
          var response = await window.App.request(window.APP_CONFIG.endpoints.categories + "/" + encodeURIComponent(id), {
            method: "DELETE"
          });

          resetEditForm();
          window.App.setMessage(messageElement, window.App.readMessage(response) || "分类删除成功。", "success");
          await loadCategories();
        } catch (error) {
          window.App.setMessage(messageElement, error.message || "分类删除失败。", "error");
        }
      }
    });
  }

  async function loadCategories() {
    window.App.setMessage(messageElement, "正在加载分类列表...", "");

    try {
      var payload = await window.App.request(window.APP_CONFIG.endpoints.categories);
      var categories = window.App.readData(payload) || [];

      renderCategories(categories);
      window.App.setMessage(messageElement, window.App.readMessage(payload) || "分类列表加载完成。", "success");
    } catch (error) {
      renderCategories([]);
      window.App.setMessage(messageElement, error.message || "分类列表加载失败。", "error");
    }
  }

  function renderCategories(categories) {
    if (!Array.isArray(categories) || !categories.length) {
      tableBody.innerHTML = '<tr><td colspan="3" class="empty-cell">暂无分类数据</td></tr>';
      return;
    }

    tableBody.innerHTML = categories.map(function (category) {
      return (
        "<tr>" +
        "<td>" + window.App.escapeHtml(category.id) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.toText(category.name, "--")) + "</td>" +
        '<td><div class="table-actions">' +
        '<button type="button" data-action="edit" data-id="' + window.App.escapeHtml(category.id) + '" data-name="' + window.App.escapeHtml(category.name) + '">修改</button>' +
        '<button type="button" class="danger-button" data-action="delete" data-id="' + window.App.escapeHtml(category.id) + '">删除</button>' +
        "</div></td>" +
        "</tr>"
      );
    }).join("");
  }

  function resetEditForm() {
    editForm.reset();
    editIdInput.value = "";
    editSection.hidden = true;
  }
})();
