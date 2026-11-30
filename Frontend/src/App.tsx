import { useEffect, useState } from "react";
import "./App.css";
import TaskItem from "./TaskItem";

type ApiTask = {
  id: number;
  title: string;
};

function App() {
  const [tasks, setTasks] = useState([
    { id: 1, title: "Diseñar el tablero", completed: false },
    { id: 2, title: "Crear la pantalla de proyectos", completed: false },
    { id: 3, title: "Conectar con el backend", completed: false },
  ]);
  const [apiTasks, setApiTasks] = useState<ApiTask[]>([]);
  const [apiError, setApiError] = useState("");
  const [newTitle, setNewTitle] = useState("");
  const [apiTitle, setApiTitle] = useState("");

  function toggleTask(id: number) {
    setTasks(
      tasks.map((task) =>
        task.id === id ? { ...task, completed: !task.completed } : task
      )
    );
  }

  function addTask() {
    if (newTitle.trim() === "") {
      return;
    }

    const newTask = {
      id: Date.now(),
      title: newTitle.trim(),
      completed: false,
    };

    setTasks([...tasks, newTask]);
    setNewTitle("");
  }

  const completedCount = tasks.filter((task) => task.completed).length;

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


  return (
    <main>
      <h1>TaskFlow</h1>
      <p>Organiza tus proyectos y tareas en un solo lugar.</p>
      
      <input
        type="text"
        placeholder="Escribe una tarea"
        value={newTitle}
        onChange={(event) => setNewTitle(event.target.value)}
      />

      <button onClick={addTask}>Agregar tarea</button>
      <h2>Mis tareas</h2>
      <ul>
        {tasks.map((task) => (
          <TaskItem
            key={task.id}
            title={task.title}
            completed={task.completed}
            onToggle={() => toggleTask(task.id)}
          />
        ))}
      </ul>

      <p>Tareas completadas: {completedCount}</p>
      <h2>Tareas guardadas en TaskFlow</h2>

      <input
        type="text"
        placeholder="Nueva tarea para TaskFlow"
        value={apiTitle}
        onChange={(event) => setApiTitle(event.target.value)}
      />

      <button onClick={addApiTask}>Guardar tarea</button>

      {apiError && <p>{apiError}</p>}

      <ul>
        {apiTasks.map((task) => (
          <li key={task.id}>
            {task.title}
            <button onClick={() => deleteApiTask(task.id)}>
              Eliminar
            </button>
          </li>
        ))}
      </ul>
    </main>
  );
}

export default App;