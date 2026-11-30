(function (global) {
  const isHttpOrigin =
    window.location.protocol === "http:" || window.location.protocol === "https:";
  const isLiveServer = ["5500", "5501", "5173", "3000"].includes(window.location.port);

  const API_BASE = isHttpOrigin && !isLiveServer ? "" : "http://localhost:8080";

  async function apiRequest(path, options = {}) {
    const config = {
      headers: {
        "Content-Type": "application/json",
        ...(options.headers || {})
      },
      ...options
    };

    const response = await fetch(`${API_BASE}${path}`, config);
    const contentType = response.headers.get("content-type") || "";
    const isJson = contentType.includes("application/json");
    const payload = isJson ? await response.json() : null;

    if (!response.ok) {
      let message = (payload && payload.message) || `Request failed with status ${response.status}`;
      if (payload && payload.validationErrors) {
        const details = Object.entries(payload.validationErrors)
          .map(([field, err]) => `${field}: ${err}`)
          .join("; ");
        if (details) {
          message = `${message} (${details})`;
        }
      }
      const error = new Error(message);
      error.status = response.status;
      error.payload = payload;
      throw error;
    }

    return payload;
  }

  global.ReliefApi = {
    API_BASE,
    request: apiRequest,
    get: (path) => apiRequest(path, { method: "GET" }),
    post: (path, body) => apiRequest(path, { method: "POST", body: JSON.stringify(body ?? {}) }),
    patch: (path, body) => apiRequest(path, { method: "PATCH", body: JSON.stringify(body ?? {}) }),
    del: (path) => apiRequest(path, { method: "DELETE" })
  };
})(window);
