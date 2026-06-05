package com.hrms.hrm.repository;

import com.hrms.hrm.model.Task;
import com.hrms.hrm.model.Task.TaskStatus;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {

    // JOIN FETCH assignedTo (Employee) + attachments in one query
    @Query("SELECT DISTINCT t FROM Task t " +
           "LEFT JOIN FETCH t.assignedTo " +
           "LEFT JOIN FETCH t.attachments " +
           "WHERE t.assignedTo.id = :employeeId")
    List<Task> findByAssignedToId(@Param("employeeId") UUID employeeId, Sort sort);

    // JOIN FETCH assignedTo + attachments for status-based query
    @Query("SELECT DISTINCT t FROM Task t " +
           "LEFT JOIN FETCH t.assignedTo " +
           "LEFT JOIN FETCH t.attachments " +
           "WHERE t.status = :status")
    List<Task> findByStatus(@Param("status") TaskStatus status);

}
