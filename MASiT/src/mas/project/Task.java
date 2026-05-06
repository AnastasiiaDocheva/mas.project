package mas.project;

import java.io.Serializable;
import java.util.UUID;

public class Task implements Serializable {
    private String id;
    private String description;
    private int complexity;
    private long createdAt;

    public Task(String description, int complexity) {
        this.id = UUID.randomUUID().toString();
        this.description = description;
        this.complexity = complexity;
        this.createdAt = System.currentTimeMillis();
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public int getComplexity() {
        return complexity;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Task{" +
                "id='" + id + '\'' +
                ", description='" + description + '\'' +
                ", complexity=" + complexity +
                '}';
    }
}
