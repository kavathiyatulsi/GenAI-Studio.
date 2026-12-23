package com.genaistudio.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "evaluation_runs")
public class EvaluationRun {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 60)
    private String task;
    @Column(nullable = false, columnDefinition = "text")
    private String prompt;
    @Column(nullable = false, columnDefinition = "text")
    private String settings;
    @Column(nullable = false, columnDefinition = "text")
    private String output;
    private Double score;
    @Column(name = "latency_ms", nullable = false)
    private long latencyMs;
    @Column(name = "token_count", nullable = false)
    private int tokenCount;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected EvaluationRun() {}

    public EvaluationRun(String task, String prompt, String settings, String output,
                         Double score, long latencyMs, int tokenCount) {
        this.task = task;
        this.prompt = prompt;
        this.settings = settings;
        this.output = output;
        this.score = score;
        this.latencyMs = latencyMs;
        this.tokenCount = tokenCount;
    }

    public Long getId() { return id; }
    public String getTask() { return task; }
    public String getPrompt() { return prompt; }
    public String getSettings() { return settings; }
    public String getOutput() { return output; }
    public Double getScore() { return score; }
    public long getLatencyMs() { return latencyMs; }
    public int getTokenCount() { return tokenCount; }
    public Instant getCreatedAt() { return createdAt; }
}
