package br.com.p2psimulator.chart;

import br.com.p2psimulator.model.SearchAlgorithm;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Gera gráficos de barras SVG a partir dos relatórios CSV comparativos. */
public final class ComparisonChartGenerator {
    private static final String[] COLORS = {"#2563eb", "#dc2626", "#16a34a", "#9333ea", "#ea580c", "#0891b2"};

    public List<Path> generate(List<Path> inputs, Path outputDirectory) throws IOException {
        List<ComparisonMetricRow> rows = new CsvComparisonReportReader().read(inputs);
        Files.createDirectories(outputDirectory);
        List<Path> outputs = List.of(
                outputDirectory.resolve("media-mensagens.svg"),
                outputDirectory.resolve("media-nos-envolvidos.svg"),
                outputDirectory.resolve("taxa-sucesso.svg"));
        writeChart(rows, outputs.get(0), "Média de mensagens por algoritmo", "Mensagens", Metric.MESSAGES);
        writeChart(rows, outputs.get(1), "Média de nós envolvidos por algoritmo", "Nós envolvidos", Metric.INVOLVED_NODES);
        writeChart(rows, outputs.get(2), "Taxa de sucesso por algoritmo", "Sucesso (%)", Metric.SUCCESS_RATE);
        return outputs;
    }

    private void writeChart(List<ComparisonMetricRow> rows, Path output, String title, String yLabel, Metric metric)
            throws IOException {
        List<String> configurations = configurations(rows);
        double maxValue = metric.max(rows);
        double axisMax = metric == Metric.SUCCESS_RATE ? 100 : niceMaximum(maxValue);
        String svg = renderSvg(rows, configurations, title, yLabel, metric, axisMax);
        Files.writeString(output, svg, StandardCharsets.UTF_8);
    }

    private String renderSvg(List<ComparisonMetricRow> rows, List<String> configurations, String title, String yLabel,
                             Metric metric, double axisMax) {
        int width = 1080;
        int height = 680;
        int left = 95;
        int right = 35;
        int top = 100;
        int bottom = 170;
        double plotWidth = width - left - right;
        double plotHeight = height - top - bottom;
        Map<String, Map<SearchAlgorithm, ComparisonMetricRow>> indexed = index(rows);
        StringBuilder svg = new StringBuilder();
        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(width)
                .append("\" height=\"").append(height).append("\" viewBox=\"0 0 ").append(width).append(' ')
                .append(height).append("\">\n<style>text{font-family:Arial,sans-serif;fill:#1f2937}.grid{stroke:#d1d5db;stroke-width:1}.axis{stroke:#4b5563;stroke-width:1.5}.label{font-size:13px}.title{font-size:22px;font-weight:bold}.legend{font-size:12px}</style>\n")
                .append("<rect width=\"100%\" height=\"100%\" fill=\"white\"/>\n")
                .append("<text class=\"title\" x=\"").append(width / 2).append("\" y=\"42\" text-anchor=\"middle\">")
                .append(escape(title)).append("</text>\n");

        for (int tick = 0; tick <= 5; tick++) {
            double value = axisMax * tick / 5;
            double y = top + plotHeight - (plotHeight * tick / 5);
            svg.append("<line class=\"grid\" x1=\"").append(left).append("\" y1=\"").append(format(y))
                    .append("\" x2=\"").append(width - right).append("\" y2=\"").append(format(y)).append("\"/>\n")
                    .append("<text class=\"label\" x=\"").append(left - 12).append("\" y=\"").append(format(y + 5))
                    .append("\" text-anchor=\"end\">").append(format(value)).append("</text>\n");
        }
        svg.append("<line class=\"axis\" x1=\"").append(left).append("\" y1=\"").append(top)
                .append("\" x2=\"").append(left).append("\" y2=\"").append(top + plotHeight).append("\"/>\n")
                .append("<line class=\"axis\" x1=\"").append(left).append("\" y1=\"").append(top + plotHeight)
                .append("\" x2=\"").append(width - right).append("\" y2=\"").append(top + plotHeight).append("\"/>\n")
                .append("<text class=\"label\" transform=\"translate(22 ").append(top + plotHeight / 2)
                .append(") rotate(-90)\" text-anchor=\"middle\">").append(escape(yLabel)).append("</text>\n");

        double categoryWidth = plotWidth / SearchAlgorithm.values().length;
        double groupWidth = categoryWidth * 0.76;
        double barWidth = groupWidth / configurations.size();
        for (int algorithmIndex = 0; algorithmIndex < SearchAlgorithm.values().length; algorithmIndex++) {
            SearchAlgorithm algorithm = SearchAlgorithm.values()[algorithmIndex];
            double categoryStart = left + algorithmIndex * categoryWidth + (categoryWidth - groupWidth) / 2;
            for (int configIndex = 0; configIndex < configurations.size(); configIndex++) {
                String configuration = configurations.get(configIndex);
                ComparisonMetricRow row = indexed.get(configuration).get(algorithm);
                if (row == null) continue;
                double value = metric.value(row);
                double barHeight = value / axisMax * plotHeight;
                double x = categoryStart + configIndex * barWidth;
                double y = top + plotHeight - barHeight;
                svg.append("<rect x=\"").append(format(x)).append("\" y=\"").append(format(y))
                        .append("\" width=\"").append(format(Math.max(1, barWidth - 3))).append("\" height=\"")
                        .append(format(barHeight)).append("\" fill=\"").append(COLORS[configIndex % COLORS.length]).append("\"/>\n");
            }
            double x = left + algorithmIndex * categoryWidth + categoryWidth / 2;
            svg.append("<text class=\"label\" x=\"").append(format(x)).append("\" y=\"")
                    .append(top + plotHeight + 25).append("\" text-anchor=\"middle\">").append(algorithm).append("</text>\n");
        }

        for (int index = 0; index < configurations.size(); index++) {
            int x = left + index * 190;
            int y = height - 60;
            svg.append("<rect x=\"").append(x).append("\" y=\"").append(y - 11).append("\" width=\"12\" height=\"12\" fill=\"")
                    .append(COLORS[index % COLORS.length]).append("\"/>")
                    .append("<text class=\"legend\" x=\"").append(x + 18).append("\" y=\"").append(y).append("\">")
                    .append(escape(displayName(configurations.get(index)))).append("</text>\n");
        }
        return svg.append("</svg>\n").toString();
    }

    private List<String> configurations(List<ComparisonMetricRow> rows) {
        Set<String> names = new LinkedHashSet<>();
        for (ComparisonMetricRow row : rows) names.add(row.configuration());
        return new ArrayList<>(names);
    }

    private Map<String, Map<SearchAlgorithm, ComparisonMetricRow>> index(List<ComparisonMetricRow> rows) {
        Map<String, Map<SearchAlgorithm, ComparisonMetricRow>> indexed = new LinkedHashMap<>();
        for (ComparisonMetricRow row : rows) {
            indexed.computeIfAbsent(row.configuration(), key -> new LinkedHashMap<>()).put(row.algorithm(), row);
        }
        return indexed;
    }

    private double niceMaximum(double value) {
        if (value <= 1) return 1;
        double magnitude = Math.pow(10, Math.floor(Math.log10(value)));
        return Math.ceil(value / magnitude) * magnitude;
    }

    private String displayName(String configuration) {
        String normalized = configuration.replace('\\', '/');
        int separator = normalized.lastIndexOf('/');
        return separator >= 0 ? normalized.substring(separator + 1) : normalized;
    }

    private String format(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private enum Metric {
        MESSAGES {
            @Override double value(ComparisonMetricRow row) { return row.averageMessages(); }
        },
        INVOLVED_NODES {
            @Override double value(ComparisonMetricRow row) { return row.averageInvolvedNodes(); }
        },
        SUCCESS_RATE {
            @Override double value(ComparisonMetricRow row) { return row.successRate() * 100; }
        };

        abstract double value(ComparisonMetricRow row);

        double max(List<ComparisonMetricRow> rows) {
            return rows.stream().mapToDouble(this::value).max().orElse(1);
        }
    }
}
