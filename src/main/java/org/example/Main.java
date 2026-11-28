package org.example;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        Task task = new Task(
                "No puedo iniciar sesión",
                "El usuario recibe un error al ingresar.",
                TaskStatus.ABIERTO,
                Priority.ALTA
        );

        Task secondTask = new Task(
                "Error al generar reporte",
                "El reporte de ventas no se descarga.",
                TaskStatus.ABIERTO,
                Priority.MEDIA
        );

        Project project = new Project("Desarrollo de TaskFlow");

        project.addTask(task);
        project.addTask(secondTask);
        task.setDueDate(LocalDate.of(2026, 12, 15));

        System.out.println("Proyecto: " + project.getName());
        System.out.println("Fecha límite: " + task.getDueDate());
        System.out.println("¿Tarea vencida? " + task.isOverdue());
        System.out.println("Tareas del proyecto: " + project.getTotalTasks());

        User user = new User("Alexis");

        user.addProject(project);
        task.assignTo(user);

        Project secondProject = new Project("Página web");
        user.addProject(secondProject);

        System.out.println("Usuario: " + user.getName());
        System.out.println("Proyectos del usuario: " + user.getTotalProjects());

        System.out.println("Responsable de la tarea: " + task.getAssignee().getName());

        if (secondTask.getAssignee() != null) {
            System.out.println("Responsable: " + secondTask.getAssignee().getName());
        } else {
            System.out.println("La segunda tarea aún no tiene responsable.");
        }

    }
}