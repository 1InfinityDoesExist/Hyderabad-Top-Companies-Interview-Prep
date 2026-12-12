package com.codivora.education.deadlockfix;

public record TransferOutcome(int completed, int abandonedAttempts, boolean stillStuck) {}
