package org.example;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        Task task = new Task("TSK-001", "No puedo iniciar sesión",
                "El usuario recibe un error al ingresar.", TaskStatus.ABIERTO, Priority.ALTA);
        Task secondTask = new Task("TSK-002", "Error al generar reporte",
                "El reporte de ventas no se descarga.", TaskStatus.ABIERTO, Priority.MEDIA);

        Project project = new Project("Desarrollo de TaskFlow");
        project.addTask(task);
        project.addTask(secondTask);
        task.setDueDate(LocalDate.of(2026, 12, 15));

        User user = new User("Alexis");
        user.addProject(project);
        user.addProject(new Project("Página web"));
        task.assignTo(user);

        TaskManager manager = project.getTaskManager();
        manager.updateTitle("TSK-001", "Diseñar pantalla de inicio");

        System.out.println("Proyecto: " + project.getName());
        System.out.println("Usuario: " + user.getName());
        System.out.println("Tareas registradas:");
        for (Task currentTask : manager.getTasks()) {
            System.out.println("- " + currentTask.getId() + ": " + currentTask.getTitle());
        }

        manager.removeTask(secondTask);
        System.out.println("Tareas restantes en el administrador: " + manager.getTotalTasks());
        System.out.println("Tareas restantes en el proyecto: " + project.getTotalTasks());

    }
}
