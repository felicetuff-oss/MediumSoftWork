(function () {
  if (!window.APP_CONFIG || !window.App) {
    return;
  }

  var form = document.getElementById("login-form");
  var usernameInput = document.getElementById("username");
  var passwordInput = document.getElementById("password");
  var submitButton = document.getElementById("submit-button");
  var messageElement = document.getElementById("message");

  if (!form) {
    return;
  }

  if (window.App.getToken()) {
    window.location.href = "./dashboard.html";
    return;
  }

  form.addEventListener("submit", async function (event) {
    event.preventDefault();

    var username = usernameInput.value.trim();
    var password = passwordInput.value;

    if (!username || !password) {
      window.App.setMessage(messageElement, "请输入账号和密码。", "error");
      return;
    }

    submitButton.disabled = true;
    window.App.setMessage(messageElement, "正在登录...", "");

    try {
      var payload = await window.App.request(window.APP_CONFIG.endpoints.login, {
        method: "POST",
        auth: false,
        body: {
          username: username,
          password: password
        }
      });
      var data = window.App.readData(payload) || {};
      var token = typeof data.token === "string" ? data.token : "";

      if (!token) {
        throw new Error("登录成功，但未返回 token。");
      }

      window.App.setToken(token);
      window.App.setMessage(messageElement, window.App.readMessage(payload) || "登录成功。", "success");
      window.location.href = "./dashboard.html";
    } catch (error) {
      window.App.setMessage(messageElement, error.message || "登录失败，请稍后重试。", "error");
    } finally {
      submitButton.disabled = false;
    }
  });
})();
