package br.com.codeborges.todolist.task;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity(name = "tb_tasks")
public class TaskModel {

    @Id
    @GeneratedValue(generator = "UUID")
    private UUID id;

    private String description;

    @Column(length = 50)
    private String title;

    @Enumerated(EnumType.STRING)
    private String priority;

    private LocalDateTime startAt;

    private LocalDateTime endAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    private UUID userId;

    public void setPriority(String priority) throws Exception {
        if (priority == null || !priority.equals("LOW") || !priority.equals("MEDIUM") || !priority.equals("HIGH")) {
            throw new Exception("Priority cannot be " + priority + ". Allowed values: LOW, MEDIUM, HIGH");
        }

        this.priority = priority;
    }

    public void setTitle(String title) throws Exception {
        if (title.length() > 50) {
            throw new Exception("The 'title' field must be at most 50 characters long.");
        }

        this.title = title;
    }

    public void setStartAt(LocalDateTime startAt) throws Exception {
        var currentDate = LocalDateTime.now();

        if (currentDate.isAfter(startAt)) {
            throw new Exception("The start date cannot be in the past.");
        }

        if (startAt.isAfter(endAt)) {
            throw new Exception("The start date cannot be after the end date.");
        }

        this.startAt = startAt;
    }

    public void setEndAt(LocalDateTime endAt) throws Exception {
        var currentDate = LocalDateTime.now();

        if (currentDate.isAfter(endAt)) {
            throw new Exception("The end date cannot be in the past.");
        }

        if (endAt.isAfter(startAt)) {
            throw new Exception("The start date cannot be after the end date.");
        }

        this.endAt = endAt;
    }

}
