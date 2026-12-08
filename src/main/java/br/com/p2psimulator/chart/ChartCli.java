package br.com.p2psimulator.chart;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Ponto de entrada para criar gráficos SVG a partir de CSVs comparativos. */
public final class ChartCli {
    private ChartCli() {
    }

    public static void main(String[] args) {
        try {
            List<Path> inputs = new ArrayList<>();
            Path outputDirectory = null;
            for (int index = 0; index < args.length; index++) {
                switch (args[index]) {
                    case "--input" -> inputs.add(Path.of(value(args, ++index, "--input")));
                    case "--output-dir" -> outputDirectory = Path.of(value(args, ++index, "--output-dir"));
                    default -> throw new IllegalArgumentException("opção desconhecida: " + args[index]);
                }
            }
            if (inputs.isEmpty() || outputDirectory == null) {
                throw new IllegalArgumentException("use --input <arquivo.csv> ao menos uma vez e --output-dir <diretório>");
            }
            for (Path output : new ComparisonChartGenerator().generate(inputs, outputDirectory)) {
                System.out.println("Gráfico criado: " + output.toAbsolutePath());
            }
        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("Erro: " + exception.getMessage());
            System.err.println("Uso: java br.com.p2psimulator.chart.ChartCli --input <arquivo.csv> [--input <arquivo.csv> ...] --output-dir <diretório>");
            System.exit(2);
        }
    }

    private static String value(String[] args, int index, String option) {
        if (index >= args.length || args[index].startsWith("--")) throw new IllegalArgumentException("valor ausente para " + option);
        return args[index];
    }
}
