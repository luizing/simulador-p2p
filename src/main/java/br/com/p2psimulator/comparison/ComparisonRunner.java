package br.com.p2psimulator.comparison;

import br.com.p2psimulator.application.SearchRunner;
import br.com.p2psimulator.config.NetworkConfigurationReader;
import br.com.p2psimulator.model.Network;
import br.com.p2psimulator.model.SearchAlgorithm;
import br.com.p2psimulator.model.SearchRequest;
import br.com.p2psimulator.model.SearchResult;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Executa todos os algoritmos com parâmetros equivalentes e agrega suas métricas. */
public final class ComparisonRunner {
    public ComparisonReport run(ComparisonScenario scenario) throws IOException {
        Network network = new NetworkConfigurationReader().read(scenario.configurationPath()).getNetwork();
        SearchRunner runner = new SearchRunner();
        List<AlgorithmMetrics> metrics = new ArrayList<>();

        for (SearchAlgorithm algorithm : SearchAlgorithm.values()) {
            int executions = isRandomWalk(algorithm) ? scenario.randomWalkTrials() : 1;
            int foundCount = 0;
            long messageTotal = 0;
            long involvedNodeTotal = 0;

            for (int trial = 0; trial < executions; trial++) {
                Long seed = isRandomWalk(algorithm) ? scenario.seed() + trial : null;
                SearchRequest request = new SearchRequest(scenario.originNodeId(), scenario.resourceId(),
                        scenario.ttl(), algorithm);
                SearchResult result = runner.execute(network, request, seed);
                if (result.isFound()) foundCount++;
                messageTotal += result.getMessageCount();
                involvedNodeTotal += result.getInvolvedNodeCount();
            }
            metrics.add(new AlgorithmMetrics(algorithm, executions, foundCount,
                    (double) messageTotal / executions, (double) involvedNodeTotal / executions));
        }
        return new ComparisonReport(scenario, metrics);
    }

    private boolean isRandomWalk(SearchAlgorithm algorithm) {
        return algorithm == SearchAlgorithm.RANDOM_WALK || algorithm == SearchAlgorithm.INFORMED_RANDOM_WALK;
    }
}
