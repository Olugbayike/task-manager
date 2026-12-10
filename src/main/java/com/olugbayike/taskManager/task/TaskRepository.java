package com.olugbayike.taskManager.task;

import jakarta.annotation.Nullable;
import org.hibernate.annotations.processing.SQL;
import org.hibernate.query.SortDirection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
//    @Query(value = "Select t FROM Task t WHERE t.status = :status")
    Page<Task> findByStatus(
            TaskStatus status,
            Pageable pageable
    );

//    @Query(value = "Select t FROM Task t WHERE t.priority = :priority")
    Page<Task> findByPriority(
            TaskPriority priority,
            Pageable pageable
    );

//    @Query(value = "Select t FROM Task t WHERE t.status = :status AND t.priority = :priority")
    Page<Task> findByStatusAndPriority(
            TaskStatus status,
            TaskPriority priority,
            Pageable pageable
    );

    Page<Task> findAllByUserId(
            Pageable pageable,
            Long userId
    );

    Optional<Task> findByIdAndUserId(
            Long id,
            Long userId
    );

    Page<Task> findByStatusAndUserId(
            TaskStatus status,
            Pageable pageable,
            Long userId
    );

    //    @Query(value = "Select t FROM Task t WHERE t.priority = :priority")
    Page<Task> findByPriorityAndUserId(
            TaskPriority priority,
            Pageable pageable,
            Long userId
    );

    //    @Query(value = "Select t FROM Task t WHERE t.status = :status AND t.priority = :priority")
    Page<Task> findByStatusAndPriorityAndUserId(
            TaskStatus status,
            TaskPriority priority,
            Pageable pageable,
            Long userId
    );
}
