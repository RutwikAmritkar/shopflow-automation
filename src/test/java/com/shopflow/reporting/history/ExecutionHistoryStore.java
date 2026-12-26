package com.shopflow.reporting.history;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.shopflow.reporting.models.ExecutionSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Atomic JSON persistence and resilient reader for historical ExecutionSummary records.
 */
public class ExecutionHistoryStore {

    private static final Logger log = LoggerFactory.getLogger(ExecutionHistoryStore.class);

    private final Path historyDir;
    private final ObjectMapper mapper;

    public ExecutionHistoryStore() {
        this(Path.of("target", "history"));
    }

    public ExecutionHistoryStore(Path historyDir) {
        this.historyDir = historyDir;
        this.mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    public Path save(ExecutionSummary summary) {
        try {
            Files.createDirectories(historyDir);
            Path target = historyDir.resolve("execution-" + summary.executionId() + ".json");
            Path temp = historyDir.resolve("execution-" + summary.executionId() + ".tmp");
            mapper.writeValue(temp.toFile(), summary);
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            return target;
        } catch (IOException e) {
            log.warn("Failed to persist execution history: {}", e.getMessage());
            return null;
        }
    }

    public List<ExecutionSummary> loadAll() {
        if (!Files.exists(historyDir)) {
            return List.of();
        }
        List<ExecutionSummary> summaries = new ArrayList<>();
        try (Stream<Path> files = Files.list(historyDir)) {
            files.filter(p -> p.getFileName().toString().endsWith(".json"))
                    .sorted()
                    .forEach(p -> readSummary(p).ifPresent(summaries::add));
        } catch (IOException e) {
            log.warn("Could not list history directory {}: {}", historyDir, e.getMessage());
        }
        return summaries;
    }

    public Optional<ExecutionSummary> readSummary(Path file) {
        try {
            ExecutionSummary summary = mapper.readValue(file.toFile(), ExecutionSummary.class);
            if (!ExecutionSummary.CURRENT_SCHEMA_VERSION.equals(summary.schemaVersion())) {
                log.warn("Skipping unsupported history schema '{}' in {}", summary.schemaVersion(), file);
                return Optional.empty();
            }
            return Optional.of(summary);
        } catch (IOException e) {
            log.warn("Skipping malformed history file {}: {}", file, e.getMessage());
            return Optional.empty();
        }
    }
}
