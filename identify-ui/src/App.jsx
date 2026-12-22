import { useState } from "react";
import { api, USER_FIELDS, APP_FIELDS } from "./api.js";

function Form({ fields, action, onSubmit }) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  async function submit(e) {
    e.preventDefault();
    const form = e.currentTarget;
    setBusy(true);
    setError("");
    try {
      await onSubmit(Object.fromEntries(new FormData(form)));
      form.reset();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <form onSubmit={submit}>
      {fields.map((f) => (
        <label key={f.name}>
          {f.label}
          {f.type === "select" ? (
            <select name={f.name}>{f.options.map((o) => <option key={o}>{o}</option>)}</select>
          ) : f.type === "textarea" ? (
            <textarea name={f.name} rows={3} required />
          ) : (
            <input name={f.name} type={f.type} required />
          )}
        </label>
      ))}
      {error && <p className="error" role="alert">{error}</p>}
      <button disabled={busy}>{busy ? "Working…" : action}</button>
    </form>
  );
}

function Auth({ onLogin }) {
  const [signUp, setSignUp] = useState(false);
  const [notice, setNotice] = useState("");
  return (
    <main className="auth">
      <h1>Identity console</h1>
      {notice && <p>{notice}</p>}
      <Form
        key={signUp ? "up" : "in"}
        fields={signUp ? USER_FIELDS : USER_FIELDS.filter((f) => !f.name.endsWith("Name"))}
        action={signUp ? "Create account" : "Log in"}
        onSubmit={async (values) => {
          if (signUp) {
            await api.signUp(values);
            setSignUp(false);
            setNotice("Account created. Log in to continue.");
          } else {
            await api.login(values);
            onLogin({ email: values.email });
          }
        }}
      />
      <button className="link" onClick={() => { setSignUp(!signUp); setNotice(""); }}>
        {signUp ? "I already have an account" : "Create an account"}
      </button>
    </main>
  );
}

function Value({ name, value }) {
  const secret = /secret/i.test(name);
  const [shown, setShown] = useState(!secret);
  const text = typeof value === "object" ? JSON.stringify(value) : String(value);
  return (
    <>
      <dt>{name}</dt>
      <dd>
        <code>{shown ? text : "••••••••••••"}</code>
        {secret && <button className="link" onClick={() => setShown(!shown)}>{shown ? "Hide" : "Show"}</button>}
        <button className="link" onClick={() => navigator.clipboard.writeText(text)}>Copy</button>
      </dd>
    </>
  );
}

function Console({ session, onLogout }) {
  // No list endpoint yet, so remember client IDs (never secrets) per user in this browser.
  const storageKey = `idp.apps.${session.email}`;
  const [ids, setIds] = useState(() => {
    try { return JSON.parse(localStorage.getItem(storageKey)) || []; } catch { return []; }
  });
  const [selected, setSelected] = useState(null);
  const [error, setError] = useState("");

  function remember(id) {
    setIds((prev) => {
      const next = [id, ...prev.filter((x) => x !== id)];
      localStorage.setItem(storageKey, JSON.stringify(next));
      return next;
    });
  }
  async function open(id) {
    setError("");
    setSelected(null);
    try {
      const app = await api.getApp(id);
      if (!app) throw new Error("No app found with that client ID.");
      setSelected(app);
      remember(id);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <>
      <header>
        <strong>Identity console</strong>
        <span>{session.email} <button className="link" onClick={onLogout}>Log out</button></span>
      </header>
      <main className="console">
        <aside>
          <h2>Create an app</h2>
          <Form
            fields={APP_FIELDS}
            action="Create app"
            onSubmit={async (values) => {
              const redirectURIs = values.redirectURIs.split("\n").map((u) => u.trim()).filter(Boolean);
              const app = await api.createApp({ ...values, redirectURIs });
              setError("");
              setSelected(app);
              if (app?.clientId) remember(app.clientId);
            }}
          />
          <h2>Find an app</h2>
          <Form fields={[{ name: "clientId", label: "Client ID", type: "text" }]} action="View app" onSubmit={(v) => open(v.clientId.trim())} />
        </aside>
        <section>
          <h2>Your apps</h2>
          {ids.length === 0 && <p>No apps yet. Create one, or look one up by client ID.</p>}
          <ul>
            {ids.map((id) => (
              <li key={id}><button className="link" onClick={() => open(id)}><code>{id}</code></button></li>
            ))}
          </ul>
          {error && <p className="error" role="alert">{error}</p>}
          {selected && (
            <dl key={selected.clientId}>
              {Object.entries(selected).filter(([, v]) => v != null).map(([k, v]) => (
                <Value key={k} name={k} value={v} />
              ))}
            </dl>
          )}
        </section>
      </main>
    </>
  );
}

export default function App() {
  // A refresh shows the login screen again.
  const [session, setSession] = useState(null);
  return session
    ? <Console session={session} onLogout={() => api.logout().finally(() => setSession(null))} />
    : <Auth onLogin={setSession} />;
}
