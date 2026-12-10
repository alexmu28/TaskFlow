import { useEffect, useState } from "react";
import "./App.css";
import { Link, Route, Routes, useLocation } from "react-router";
import { API_ORIGIN, apiFetch, getCsrfToken } from "./api";

type ApiUser = {
  id: number;
  name: string;
};

type ApiTask = {
  id: number;
  title: string;
  status: "PROGRAMADA" | "EN_PROGRESO" | "EN_REVISION" | "COMPLETADA" | null;
  priority: "BAJA" | "MEDIA" | "ALTA" | null;
  dueDate: string | null;
  assignee: ApiUser | null;
  assignees: ApiUser[];
};

type ApiProject = {
  id: number;
  name: string;
};

function TaskflowApp({ onLogout }: { onLogout: () => void }) {
  const [users, setUsers] = useState<ApiUser[]>([]);
  const [usersError, setUsersError] = useState("");
  const [pendingAssigneeTasks, setPendingAssigneeTasks] = useState<number[]>([]);
  const [userName, setUserName] = useState("");
  const [userSaveError, setUserSaveError] = useState("");
  const [savingUser, setSavingUser] = useState(false);
  const [apiTasks, setApiTasks] = useState<ApiTask[]>([]);
  const [apiError, setApiError] = useState("");
  const [apiTitle, setApiTitle] = useState("");
  const [projects, setProjects] = useState<ApiProject[]>([]);
  const [selectedProject, setSelectedProject] = useState("");
  const [projectName, setProjectName] = useState("");
  const location = useLocation();
const [dashboardTasks, setDashboardTasks] = useState<ApiTask[]>([]);
const [dashboardError, setDashboardError] = useState("");

  useEffect(() => {
    const controller = new AbortController();
    apiFetch("/api/users", { signal: controller.signal })
      .then((response) => {
        if (!response.ok) throw new Error("No se pudieron consultar los usuarios");
        return response.json();
      })
      .then((data: ApiUser[]) => {
        setUsers(data);
        setUsersError("");
      })
      .catch((error: Error) => {
        if (error.name !== "AbortError") setUsersError("No se pudieron cargar los responsables.");
      });
    return () => controller.abort();
  }, []);

  useEffect(() => {
  const controller = new AbortController();

  const url = selectedProject
    ? `/api/tasks/by-project/${selectedProject}`
    : "/api/tasks";

  apiFetch(url, { signal: controller.signal })
    .then((response) => {
      if (!response.ok) {
        throw new Error("No se pudieron consultar las tareas");
      }
      return response.json();
    })
    .then((data: ApiTask[]) => {
      setApiTasks(data);
      setApiError("");
    })
    .catch((error: Error) => {
      if (error.name !== "AbortError") {
        setApiError("No se pudieron cargar las tareas.");
      }
    });

  return () => controller.abort();
}, [selectedProject]);

  useEffect(() => {
  apiFetch("/api/projects")
    .then((response) => {
      if (!response.ok) {
        throw new Error("No se pudieron consultar los proyectos");
      }
      return response.json();
    })
    .then((data: ApiProject[]) => setProjects(data))
    .catch(() => setApiError("No se pudieron cargar los proyectos."));
}, []);


  async function addApiTask() {
    const title = apiTitle.trim();

    if (!title) {
      return;
    }

    try {
        const response = await apiFetch("/api/tasks", {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify({
            title,
            projectId: selectedProject ? Number(selectedProject) : null,
          }),
        });

        if (!response.ok) {
          throw new Error("No se pudo crear la tarea");
        }

        const createdTask: ApiTask = await response.json();
        setApiTasks((currentTasks) => [...currentTasks, createdTask]);
        setApiTitle("");
        setApiError("");
      } catch {
        setApiError("No se pudo crear la tarea.");
      }
  }

  async function deleteApiTask(id: number) {
  try {
      const response = await apiFetch(`/api/tasks/${id}`, {
        method: "DELETE",
      });

      if (!response.ok) {
        throw new Error("No se pudo eliminar la tarea");
      }

      setApiTasks((currentTasks) =>
        currentTasks.filter((task) => task.id !== id)
      );
      setApiError("");
    } catch {
      setApiError("No se pudo eliminar la tarea.");
    }
  }


  async function changeTaskStatus(task: ApiTask, status: NonNullable<ApiTask["status"]>) {
  try {
      const response = await apiFetch(
        `/api/tasks/${task.id}/status`,
        {
          method: "PATCH",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify({ status }),
        }
      );

      if (!response.ok) {
        throw new Error("No se pudo cambiar el estado");
      }

      const updatedTask: ApiTask = await response.json();

      setApiTasks((currentTasks) =>
        currentTasks.map((currentTask) =>
          currentTask.id === updatedTask.id ? updatedTask : currentTask
        )
      );
      setApiError("");
    } catch {
      setApiError("No se pudo cambiar el estado de la tarea.");
    }
  }

  async function changeTaskPriority(task: ApiTask, priority: NonNullable<ApiTask["priority"]>) {
    try {
      const response = await apiFetch(`/api/tasks/${task.id}/priority`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ priority }),
      });
      if (!response.ok) throw new Error("No se pudo cambiar la prioridad");
      const updatedTask: ApiTask = await response.json();
      setApiTasks((currentTasks) =>
        currentTasks.map((currentTask) =>
          currentTask.id === updatedTask.id ? updatedTask : currentTask
        )
      );
      setApiError("");
    } catch {
      setApiError("No se pudo cambiar la prioridad de la tarea.");
    }
  }

  async function assignTaskUser(task: ApiTask, userId: number, assigned: boolean) {
    if (pendingAssigneeTasks.includes(task.id)) return;
    setPendingAssigneeTasks((current) => [...current, task.id]);
    try {
      const url = assigned
        ? `/api/tasks/${task.id}/assignees/${userId}`
        : `/api/tasks/${task.id}/assignee`;
      const response = await apiFetch(url, assigned
        ? { method: "DELETE" }
        : {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ userId }),
          });
      if (!response.ok) throw new Error("No se pudieron actualizar los responsables");
      const updatedTask: ApiTask = await response.json();
      setApiTasks((currentTasks) => currentTasks.map((currentTask) =>
        currentTask.id === updatedTask.id ? updatedTask : currentTask
      ));
      setApiError("");
    } catch {
      setApiError("No se pudieron actualizar los responsables de la tarea.");
    } finally {
      setPendingAssigneeTasks((current) => current.filter((id) => id !== task.id));
    }
  }

  async function changeTaskDueDate(task: ApiTask, dueDate: string) {
    if (!dueDate) return;

    try {
      const response = await apiFetch(`/api/tasks/${task.id}/due-date`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ dueDate }),
      });
      if (!response.ok) throw new Error("No se pudo cambiar la fecha límite");
      const updatedTask: ApiTask = await response.json();
      setApiTasks((currentTasks) =>
        currentTasks.map((currentTask) =>
          currentTask.id === updatedTask.id ? updatedTask : currentTask
        )
      );
      setApiError("");
    } catch {
      setApiError("No se pudo cambiar la fecha límite de la tarea.");
    }
  }

  const completionPercentage = dashboardTasks.length
    ? Math.round(
        (dashboardTasks.filter((task) => task.status === "COMPLETADA").length /
          dashboardTasks.length) * 100
      )
    : 0;

  const totalTasks = apiTasks.length;

  const completedTasks = apiTasks.filter(
    (task) => task.status === "COMPLETADA"
  ).length;

  const columns = [
    { status: "PROGRAMADA", title: "Programadas" },
    { status: "EN_PROGRESO", title: "En progreso" },
    { status: "EN_REVISION", title: "En revisión" },
    { status: "COMPLETADA", title: "Completadas" },
  ] as const;


  async function addUser() {
    const name = userName.trim();
    if (!name || savingUser) return;

    setSavingUser(true);
    setUserSaveError("");
    try {
      const response = await apiFetch("/api/users", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name }),
      });
      if (!response.ok) throw new Error("No se pudo registrar el usuario");
      const createdUser: ApiUser = await response.json();
      setUsers((currentUsers) => [...currentUsers, createdUser]);
      setUserName("");
    } catch {
      setUserSaveError("No se pudo registrar el integrante. Inténtalo de nuevo.");
    } finally {
      setSavingUser(false);
    }
  }

  async function addProject() {
    const name = projectName.trim();

    if (!name) {
      return;
    }

    try {
      const response = await apiFetch("/api/projects", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ name }),
      });

      if (!response.ok) {
        throw new Error("No se pudo crear el proyecto");
      }

      const createdProject: ApiProject = await response.json();

      setProjects((currentProjects) => [...currentProjects, createdProject]);
      setSelectedProject(String(createdProject.id));
      setProjectName("");
      setApiError("");
    } catch {
      setApiError("No se pudo crear el proyecto.");
    }
  }

  useEffect(() => {
    if (location.pathname !== "/") {
      return;
    }

    const controller = new AbortController();

    apiFetch("/api/tasks", { signal: controller.signal })
      .then((response) => {
        if (!response.ok) {
          throw new Error("No se pudieron consultar las tareas");
        }
        return response.json();
      })
      .then((data: ApiTask[]) => {
        setDashboardTasks(data);
        setDashboardError("");
      })
      .catch((error: Error) => {
        if (error.name !== "AbortError") {
          setDashboardError("No se pudieron cargar los datos del Dashboard.");
        }
      });

    return () => controller.abort();
  }, [location.pathname]);

  return (
  <div className="app-layout">
    <aside className="sidebar">
      <h2>TaskFlow</h2>

      <nav>
        <p><Link to="/">Dashboard</Link></p>
        <p><Link to="/proyectos">Proyectos</Link></p>
        <p><Link to="/tareas">Tareas</Link></p>
        <p><Link to="/equipo">Equipo</Link></p>
        <p><button type="button" onClick={onLogout}>Cerrar sesión</button></p>
      </nav>
    </aside>

    <Routes>
  <Route
    path="/tareas"
    element={
    <main>
      <h1>TaskFlow</h1>
      <p>Organiza tus proyectos y tareas en un solo lugar.</p>

      <div className="stats">
        <div className="stat-card">
          <span>Total de tareas</span>
          <strong>{totalTasks}</strong>
        </div>

        <div className="stat-card">
          <span>Tareas completadas</span>
          <strong>{completedTasks}</strong>
        </div>
      </div>
      
      <h2>Tareas guardadas en TaskFlow</h2>

      <label>
        Proyecto:{" "}
        <select
          value={selectedProject}
          onChange={(event) => setSelectedProject(event.target.value)}
        >
          <option value="">Todos los proyectos</option>
          {projects.map((project) => (
            <option key={project.id} value={project.id}>
              {project.name}
            </option>
          ))}
        </select>
      </label>

      <input
        type="text"
        placeholder="Nueva tarea para TaskFlow"
        value={apiTitle}
        onChange={(event) => setApiTitle(event.target.value)}
      />

      <button onClick={addApiTask}>
        Guardar tarea
      </button>

      {apiError && <p>{apiError}</p>}
      {usersError && <p>{usersError}</p>}

      <div className="board">
        {columns.map((column) => (
          <section key={column.status}>
            <h3>
              {column.title}{" "}
              <span className="column-count">
                {
                  apiTasks.filter((task) =>
                    column.status === "PROGRAMADA"
                      ? task.status === "PROGRAMADA" || task.status === null
                      : task.status === column.status
                  ).length
                }
              </span>
            </h3>

            <ul>
              {apiTasks
                .filter((task) =>
                  column.status === "PROGRAMADA"
                    ? task.status === "PROGRAMADA" || task.status === null
                    : task.status === column.status
                )
                .map((task) => (
                  <li key={task.id} className="task-card">
                    <select
                      aria-label={`Estado de ${task.title}`}
                      value={task.status ?? ""}
                      onChange={(event) =>
                        changeTaskStatus(task, event.target.value as NonNullable<ApiTask["status"]>)
                      }
                    >
                      <option value="" disabled>Sin estado</option>
                      {columns.map((option) => (
                        <option key={option.status} value={option.status}>
                          {option.title}
                        </option>
                      ))}
                    </select>
                    {task.title}
                    <select
                      aria-label={`Prioridad de ${task.title}`}
                      value={task.priority ?? ""}
                      onChange={(event) =>
                        changeTaskPriority(task, event.target.value as NonNullable<ApiTask["priority"]>)
                      }
                    >
                      <option value="" disabled>Sin prioridad</option>
                      <option value="ALTA">Alta</option>
                      <option value="MEDIA">Media</option>
                      <option value="BAJA">Baja</option>
                    </select>
                    <fieldset disabled={!!usersError || pendingAssigneeTasks.includes(task.id)}>
                      <legend>Responsables</legend>
                      {users.length === 0 && <span>No hay integrantes registrados.</span>}
                      {users.map((user) => {
                        const assigned = (task.assignees ?? []).some((person) => person.id === user.id)
                          || task.assignee?.id === user.id;
                        return (
                          <label key={user.id}>
                            <input
                              type="checkbox"
                              checked={assigned}
                              onChange={() => assignTaskUser(task, user.id, assigned)}
                            />
                            {user.name}
                          </label>
                        );
                      })}
                    </fieldset>
                    <label>
                      Fecha límite
                      <input
                        type="date"
                        value={task.dueDate ?? ""}
                        onChange={(event) => changeTaskDueDate(task, event.target.value)}
                      />
                    </label>
                    <button onClick={() => deleteApiTask(task.id)}>
                      Eliminar
                    </button>
                  </li>
                ))}
            </ul>
          </section>
        ))}
      </div>
    </main>
    }
  />

  <Route
    path="/equipo"
    element={
      <main>
        <h1>Equipo</h1>
        <p>Registra integrantes para asignarlos como responsables de tareas.</p>
        <form onSubmit={(event) => { event.preventDefault(); void addUser(); }}>
          <label htmlFor="team-member-name">Nombre del integrante</label>
          <input
            id="team-member-name"
            type="text"
            placeholder="Nombre del integrante"
            value={userName}
            onChange={(event) => setUserName(event.target.value)}
            required
          />
          <button type="submit" disabled={savingUser || !userName.trim()}>
            {savingUser ? "Guardando..." : "Registrar integrante"}
          </button>
        </form>
        {userSaveError && <p role="alert">{userSaveError}</p>}
        {usersError && <p role="alert">{usersError}</p>}
        <h2>Integrantes</h2>
        {!usersError && users.length === 0 && <p>Aún no hay integrantes registrados.</p>}
        <ul>
          {users.map((user) => <li key={user.id}>{user.name}</li>)}
        </ul>
      </main>
    }
  />

  <Route
    path="/proyectos"
    element={
      <main>
        <h1>Proyectos</h1>
        <div>
          <input
            type="text"
            placeholder="Nombre del proyecto"
            value={projectName}
            onChange={(event) => setProjectName(event.target.value)}
          />
          <button onClick={addProject}>Crear proyecto</button>
        </div>
        {apiError && <p>{apiError}</p>}
        <ul>
          {projects.map((project) => (
            <li key={project.id}>{project.name}</li>
          ))}
        </ul>
      </main>
    }
  />

  <Route
    path="/"
    element={
      <main>
        <h1>Dashboard</h1>
        <p>Resumen de tus tareas y proyectos.</p>
        {dashboardError && <p>{dashboardError}</p>}
        <div className="stats">
          <div className="stat-card">
            <span>Total de tareas</span>
            <strong>{dashboardTasks.length}</strong>
          </div>
          <div className="stat-card">
            <span>Tareas completadas</span>
            <strong>{dashboardTasks.filter((task) => task.status === "COMPLETADA").length}</strong>
          </div>
          <div className="stat-card">
            <span>Progreso general</span>
            <strong>{completionPercentage}%</strong>
          </div>
        </div>
        <div className="dashboard-charts">
        <section className="dashboard-chart-card" aria-labelledby="status-chart-title">
        <h2 id="status-chart-title">Tareas por estado</h2>
        <div className="status-chart">
          {columns.map((column) => {
            const count = dashboardTasks.filter((task) =>
              column.status === "PROGRAMADA"
                ? task.status === "PROGRAMADA" || task.status === null
                : task.status === column.status
            ).length;

            const percentage = dashboardTasks.length
              ? (count / dashboardTasks.length) * 100
              : 0;

            return (
              <div className="chart-row" key={column.status}>
                <span>{column.title}</span>
                <div className="chart-track" aria-hidden="true">
                  <div className="chart-bar" style={{ width: `${percentage}%` }} />
                </div>
                <strong>{count}</strong>
              </div>
            );
          })}
        </div>
        </section>
        <section className="dashboard-chart-card" aria-labelledby="priority-chart-title">
        <h2 id="priority-chart-title">Tareas por prioridad</h2>
        <div className="status-chart">
          {([
            { value: "ALTA", title: "Alta" },
            { value: "MEDIA", title: "Media" },
            { value: "BAJA", title: "Baja" },
            { value: null, title: "Sin prioridad" },
          ] as const).map((priority) => {
            const count = dashboardTasks.filter(
              (task) => task.priority === priority.value
            ).length;
            const percentage = dashboardTasks.length
              ? (count / dashboardTasks.length) * 100
              : 0;

            return (
              <div className="chart-row" key={priority.title}>
                <span>{priority.title}</span>
                <div className="chart-track" aria-hidden="true">
                  <div
                    className={`chart-bar priority-${priority.value ?? "NONE"}`}
                    style={{ width: `${percentage}%` }}
                  />
                </div>
                <strong>{count}</strong>
              </div>
            );
          })}
        </div>
        </section>
        </div>
      </main>
    }
  />
</Routes>
   </div>
  );
}

type Session = { email: string; role: "ADMIN" | "USUARIO" | "SIN_ROL" };

function App() {
  const [session, setSession] = useState<Session | null>(null);
  const [checking, setChecking] = useState(true);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    const controller = new AbortController();
    const expired = () => { setSession(null); setPassword(""); };
    window.addEventListener("taskflow-session-expired", expired);
    fetch(`${API_ORIGIN}/api/auth/me`, {
      credentials: "include", cache: "no-store", signal: controller.signal,
    })
      .then(async (response) => {
        if (response.status === 401) return;
        if (!response.ok) throw new Error("No se pudo comprobar la sesión");
        setSession(await response.json() as Session);
      })
      .catch((err: Error) => { if (err.name !== "AbortError") setError("No se pudo conectar con el backend."); })
      .finally(() => { if (!controller.signal.aborted) setChecking(false); });
    return () => { controller.abort(); window.removeEventListener("taskflow-session-expired", expired); };
  }, []);

  async function signIn() {
    if (busy) return;
    setBusy(true);
    setError("");
    try {
      const csrf = await getCsrfToken();
      const body = new URLSearchParams({ username: email.trim(), password });
      const response = await fetch(`${API_ORIGIN}/api/auth/login`, {
        method: "POST",
        credentials: "include",
        headers: { "Content-Type": "application/x-www-form-urlencoded", [csrf.headerName]: csrf.token },
        body,
      });
      setPassword("");
      if (!response.ok) {
        setError("No se pudo iniciar sesión. Revisa tus datos.");
        return;
      }
      const me = await fetch(`${API_ORIGIN}/api/auth/me`, { credentials: "include", cache: "no-store" });
      if (!me.ok) throw new Error("No se pudo comprobar la sesión");
      setSession(await me.json() as Session);
    } catch {
      setPassword("");
      setError("No se pudo conectar con el backend.");
    } finally {
      setBusy(false);
    }
  }

  async function signOut() {
    try {
      const response = await apiFetch("/api/auth/logout", { method: "POST" });
      if (!response.ok && response.status !== 401) throw new Error("No se pudo cerrar la sesión");
      setSession(null);
      setPassword("");
      setError("");
    } catch {
      setError("No se pudo cerrar la sesión. Inténtalo nuevamente.");
    }
  }

  if (checking) return <main><p>Comprobando sesión...</p></main>;
  if (session?.role === "ADMIN") return <><TaskflowApp onLogout={() => void signOut()} />{error && <p role="alert">{error}</p>}</>;
  if (session) return <main><h1>TaskFlow</h1><p>La vista de usuario aún está en preparación.</p><button type="button" onClick={() => void signOut()}>Cerrar sesión</button>{error && <p role="alert">{error}</p>}</main>;

  return (
    <main className="login-page">
      <h1>TaskFlow</h1>
      <h2>Iniciar sesión</h2>
      <form onSubmit={(event) => { event.preventDefault(); void signIn(); }}>
        <label htmlFor="login-email">Correo</label>
        <input id="login-email" type="email" autoComplete="username" value={email}
          onChange={(event) => setEmail(event.target.value)} required />
        <label htmlFor="login-password">Contraseña</label>
        <input id="login-password" type="password" autoComplete="current-password" value={password}
          onChange={(event) => setPassword(event.target.value)} required />
        <button type="submit" disabled={busy}>{busy ? "Ingresando..." : "Ingresar"}</button>
      </form>
      {error && <p role="alert">{error}</p>}
    </main>
  );
}

export default App;
