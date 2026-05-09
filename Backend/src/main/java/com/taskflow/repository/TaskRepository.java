package com.taskflow.repository;

import com.taskflow.entity.Task;
import com.taskflow.entity.Task.Status;
import com.taskflow.entity.Task.Priority;
import com.taskflow.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, String> {

    // Admin: filter by optional status/priority across all users
    @Query("""
        SELECT t FROM Task t
        WHERE (:status   IS NULL OR t.status   = :status)
          AND (:priority IS NULL OR t.priority = :priority)
        """)
    Page<Task> findAllFiltered(
        @Param("status")   Status   status,
        @Param("priority") Priority priority,
        Pageable pageable
    );

    // User: only their own tasks
    @Query("""
        SELECT t FROM Task t
        WHERE t.createdBy = :user
          AND (:status   IS NULL OR t.status   = :status)
          AND (:priority IS NULL OR t.priority = :priority)
        """)
    Page<Task> findByCreatedByFiltered(
        @Param("user")     User     user,
        @Param("status")   Status   status,
        @Param("priority") Priority priority,
        Pageable pageable
    );
}
