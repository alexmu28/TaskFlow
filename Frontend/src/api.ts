export const API_ORIGIN = new URL(import.meta.env.VITE_API_ORIGIN ?? "http://localhost:8080").origin;

export async function getCsrfToken(signal?: AbortSignal): Promise<{ headerName: string; token: string }> {
  const response = await fetch(`${API_ORIGIN}/api/auth/csrf`, {
    credentials: "include",
    cache: "no-store",
    signal,
  });
  if (!response.ok) throw new Error("No se pudo preparar la solicitud");
  return response.json();
}

export async function apiFetch(url: string, options: RequestInit = {}): Promise<Response> {
  const target = new URL(url, API_ORIGIN);
  if (target.origin !== API_ORIGIN) throw new Error("Dirección de API no permitida");
  const method = (options.method ?? "GET").toUpperCase();
  const headers = new Headers(options.headers);
  if (!["GET", "HEAD", "OPTIONS"].includes(method)) {
    const csrf = await getCsrfToken(options.signal ?? undefined);
    headers.set(csrf.headerName, csrf.token);
  }
  const response = await fetch(target, { ...options, headers, credentials: "include" });
  if (response.status === 401) window.dispatchEvent(new Event("taskflow-session-expired"));
  return response;
}
