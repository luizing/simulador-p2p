package br.com.p2psimulator.chart;

import br.com.p2psimulator.model.SearchAlgorithm;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Lê os CSVs produzidos pelo módulo de comparação. */
final class CsvComparisonReportReader {
    List<ComparisonMetricRow> read(List<Path> inputs) throws IOException {
        List<ComparisonMetricRow> rows = new ArrayList<>();
        for (Path input : inputs) {
            List<String> lines = Files.readAllLines(input, StandardCharsets.UTF_8);
            if (lines.isEmpty()) throw new IllegalArgumentException("CSV vazio: " + input);
            for (int index = 1; index < lines.size(); index++) {
                if (lines.get(index).isBlank()) continue;
                List<String> fields = parseLine(lines.get(index));
                if (fields.size() != 10) {
                    throw new IllegalArgumentException("linha CSV inválida em " + input + ": " + (index + 1));
                }
                try {
                    rows.add(new ComparisonMetricRow(fields.get(0), SearchAlgorithm.valueOf(fields.get(4)),
                            Integer.parseInt(fields.get(5)), Integer.parseInt(fields.get(6)),
                            Double.parseDouble(fields.get(7)), Double.parseDouble(fields.get(8)),
                            Double.parseDouble(fields.get(9))));
                } catch (IllegalArgumentException exception) {
                    throw new IllegalArgumentException("valor inválido em " + input + ", linha " + (index + 1), exception);
                }
            }
        }
        if (rows.isEmpty()) throw new IllegalArgumentException("nenhuma métrica encontrada nos CSVs informados");
        return rows;
    }

    private List<String> parseLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int index = 0; index < line.length(); index++) {
            char current = line.charAt(index);
            if (current == '"') {
                if (quoted && index + 1 < line.length() && line.charAt(index + 1) == '"') {
                    field.append('"');
                    index++;
                } else {
                    quoted = !quoted;
                }
            } else if (current == ',' && !quoted) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(current);
            }
        }
        if (quoted) throw new IllegalArgumentException("aspas não terminadas no CSV");
        fields.add(field.toString());
        return fields;
    }
}
