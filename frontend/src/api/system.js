import http from "../utils/request";

export function operationLogPage(params) {
  return http.get("/system/log/page", { params });
}
