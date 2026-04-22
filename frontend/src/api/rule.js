import http from "../utils/request";

export function rulePage(params) {
  return http.get("/rule/page", { params });
}

export function createRule(payload) {
  return http.post("/rule", payload);
}

export function publishRule(payload) {
  return http.post("/rule/publish", payload);
}

export function ruleVersionAuditPage(params) {
  return http.get("/rule/version/audit/page", { params });
}
