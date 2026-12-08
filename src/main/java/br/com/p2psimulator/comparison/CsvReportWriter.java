package br.com.p2psimulator.comparison;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Exporta os resultados comparativos para um arquivo CSV. */
public final class CsvReportWriter {
    public void write(ComparisonReport report, Path output) throws IOException {
        StringBuilder csv = new StringBuilder();
        csv.append("configuracao,no_origem,recurso,ttl,algoritmo,execucoes,encontrados,taxa_sucesso,")
                .append("media_mensagens,media_nos_envolvidos\n");
        for (AlgorithmMetrics metric : report.metrics()) {
            csv.append(escape(report.scenario().configurationPath().toString())).append(',')
                    .append(escape(report.scenario().originNodeId())).append(',')
                    .append(escape(report.scenario().resourceId())).append(',')
                    .append(report.scenario().ttl()).append(',')
                    .append(metric.algorithm()).append(',')
                    .append(metric.executions()).append(',')
                    .append(metric.foundCount()).append(',')
                    .append(metric.successRate()).append(',')
                    .append(metric.averageMessages()).append(',')
                    .append(metric.averageInvolvedNodes()).append('\n');
        }
        Path parent = output.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Files.writeString(output, csv.toString(), StandardCharsets.UTF_8);
    }

    private String escape(String value) {
        return '"' + value.replace("\"", "\"\"") + '"';
    }
}
