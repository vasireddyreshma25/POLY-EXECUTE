package com.polyexecute.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.stereotype.Component;

import com.polyexecute.model.ProcessResult;

/**
 * Executes child processes via ProcessBuilder with strict timeout enforcement,
 * process-tree termination, isolated environment, stdin piping, and bounded output capture.
 */
@Component
public class ProcessRunner {

    public ProcessResult run(
            List<String> command,
            Path workingDirectory,
            Map<String, String> environmentOverrides,
            String stdinInput,
            int timeoutSeconds,
            int maxOutputBytes) throws IOException, InterruptedException {

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(workingDirectory.toFile());
        builder.redirectErrorStream(false);

        if (environmentOverrides != null) {
            Map<String, String> env = builder.environment();
            env.clear();
            env.putAll(environmentOverrides);
        }

        long startNanos = System.nanoTime();
        Process process = builder.start();

        // Write standard input asynchronously and close stdin stream so EOF is signaled.
        CompletableFuture<Void> stdinFuture = CompletableFuture.runAsync(() -> {
            try (OutputStream os = process.getOutputStream()) {
                if (stdinInput != null && !stdinInput.isEmpty()) {
                    os.write(stdinInput.getBytes(StandardCharsets.UTF_8));
                    os.flush();
                }
            } catch (IOException ignored) {
            }
        });

        AtomicBoolean stdoutTruncated = new AtomicBoolean(false);
        AtomicBoolean stderrTruncated = new AtomicBoolean(false);

        CompletableFuture<String> stdoutFuture = CompletableFuture.supplyAsync(
                () -> readBoundedStream(process.getInputStream(), maxOutputBytes, stdoutTruncated));
        CompletableFuture<String> stderrFuture = CompletableFuture.supplyAsync(
                () -> readBoundedStream(process.getErrorStream(), maxOutputBytes, stderrTruncated));

        boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
        boolean timedOut = !finished;

        if (timedOut) {
            terminateProcessTree(process);
            process.waitFor(2, TimeUnit.SECONDS);
        }

        long durationMs = Math.max(1L, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos));
        int exitCode = timedOut ? -1 : process.exitValue();

        stdinFuture.join();
        String stdout = stdoutFuture.join();
        String stderr = stderrFuture.join();

        return new ProcessResult(
                exitCode,
                stdout,
                stderr,
                durationMs,
                timedOut,
                stdoutTruncated.get() || stderrTruncated.get());
    }

    private void terminateProcessTree(Process process) {
        try {
            process.descendants().forEach(handle -> {
                try {
                    handle.destroyForcibly();
                } catch (Exception ignored) {
                }
            });
            process.destroyForcibly();
        } catch (Exception ignored) {
        }
    }

    private String readBoundedStream(InputStream inputStream, int maxBytes, AtomicBoolean truncatedFlag) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int totalRead = 0;

        try (inputStream) {
            int bytesRead;
            while ((bytesRead = inputStream.read(chunk)) != -1) {
                if (totalRead < maxBytes) {
                    int toCopy = Math.min(bytesRead, maxBytes - totalRead);
                    buffer.write(chunk, 0, toCopy);
                    totalRead += toCopy;
                    if (toCopy < bytesRead) {
                        truncatedFlag.set(true);
                    }
                } else {
                    truncatedFlag.set(true);
                }
            }
        } catch (IOException ignored) {
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
