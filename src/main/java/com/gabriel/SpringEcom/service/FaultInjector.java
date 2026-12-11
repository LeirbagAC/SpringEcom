package com.gabriel.SpringEcom.service;

import com.gabriel.SpringEcom.exceptions.FaultInjectedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class FaultInjector {

    private final Mode mode;
    private final long delayMs;
    private final double errorProbability;
    private final Random random;

    public FaultInjector(
            @Value("${fault.mode:NONE}") Mode mode,
            @Value("${fault.delay-ms:800}") long delayMs,
            @Value("${fault.error-probability:0.0}") double errorProbability,
            @Value("${fault.seed:42}") long seed
    ) {
        if (delayMs < 0) {
            throw new IllegalArgumentException("fault.delay-ms não pode ser negativo.");
        }
        if (!Double.isFinite(errorProbability) || errorProbability < 0.0 || errorProbability > 1.0) {
            throw new IllegalArgumentException("fault.error-probability deve estar entre 0.0 e 1.0.");
        }
        this.mode = mode;
        this.delayMs = delayMs;
        this.errorProbability = errorProbability;
        this.random = new Random(seed);
    }

    public void inject() {
        if (mode == Mode.DELAY) {
            delay();
        } else if (mode == Mode.ERROR && random.nextDouble() < errorProbability) {
            throw new FaultInjectedException("Falha de estoque injetada.");
        }
    }

    private void delay() {
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new FaultInjectedException("Atraso da falha injetada foi interrompido.", ex);
        }
    }

    public enum Mode {
        NONE,
        DELAY,
        ERROR
    }
}
