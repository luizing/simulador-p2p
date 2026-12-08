package br.com.p2psimulator.comparison;

import br.com.p2psimulator.model.SearchAlgorithm;

/** Métricas agregadas das execuções de um algoritmo em um cenário. */
public record AlgorithmMetrics(SearchAlgorithm algorithm, int executions, int foundCount,
                               double averageMessages, double averageInvolvedNodes) {
    public double successRate() {
        return (double) foundCount / executions;
    }
}
