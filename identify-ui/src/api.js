export const USER_FIELDS = [
  { name: "firstName", label: "First name", type: "text" },
  { name: "lastName", label: "Last name", type: "text" },
  { name: "email", label: "Email", type: "email" },
  { name: "password", label: "Password", type: "password" },
];
export const APP_FIELDS = [
  { name: "name", label: "App name", type: "text" },
  {
    name: "redirectURIs",
    label: "Redirect URIs (one per line)",
    type: "textarea",
  },
  // CONFIDENTIAL is assumed; match your Java enum.
  {
    name: "type",
    label: "Type",
    type: "select",
    options: ["PUBLIC", "CONFIDENTIAL"],
  },
];

async function request(path, { body } = {}) {
  const res = await fetch(path, {
    method: body ? "POST" : "GET",
    headers: {
      ...(body && { "Content-Type": "application/json" }),
    },
    body: body && JSON.stringify(body),
  });
  if (res.redirected && new URL(res.url).pathname === "/login") {
    throw new Error("Your session has expired. Log out and log in again.");
  }
  const data = await res.json().catch(() => null);
  if (!res.ok) {
    const fieldErrors = data?.errors?.map?.((e) => e.defaultMessage).join(", ");
    const err = new Error(
      fieldErrors || data?.message || `Request failed (${res.status})`,
    );
    err.status = res.status;
    throw err;
  }
  return data;
}

export const api = {
  signUp: (user) => request("/api/users", { body: user }),
  // Spring Security form login. The browser stores JSESSIONID itself.

  login: async ({ email, password }) => {
    const res = await fetch("/login", {
      method: "POST",
      headers: {
        "Content-Type": "application/x-www-form-urlencoded",
      },
      body: new URLSearchParams({
        email: email,
        password: password,
      }),
    });

    if (res.redirected && new URL(res.url).searchParams.has("error")) {
      throw new Error("Wrong email or password.");
    }

    if (!res.ok) {
      throw new Error(`Login failed (${res.status})`);
    }
  },
  logout: () => fetch("/logout", { method: "POST", redirect: "manual" }),
  createApp: (app) => request("/api/app", { body: app }),
  getApp: (clientId) => request(`/api/app/${encodeURIComponent(clientId)}`),
};
