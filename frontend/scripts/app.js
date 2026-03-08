(function () {
  if (!window.APP_CONFIG) {
    return;
  }

  function getToken() {
    return localStorage.getItem(window.APP_CONFIG.tokenStorageKey) || "";
  }

  function setToken(token) {
    localStorage.setItem(window.APP_CONFIG.tokenStorageKey, token);
  }

  function clearToken() {
    localStorage.removeItem(window.APP_CONFIG.tokenStorageKey);
  }

  function getApiUrl(endpoint) {
    return window.APP_CONFIG.apiBaseUrl + endpoint;
  }

  async function request(endpoint, options) {
    var settings = options || {};
    var headers = Object.assign({}, settings.headers);
    var body = settings.body;
    var token = getToken();

    // 默认带 token
    if (settings.auth !== false && token) {
      headers.Authorization = "Bearer " + token;
    }

    if (body !== undefined && body !== null) {
      headers["Content-Type"] = "application/json";
      body = JSON.stringify(body);
    }

    var response = await fetch(getApiUrl(endpoint), {
      method: settings.method || "GET",
      headers: headers,
      body: body
    });
    var payload = await readJsonSafely(response);

    // 401 即清
    if (response.status === 401) {
      clearToken();
    }

    if (!response.ok) {
      throw new Error(readMessage(payload) || "请求失败");
    }

    return payload;
  }

  function readData(payload) {
    if (!payload || typeof payload !== "object") {
      return null;
    }

    // 统一拆 data
    return payload.data === undefined ? null : payload.data;
  }

  function readMessage(payload) {
    if (!payload || typeof payload !== "object") {
      return "";
    }

    return typeof payload.message === "string" ? payload.message : "";
  }

  async function readJsonSafely(response) {
    try {
      return await response.json();
    } catch (error) {
      return null;
    }
  }

  function setMessage(element, text, type) {
    if (!element) {
      return;
    }

    element.textContent = text || "";
    element.className = "message" + (type ? " " + type : "");
  }

  function escapeHtml(value) {
    return String(value)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function toText(value, fallback) {
    if (value === null || value === undefined) {
      return fallback || "";
    }

    var text = String(value).trim();
    return text || (fallback || "");
  }

  function toPositiveInteger(value, fallback) {
    var number = Number(value);
    if (Number.isInteger(number) && number > 0) {
      return number;
    }
    return fallback;
  }

  function formatDateTime(value) {
    if (!value) {
      return "--";
    }

    // 补 T
    var normalized = String(value).replace(" ", "T");
    var date = new Date(normalized);
    if (Number.isNaN(date.getTime())) {
      return String(value);
    }

    return date.toLocaleString("zh-CN", { hour12: false });
  }

  window.App = {
    clearToken: clearToken,
    escapeHtml: escapeHtml,
    formatDateTime: formatDateTime,
    getApiUrl: getApiUrl,
    getToken: getToken,
    readData: readData,
    readMessage: readMessage,
    request: request,
    setMessage: setMessage,
    setToken: setToken,
    toPositiveInteger: toPositiveInteger,
    toText: toText
  };
})();
