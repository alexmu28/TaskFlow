import { useEffect, useState } from "react";
import "./App.css";

type ApiTask = {
  id: number;
  title: string;
  status: "PROGRAMADA" | "EN_PROGRESO" | "EN_REVISION" | "COMPLETADA" | null;
};

function App() {
  const [apiTasks, setApiTasks] = useState<ApiTask[]>([]);
  const [apiError, setApiError] = useState("");
  const [apiTitle, setApiTitle] = useState("");

  useEffect(() => {
      fetch("http://localhost:8080/api/tasks")
        .then((response) => {
          if (!response.ok) {
            throw new Error("No se pudieron consultar las tareas");
          }
          return response.json();
        })
        .then((data: ApiTask[]) => setApiTasks(data))
        .catch(() => setApiError("No se pudo conectar con el backend."));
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
        body: JSON.stringify({ title }),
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


  return (
  <div className="app-layout">
    <aside className="sidebar">
      <h2>TaskFlow</h2>

      <nav>
        <p>Dashboard</p>
        <p>Proyectos</p>
        <p>Tareas</p>
      </nav>
    </aside>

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

      <input
        type="text"
        placeholder="Nueva tarea para TaskFlow"
        value={apiTitle}
        onChange={(event) => setApiTitle(event.target.value)}
      />

      <button onClick={addApiTask}>Guardar tarea</button>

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
   </div>
  );
}

export default App;
