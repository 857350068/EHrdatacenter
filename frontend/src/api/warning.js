import http from "../utils/request";

export function warningList(params) {
  return http.get("/warning/list", { params });
}

export function handleWarning(id, payload) {
  return http.post(`/warning/${id}/handle`, payload);
}
