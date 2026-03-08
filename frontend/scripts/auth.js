(function () {
  if (!window.APP_CONFIG || !window.App) {
    return;
  }

  var isLoginPage = /[\\/]index\.html$/i.test(window.location.pathname);
  var logoutButton = document.getElementById("logout-button");

  if (!window.App.getToken() && !isLoginPage) {
    window.location.href = "./index.html";
    return;
  }

  if (logoutButton) {
    logoutButton.addEventListener("click", function () {
      window.App.clearToken();
      window.location.href = "./index.html";
    });
  }
})();
