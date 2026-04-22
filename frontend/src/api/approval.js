import http from "../utils/request";

export function approvalPage(params) {
  return http.get("/approval/request/page", { params });
}

export function decideApproval(id, payload) {
  return http.post(`/approval/request/${id}/decide`, payload);
}
