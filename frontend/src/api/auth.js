import http from "../utils/request";

export function login(payload) {
  return http.post("/auth/login", payload);
}

export function register(payload) {
  return http.post("/auth/register", payload);
}

export function refreshToken(payload) {
  return http.post("/auth/refresh", payload);
}

export function runtimeProfile() {
  return http.get("/system/runtime/profile");
}

export function dictAll() {
  return http.get("/system/dict/all");
}
