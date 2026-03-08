(function () {
  if (!window.APP_CONFIG || !window.App) {
    return;
  }

  var messageElement = document.getElementById("reader-message");
  var tableBody = document.getElementById("reader-table-body");
  var addForm = document.getElementById("reader-add-form");
  var editForm = document.getElementById("reader-edit-form");
  var searchForm = document.getElementById("reader-search-form");
  var nameInput = document.getElementById("new-reader-name");
  var phoneInput = document.getElementById("new-reader-phone");
  var editSection = document.getElementById("reader-edit-section");
  var editIdInput = document.getElementById("edit-reader-id");
  var editNameInput = document.getElementById("edit-reader-name");
  var editPhoneInput = document.getElementById("edit-reader-phone");
  var cancelEditButton = document.getElementById("cancel-reader-edit-button");
  var keywordInput = document.getElementById("search-keyword");
  var resetButton = document.getElementById("reset-search-button");

  if (!tableBody || !addForm || !editForm || !searchForm) {
    return;
  }

  bindEvents();
  loadReaders("");

  function bindEvents() {
    addForm.addEventListener("submit", async function (event) {
      event.preventDefault();

      var name = nameInput.value.trim();
      var phone = phoneInput.value.trim();
      if (!name || !phone) {
        window.App.setMessage(messageElement, "姓名和联系电话不能为空。", "error");
        return;
      }

      try {
        var response = await window.App.request(window.APP_CONFIG.endpoints.readers, {
          method: "POST",
          body: {
            name: name,
            phone: phone
          }
        });

        addForm.reset();
        window.App.setMessage(messageElement, window.App.readMessage(response) || "读者新增成功。", "success");
        await loadReaders(keywordInput.value.trim());
      } catch (error) {
        window.App.setMessage(messageElement, error.message || "读者新增失败。", "error");
      }
    });

    editForm.addEventListener("submit", async function (event) {
      event.preventDefault();

      var id = editIdInput.value.trim();
      var name = editNameInput.value.trim();
      var phone = editPhoneInput.value.trim();
      if (!id || !name || !phone) {
        window.App.setMessage(messageElement, "请先选择读者并填写完整信息。", "error");
        return;
      }

      try {
        var response = await window.App.request(window.APP_CONFIG.endpoints.readers + "/" + encodeURIComponent(id), {
          method: "PUT",
          body: {
            name: name,
            phone: phone
          }
        });

        resetEditForm();
        window.App.setMessage(messageElement, window.App.readMessage(response) || "读者信息已更新。", "success");
        await loadReaders(keywordInput.value.trim());
      } catch (error) {
        window.App.setMessage(messageElement, error.message || "读者修改失败。", "error");
      }
    });

    searchForm.addEventListener("submit", function (event) {
      event.preventDefault();
      loadReaders(keywordInput.value.trim());
    });

    resetButton.addEventListener("click", function () {
      keywordInput.value = "";
      loadReaders("");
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
        editSection.hidden = false;
        editIdInput.value = id;
        editNameInput.value = button.getAttribute("data-name") || "";
        editPhoneInput.value = button.getAttribute("data-phone") || "";
        editNameInput.focus();
        return;
      }

      if (action === "toggle") {
        var currentStatus = button.getAttribute("data-status") || "";
        var endpoint = currentStatus === "正常" ? "/disable" : "/enable";

        try {
          var toggleResponse = await window.App.request(
            window.APP_CONFIG.endpoints.readers + "/" + encodeURIComponent(id) + endpoint,
            { method: "POST" }
          );

          window.App.setMessage(messageElement, window.App.readMessage(toggleResponse) || "读者状态已更新。", "success");
          await loadReaders(keywordInput.value.trim());
        } catch (error) {
          window.App.setMessage(messageElement, error.message || "读者状态更新失败。", "error");
        }

        return;
      }

      if (action === "delete") {
        if (!window.confirm("确认删除这个读者吗？")) {
          return;
        }

        try {
          var deleteResponse = await window.App.request(window.APP_CONFIG.endpoints.readers + "/" + encodeURIComponent(id), {
            method: "DELETE"
          });

          resetEditForm();
          window.App.setMessage(messageElement, window.App.readMessage(deleteResponse) || "读者已删除。", "success");
          await loadReaders(keywordInput.value.trim());
        } catch (error) {
          window.App.setMessage(messageElement, error.message || "读者删除失败。", "error");
        }
      }
    });
  }

  async function loadReaders(keyword) {
    window.App.setMessage(messageElement, "正在加载读者列表...", "");

    try {
      // keyword 查姓名/电话
      var endpoint = window.APP_CONFIG.endpoints.readers + (keyword ? "?keyword=" + encodeURIComponent(keyword) : "");
      var payload = await window.App.request(endpoint);
      var readers = window.App.readData(payload) || [];

      renderReaders(readers);
      window.App.setMessage(messageElement, window.App.readMessage(payload) || "读者列表加载完成。", "success");
    } catch (error) {
      renderReaders([]);
      window.App.setMessage(messageElement, error.message || "读者列表加载失败。", "error");
    }
  }

  function renderReaders(readers) {
    if (!Array.isArray(readers) || !readers.length) {
      tableBody.innerHTML = '<tr><td colspan="5" class="empty-cell">暂无读者数据</td></tr>';
      return;
    }

    // 开关直接点
    tableBody.innerHTML = readers.map(function (reader) {
      var isEnabled = reader.status === "正常";

      return (
        "<tr>" +
        "<td>" + window.App.escapeHtml(reader.id) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.toText(reader.name, "--")) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.toText(reader.phone, "--")) + "</td>" +
        "<td>" + window.App.escapeHtml(window.App.toText(reader.status, "--")) + "</td>" +
        '<td><div class="table-actions">' +
        '<button type="button" data-action="edit" data-id="' + window.App.escapeHtml(reader.id) + '" data-name="' + window.App.escapeHtml(reader.name) + '" data-phone="' + window.App.escapeHtml(reader.phone) + '">修改</button>' +
        '<button type="button" data-action="toggle" data-id="' + window.App.escapeHtml(reader.id) + '" data-status="' + window.App.escapeHtml(reader.status) + '"' +
        (isEnabled ? ' class="danger-button"' : "") + ">" + (isEnabled ? "禁用" : "启用") + "</button>" +
        '<button type="button" class="danger-button" data-action="delete" data-id="' + window.App.escapeHtml(reader.id) + '">删除</button>' +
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
