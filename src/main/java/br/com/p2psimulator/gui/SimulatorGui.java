package br.com.p2psimulator.gui;

import br.com.p2psimulator.application.SearchRunner;
import br.com.p2psimulator.model.SearchAlgorithm;
import br.com.p2psimulator.model.SearchResult;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.nio.file.Path;
import java.util.concurrent.ExecutionException;

/** Interface gráfica simples para configurar e executar buscas P2P. */
public final class SimulatorGui extends JFrame {
    private final JTextField configField = new JTextField(30);
    private final JTextField nodeField = new JTextField("N1", 12);
    private final JTextField resourceField = new JTextField("R1", 12);
    private final JTextField ttlField = new JTextField("3", 12);
    private final JComboBox<SearchAlgorithm> algorithmBox = new JComboBox<>(SearchAlgorithm.values());
    private final JTextField seedField = new JTextField(12);
    private final JButton executeButton = new JButton("Executar busca");
    private final JTextArea resultArea = new JTextArea(10, 48);

    public SimulatorGui() {
        super("Simulador de Busca P2P");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(createContent());
        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimulatorGui().setVisible(true));
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(createForm(), BorderLayout.NORTH);

        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        content.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        return content;
    }

    private JPanel createForm() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(4, 4, 4, 4);
        constraints.anchor = GridBagConstraints.WEST;

        addRow(form, constraints, 0, "Arquivo JSON:", configField);
        JButton browseButton = new JButton("Procurar...");
        browseButton.addActionListener(this::chooseConfigurationFile);
        constraints.gridx = 2;
        constraints.gridy = 0;
        form.add(browseButton, constraints);
        addRow(form, constraints, 1, "Nó de origem:", nodeField);
        addRow(form, constraints, 2, "Recurso:", resourceField);
        addRow(form, constraints, 3, "TTL:", ttlField);
        addRow(form, constraints, 4, "Algoritmo:", algorithmBox);
        addRow(form, constraints, 5, "Semente (opcional):", seedField);

        executeButton.addActionListener(this::executeSearch);
        constraints.gridx = 1;
        constraints.gridy = 6;
        constraints.anchor = GridBagConstraints.EAST;
        form.add(executeButton, constraints);
        return form;
    }

    private void addRow(JPanel form, GridBagConstraints constraints, int row, String label, java.awt.Component field) {
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.anchor = GridBagConstraints.WEST;
        form.add(new JLabel(label), constraints);
        constraints.gridx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        form.add(field, constraints);
        constraints.fill = GridBagConstraints.NONE;
        constraints.weightx = 0;
    }

    private void chooseConfigurationFile(ActionEvent event) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Arquivos JSON", "json"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            configField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void executeSearch(ActionEvent event) {
        try {
            Path configuration = Path.of(required(configField.getText(), "Informe o arquivo JSON."));
            String nodeId = required(nodeField.getText(), "Informe o nó de origem.");
            String resourceId = required(resourceField.getText(), "Informe o recurso.");
            int ttl = Integer.parseInt(required(ttlField.getText(), "Informe o TTL."));
            Long seed = parseOptionalSeed(seedField.getText());
            SearchAlgorithm algorithm = (SearchAlgorithm) algorithmBox.getSelectedItem();

            executeButton.setEnabled(false);
            resultArea.setText("Executando busca...");
            new SwingWorker<SearchResult, Void>() {
                @Override
                protected SearchResult doInBackground() throws Exception {
                    return new SearchRunner().execute(configuration, nodeId, resourceId, ttl, algorithm, seed);
                }

                @Override
                protected void done() {
                    executeButton.setEnabled(true);
                    try {
                        showResult(get());
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                        showError("Execução interrompida.");
                    } catch (ExecutionException exception) {
                        Throwable cause = exception.getCause();
                        showError(cause == null ? exception.getMessage() : cause.getMessage());
                    }
                }
            }.execute();
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void showResult(SearchResult result) {
        resultArea.setText("Resultado: " + (result.isFound() ? "ENCONTRADO" : "NÃO ENCONTRADO") + "\n"
                + "Recurso: " + result.getResourceId() + "\n"
                + "Nó com o recurso: " + result.getFoundAtNodeId().orElse("-") + "\n"
                + "Mensagens trocadas: " + result.getMessageCount() + "\n"
                + "Nós envolvidos: " + result.getInvolvedNodeCount() + "\n"
                + "Rastro de transmissões: " + String.join(" -> ", result.getPath()));
    }

    private void showError(String message) {
        resultArea.setText("Erro: " + message);
        JOptionPane.showMessageDialog(this, message, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private String required(String value, String message) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(message);
        return value.trim();
    }

    private Long parseOptionalSeed(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("A semente deve ser um número inteiro.");
        }
    }
}
