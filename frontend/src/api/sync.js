import http from "../utils/request";

export function triggerSync() {
  return http.post("/sync/trigger");
}

export function syncTaskPage(params) {
  return http.get("/sync/page", { params });
}
