package br.com.p2psimulator.chart;

import br.com.p2psimulator.model.SearchAlgorithm;

/** Linha normalizada de um relatório CSV comparativo. */
record ComparisonMetricRow(String configuration, SearchAlgorithm algorithm, int executions, int foundCount,
                           double successRate, double averageMessages, double averageInvolvedNodes) {
}
