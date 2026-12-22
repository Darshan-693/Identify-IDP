import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// The proxy avoids CORS setup during development.
export default defineConfig({
  plugins: [react()],
  server: { proxy: Object.fromEntries(
    // changeOrigin: false keeps Spring's redirects on the dev server.
    ["/api", "/login", "/logout"].map((p) => [p, { target: "http://localhost:8080", changeOrigin: false }])
  ) },
});
