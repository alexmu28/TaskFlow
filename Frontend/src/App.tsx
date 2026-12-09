import { useEffect, useState } from "react";
import "./App.css";
import { Link, Route, Routes, useLocation } from "react-router";

type ApiTask = {
  id: number;
  title: string;
  status: "PROGRAMADA" | "EN_PROGRESO" | "EN_REVISION" | "COMPLETADA" | null;
  priority: "BAJA" | "MEDIA" | "ALTA" | null;
};

type ApiProject = {
  id: number;
  name: string;
};

function App() {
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

  const url = selectedProject
    ? `http://localhost:8080/api/tasks/by-project/${selectedProject}`
    : "http://localhost:8080/api/tasks";

  fetch(url, { signal: controller.signal })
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
  fetch("http://localhost:8080/api/projects")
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
        const response = await fetch("http://localhost:8080/api/tasks", {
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
      const response = await fetch(`http://localhost:8080/api/tasks/${id}`, {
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
      const response = await fetch(
        `http://localhost:8080/api/tasks/${task.id}/status`,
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
      const response = await fetch(`http://localhost:8080/api/tasks/${task.id}/priority`, {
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


  async function addProject() {
    const name = projectName.trim();

    if (!name) {
      return;
    }

    try {
      const response = await fetch("http://localhost:8080/api/projects", {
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

    fetch("http://localhost:8080/api/tasks", { signal: controller.signal })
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
        <h2>Tareas por estado</h2>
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
        <h2>Tareas por prioridad</h2>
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
      </main>
    }
  />
</Routes>
   </div>
  );
}

export default App;
