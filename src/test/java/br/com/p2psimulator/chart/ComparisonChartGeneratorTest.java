package br.com.p2psimulator.chart;

import br.com.p2psimulator.comparison.ComparisonReport;
import br.com.p2psimulator.comparison.ComparisonRunner;
import br.com.p2psimulator.comparison.ComparisonScenario;
import br.com.p2psimulator.comparison.CsvReportWriter;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Teste executável da leitura de CSV e geração dos gráficos SVG. */
public final class ComparisonChartGeneratorTest {
    private ComparisonChartGeneratorTest() {
    }

    public static void main(String[] args) throws Exception {
        Path temporaryDirectory = Files.createTempDirectory("p2p-charts-");
        Path reportFile = temporaryDirectory.resolve("linha.csv");
        ComparisonReport report = new ComparisonRunner().run(new ComparisonScenario(
                Path.of("examples/topologies/linha.json"), "N1", "TARGET", 4, 3, 1L));
        new CsvReportWriter().write(report, reportFile);

        List<Path> charts = new ComparisonChartGenerator().generate(List.of(reportFile), temporaryDirectory.resolve("charts"));
        if (charts.size() != 3 || charts.stream().anyMatch(path -> !Files.isRegularFile(path))) {
            throw new AssertionError("os três gráficos SVG deveriam ser criados");
        }
        String svg = Files.readString(charts.get(0));
        if (!svg.startsWith("<svg")) throw new AssertionError("o arquivo gerado não é SVG");
        System.out.println("ComparisonChartGeneratorTest: OK");
    }
}
