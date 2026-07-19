import type { NextConfig } from "next";

// MEDLINK_STATIC_EXPORT=1 genera el sitio estático (out/) para empaquetarlo en el WAR.
// En dev se usan los rewrites para proxyear /api al backend.
const isStaticExport = process.env.MEDLINK_STATIC_EXPORT === "1";

const nextConfig: NextConfig = {
  ...(isStaticExport
    ? {
        output: "export" as const,
        images: { unoptimized: true },
        // Cada ruta se exporta como directorio con index.html, que es lo que el
        // default servlet de Tomcat sabe servir (welcome-file).
        trailingSlash: true,
        // Context path del WAR (p.ej. /paw2025b-09); vacío si se sirve en la raíz.
        basePath: process.env.MEDLINK_BASE_PATH ?? "",
      }
    : {}),
  async rewrites() {
    if (isStaticExport) {
      return [];
    }

    const apiProxyTarget =
      process.env.MEDLINK_API_PROXY_TARGET ?? "http://localhost:8080/api";

    return [
      {
        source: "/api/:path*",
        destination: `${apiProxyTarget}/:path*`,
      },
    ];
  },
};

export default nextConfig;
