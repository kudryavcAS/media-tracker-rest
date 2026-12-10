package io.github.kudryavcAS.mediatracker.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin")
@ConditionalOnProperty(name = "app.admin.shutdown-enabled", havingValue = "true", matchIfMissing = true)
@Tag(name = "Admin", description = "Local application lifecycle control")
public class AdminController {

    private final ApplicationContext applicationContext;
    private final AtomicBoolean shuttingDown = new AtomicBoolean(false);

    public AdminController(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @PostMapping("/shutdown")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Shut down the application", description = "Gracefully stops the backend process. Intended for local single-user use only.")
    public void shutdown() {
        if (!shuttingDown.compareAndSet(false, true)) {
            log.info("Shutdown already in progress");
            return;
        }

        log.info("Shutdown requested via API");
        Thread shutdownThread = new Thread(() -> {
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            SpringApplication.exit(applicationContext, () -> 0);
        }, "app-shutdown");
        shutdownThread.setDaemon(true);
        shutdownThread.start();
    }
}