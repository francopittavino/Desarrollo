import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  // Tailwind CSS se procesa con el loader de Turbopack (configuración generada por create-next-app).
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
};

export default nextConfig;
