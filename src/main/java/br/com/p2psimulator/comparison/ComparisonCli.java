package br.com.p2psimulator.comparison;

import br.com.p2psimulator.model.SearchAlgorithm;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Ponto de entrada para gerar um relatório CSV de comparação. */
public final class ComparisonCli {
    private static final String USAGE = """
            Uso:
              java br.com.p2psimulator.comparison.ComparisonCli \\
                --config <rede.json> --node <N1> --resource <R1> --ttl <n> --output <relatorio.csv> \\
                [--trials <n>] [--seed <n>]
            """;

    private ComparisonCli() {
    }

    public static void main(String[] args) {
        try {
            Map<String, String> options = parse(args);
            ComparisonScenario scenario = new ComparisonScenario(
                    Path.of(required(options, "config")),
                    required(options, "node"),
                    required(options, "resource"),
                    integer(required(options, "ttl"), "--ttl"),
                    options.containsKey("trials") ? integer(options.get("trials"), "--trials") : 30,
                    options.containsKey("seed") ? longValue(options.get("seed"), "--seed") : 42L);
            Path output = Path.of(required(options, "output"));
            ComparisonReport report = new ComparisonRunner().run(scenario);
            new CsvReportWriter().write(report, output);
            printSummary(report);
            System.out.println("Relatório criado em: " + output.toAbsolutePath());
        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("Erro: " + exception.getMessage());
            System.err.println(USAGE);
            System.exit(2);
        }
    }

    private static void printSummary(ComparisonReport report) {
        System.out.printf("%-24s %10s %12s %16s%n", "Algoritmo", "Sucesso", "Média msgs", "Média nós");
        for (AlgorithmMetrics metric : report.metrics()) {
            System.out.printf("%-24s %9.1f%% %12.2f %16.2f%n", metric.algorithm(),
                    metric.successRate() * 100, metric.averageMessages(), metric.averageInvolvedNodes());
        }
    }

    private static Map<String, String> parse(String[] args) {
        Map<String, String> options = new HashMap<>();
        for (int index = 0; index < args.length; index++) {
            String option = args[index];
            if (!option.startsWith("--")) throw new IllegalArgumentException("argumento inválido: " + option);
            String name = option.substring(2);
            if (!name.matches("config|node|resource|ttl|output|trials|seed")) {
                throw new IllegalArgumentException("opção desconhecida: " + option);
            }
            if (index + 1 >= args.length || args[index + 1].startsWith("--")) {
                throw new IllegalArgumentException("valor ausente para " + option);
            }
            if (options.put(name, args[++index]) != null) throw new IllegalArgumentException("opção repetida: " + option);
        }
        return options;
    }

    private static String required(Map<String, String> options, String name) {
        String value = options.get(name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("opção obrigatória ausente: --" + name);
        return value;
    }

    private static int integer(String value, String name) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(name + " deve ser um número inteiro");
        }
    }

    private static long longValue(String value, String name) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(name + " deve ser um número inteiro");
        }
    }
}
