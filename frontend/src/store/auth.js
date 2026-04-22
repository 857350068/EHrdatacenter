import { defineStore } from "pinia";

export const useAuthStore = defineStore("auth", {
  state: () => ({
    accessToken: localStorage.getItem("accessToken") || "",
    refreshToken: localStorage.getItem("refreshToken") || "",
    username: localStorage.getItem("username") || ""
  }),
  actions: {
    setAuth(payload) {
      this.accessToken = payload.accessToken || "";
      this.refreshToken = payload.refreshToken || "";
      this.username = payload.username || "";
      localStorage.setItem("accessToken", this.accessToken);
      localStorage.setItem("refreshToken", this.refreshToken);
      localStorage.setItem("username", this.username);
    },
    clear() {
      this.accessToken = "";
      this.refreshToken = "";
      this.username = "";
      localStorage.removeItem("accessToken");
      localStorage.removeItem("refreshToken");
      localStorage.removeItem("username");
      sessionStorage.clear();
    }
  }
});
