
package com.tasks;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    List<Task> findAll();

    Optional<Task> findById(long id);

    void save(Task task);

    void deleteById(long id);
}