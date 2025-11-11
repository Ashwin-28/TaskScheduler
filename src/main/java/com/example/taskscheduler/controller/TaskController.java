package com.example.taskscheduler.controller;

import com.example.taskscheduler.model.Task;
import com.example.taskscheduler.repository.TaskRepository;
import com.example.taskscheduler.service.SchedulerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class TaskController {
    private final TaskRepository taskRepository;
    private final SchedulerService schedulerService;

    public TaskController(TaskRepository taskRepository, SchedulerService schedulerService) {
        this.taskRepository = taskRepository;
        this.schedulerService = schedulerService;
    }

    @GetMapping("/")
    public String index(Model model) {
        List<Task> tasks = taskRepository.findAll();
        model.addAttribute("tasks", tasks);
        model.addAttribute("newTask", new Task());
        return "index";
    }

    @PostMapping("/tasks")
    public String createTask(@ModelAttribute Task task) {
        task.setStatus("DRAFT");
        taskRepository.save(task);
        if (task.getScheduleTime() != null) {
            schedulerService.scheduleTask(task);
        }
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id) {
        if (id != null) {
            schedulerService.cancelScheduled(id);
            taskRepository.deleteById(id);
        }
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/updateStatus")
    public String updateTaskStatus(@PathVariable Long id, @RequestParam String status) {
        if (id != null) {
            Task task = taskRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid task Id:" + id));
            task.setStatus(status);
            taskRepository.save(task);
        }
        return "redirect:/";
    }
}
