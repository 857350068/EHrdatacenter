import http from "../utils/request";

export function dashboardOverview() {
  return http.get("/analytics/dashboard/overview");
}

export function orgEfficiency() {
  return http.get("/analytics/org-efficiency");
}

export function talentPipeline() {
  return http.get("/analytics/talent-pipeline");
}

export function salaryStructure() {
  return http.get("/analytics/salary-structure");
}

export function warningAnalytics() {
  return http.get("/analytics/warning");
}
