import http from "../utils/request";

export function runQualityTask() {
  return http.post("/quality/task/run");
}

export function qualityTaskPage(params) {
  return http.get("/quality/task/page", { params });
}
