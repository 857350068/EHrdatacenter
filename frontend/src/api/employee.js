import http from "../utils/request";

export function employeePage(params) {
  return http.get("/hr/employee/page", { params });
}

export function createEmployee(payload) {
  return http.post("/hr/employee", payload);
}

export function updateEmployee(id, payload) {
  return http.put(`/hr/employee/${id}`, payload);
}

export function leaveEmployee(id) {
  return http.post(`/hr/employee/${id}/leave`);
}

export function importEmployees(rows) {
  return http.post("/hr/employee/import", rows);
}

export function submitRegularization(id, payload) {
  return http.post(`/hr/employee/${id}/regularize`, payload);
}

export function submitTransfer(id, payload) {
  return http.post(`/hr/employee/${id}/transfer`, payload);
}
