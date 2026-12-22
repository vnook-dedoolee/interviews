package ru.vnook_dedoolee;

import ru.vnook_dedoolee.model.Task;
import ru.vnook_dedoolee.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final TaskRepository taskRepository;

    @Override
    public void run(String... args) {
        if (taskRepository.count() == 0) {
            taskRepository.save(Task.builder()
                    .title("Sample Task 1")
                    .description("This is a sample task for testing")
                    .status("TODO")
                    .build());
            taskRepository.save(Task.builder()
                    .title("Sample Task 2")
                    .description("This is another sample task")
                    .status("IN_PROGRESS")
                    .build());
            taskRepository.save(Task.builder()
                    .title("Sample Task 3")
                    .description("This task is completed")
                    .status("DONE")
                    .build());
        }
    }
}
