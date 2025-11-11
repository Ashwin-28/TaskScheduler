package com.example.taskscheduler.service;

import com.example.taskscheduler.model.Task;
import com.example.taskscheduler.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.*;

@Service
public class SchedulerService {
    private static final Logger log = LoggerFactory.getLogger(SchedulerService.class);

    private final TaskRepository taskRepository;

    private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(4);

    private final Map<Long, ScheduledFuture<?>> futures = new ConcurrentHashMap<>();

    public SchedulerService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @PostConstruct
    public void init() {
        // reschedule enabled tasks from DB
        taskRepository.findByEnabledTrue().forEach(this::scheduleTask);
        log.info("Scheduler initialized and tasks scheduled");
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdownNow();
    }

    public Task runTaskNow(Long taskId) {
        if (taskId == null) return null;
        Optional<Task> o = taskRepository.findById(taskId);
        if (o.isEmpty()) return null;
        Task task = o.get();
        executor.submit(() -> executeTask(task));
        return task;
    }

    public Task scheduleTask(Task task) {
        cancelScheduled(task.getId());

        if (!task.isEnabled()) return task;

        Long taskId = task.getId();
        Runnable r = () -> {
            if (taskId != null) {
                Optional<Task> updated = taskRepository.findById(taskId);
                updated.ifPresentOrElse(this::executeTask, () -> executeTask(task));
            } else {
                executeTask(task);
            }
        };

        if ("ONCE".equalsIgnoreCase(task.getScheduleType()) && task.getScheduleTime() != null) {
            long delay = Duration.between(LocalDateTime.now(), task.getScheduleTime()).toMillis();
            if (delay < 0) {
                // if time in past, run immediately
                futures.put(task.getId(), executor.schedule(r, 0, TimeUnit.MILLISECONDS));
            } else {
                futures.put(task.getId(), executor.schedule(r, delay, TimeUnit.MILLISECONDS));
            }
        } else if ("FIXED_RATE".equalsIgnoreCase(task.getScheduleType()) && task.getIntervalSeconds() != null) {
            futures.put(task.getId(), executor.scheduleAtFixedRate(r, 0, task.getIntervalSeconds(), TimeUnit.SECONDS));
        }
        return task;
    }

    public void cancelScheduled(Long taskId) {
        ScheduledFuture<?> f = futures.remove(taskId);
        if (f != null) f.cancel(true);
    }

    public void executeTask(Task task) {
        log.info("Executing task {} ({})", task.getId(), task.getName());
        // simple example: log and update lastRun
        task.setLastRun(LocalDateTime.now());
        taskRepository.save(task);

        // Here you could execute real work: HTTP calls, DB jobs, etc.
    }
}
