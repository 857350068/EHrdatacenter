import http from "../utils/request";

export function generateReport(payload) {
  return http.post("/report/generate", payload);
}

export function reportTemplatePage(params) {
  return http.get("/report/template/page", { params });
}

export function createReportTemplate(payload) {
  return http.post("/report/template", payload);
}

export function reportPage(params) {
  return http.get("/report/instance/page", { params });
}

export function exportReport(id) {
  return http.get(`/report/export/${id}`);
}

export function retryReport(id, payload) {
  return http.post(`/report/instance/${id}/retry`, payload || {});
}
