import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "../store/auth";

const routes = [
  { path: "/login", component: () => import("../views/LoginView.vue") },
  {
    path: "/",
    component: () => import("../views/MainLayout.vue"),
    children: [
      { path: "", redirect: "/dashboard" },
      { path: "dashboard", component: () => import("../views/DashboardView.vue") },
      { path: "employee", component: () => import("../views/EmployeeView.vue") },
      { path: "rule", component: () => import("../views/RuleView.vue") },
      { path: "warning", component: () => import("../views/WarningView.vue") },
      { path: "model", component: () => import("../views/ModelView.vue") },
      { path: "approval", component: () => import("../views/ApprovalView.vue") },
      { path: "report", component: () => import("../views/ReportView.vue") },
      { path: "analysis", component: () => import("../views/AnalysisView.vue") },
      { path: "sync", component: () => import("../views/SyncView.vue") },
      { path: "quality", component: () => import("../views/QualityView.vue") },
      { path: "log", component: () => import("../views/OperationLogView.vue") }
    ]
  },
  { path: "/403", component: () => import("../views/ForbiddenView.vue") }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to, from, next) => {
  const auth = useAuthStore();
  if (to.path !== "/login" && !auth.accessToken) {
    next("/login");
    return;
  }
  if (to.path === "/login" && auth.accessToken) {
    next("/dashboard");
    return;
  }
  next();
});

export default router;
