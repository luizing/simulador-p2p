package br.com.p2psimulator.comparison;

import java.util.List;
import java.util.Objects;

/** Resultado consolidado de um cenário comparativo. */
public record ComparisonReport(ComparisonScenario scenario, List<AlgorithmMetrics> metrics) {
    public ComparisonReport {
        Objects.requireNonNull(scenario, "scenario não pode ser nulo");
        metrics = List.copyOf(metrics);
    }
}
