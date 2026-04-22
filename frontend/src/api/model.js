import http from "../utils/request";

export function modelPage(params) {
  return http.get("/model/page", { params });
}

export function activateModel(payload) {
  return http.post("/model/activate", payload);
}
