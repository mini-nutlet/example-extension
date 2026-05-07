package io.github.mininutlet.ui.config;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.ui.editor.HttpRequestEditor;
import burp.api.montoya.ui.editor.HttpResponseEditor;
import io.github.mininutlet.common.SectionSeparator;
import io.github.mininutlet.core.DetectionEngine;
import io.github.mininutlet.core.EncodingChain;
import io.github.mininutlet.model.*;
import io.github.mininutlet.ui.panel.*;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConfigurationTab extends JPanel {

    private final FlowTabBar flowTabBar;
    private final StageTabBar stageTabBar;
    private final RequestResponsePanel requestResponsePanel;
    private final VariableTablePanel variableTablePanel;
    private final EncoderChainPanel encoderChainPanel;
    private final ExtractionRulePanel extractionRulePanel;
    private final AttackSettingsPanel attackSettingsPanel;
    private final DetectionRulesPanel detectionRulesPanel;
    private final JButton startBtn;
    private final EncodingChain encodingChain;
    private final DetectionEngine detectionEngine;

    private Flow currentFlow;
    private Stage currentStage;
    private Runnable onStartAttack;
    private JComboBox<VariableType> pathTypeCombo;
    private JTextField pathValueField;

    public ConfigurationTab(MontoyaApi api, EncodingChain encodingChain, DetectionEngine detectionEngine) {
        this.encodingChain = encodingChain;
        this.detectionEngine = detectionEngine;
        setLayout(new BorderLayout());

        HttpRequestEditor requestEditor = api.userInterface().createHttpRequestEditor();
        HttpResponseEditor responseEditor = api.userInterface().createHttpResponseEditor();

        flowTabBar = new FlowTabBar();
        stageTabBar = new StageTabBar();
        requestResponsePanel = new RequestResponsePanel(requestEditor, responseEditor);
        variableTablePanel = new VariableTablePanel();
        encoderChainPanel = new EncoderChainPanel(encodingChain);
        extractionRulePanel = new ExtractionRulePanel();
        attackSettingsPanel = new AttackSettingsPanel();
        detectionRulesPanel = new DetectionRulesPanel(detectionEngine);

        startBtn = new JButton("Start Attack");
        startBtn.setPreferredSize(new Dimension(140, 30));
        startBtn.setForeground(Color.WHITE);
        startBtn.setBackground(new Color(200, 50, 10));
        startBtn.addActionListener(e -> { if (onStartAttack != null) onStartAttack.run(); });

        setupTopArea();
        setupMainContent();
    }

    private void setupTopArea() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(flowTabBar, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        flowTabBar.setOnFlowSelected(flow -> refreshFlowView(flow));
        flowTabBar.setOnFlowAdded(() -> {
            int num = flowTabBar.getFlows().size() + 1;
            Flow flow = new Flow("Flow " + num);
            flow.addStage("Stage 1");
            flowTabBar.addFlowTab(flow);
        });
        flowTabBar.setOnFlowClosed(flow -> {
            flowTabBar.closeFlowTab(flow);
            Flow sel = flowTabBar.getSelectedFlow();
            if (sel != null) refreshFlowView(sel);
            else { currentStage = null; stageTabBar.clear(); requestResponsePanel.clearRequest(); requestResponsePanel.clearResponse(); }
        });

        stageTabBar.setOnStageSelected(stage -> refreshStageView(stage));
        stageTabBar.setOnStageClosed((stage, index) -> {
            stageTabBar.closeStageTab(stage, index);
            stageTabBar.refreshStageNames();
            Stage sel = stageTabBar.getSelectedStage();
            if (sel != null) refreshStageView(sel);
        });
    }

    private void refreshFlowView(Flow flow) {
        currentFlow = flow;
        stageTabBar.clear();
        for (Stage s : flow.getStages()) stageTabBar.addStageTab(s);
        if (!flow.getStages().isEmpty()) stageTabBar.selectStage(flow.getStages().get(0));
        updateAvailableStages();
    }

    private void refreshStageView(Stage stage) {
        currentStage = stage;
        requestResponsePanel.setRequestText(stage.getRawRequest());
        requestResponsePanel.setResponseText(stage.getRawResponse());
        variableTablePanel.setVariables(stage.getVariables());
        extractionRulePanel.setRules(stage.getExtractionRules());
        updateAvailableStages();
    }

    private void updateAvailableStages() {
        java.util.List<String> names = new ArrayList<>();
        if (currentFlow != null) {
            for (Stage s : currentFlow.getStages()) names.add(s.getName());
        }
        extractionRulePanel.setAvailableStages(names);
    }

    private void setupMainContent() {
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setResizeWeight(0.6);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(stageTabBar, BorderLayout.WEST);
        leftPanel.add(requestResponsePanel, BorderLayout.CENTER);
        mainSplit.setLeftComponent(leftPanel);

        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 0, 0);

        // Extraction Rules
        rightPanel.add(wrapSection(
            new SectionSeparator("Extraction Rules", "Extract values from responses for variable pool"),
            extractionRulePanel), gbc); gbc.gridy++;

        // Payload config
        gbc.insets = new Insets(12, 0, 0, 0);
        rightPanel.add(new SectionSeparator("Payload", "Configure payload and detection"), gbc); gbc.gridy++;

        Dimension labelSize = new Dimension(100, 24);

        gbc.insets = new Insets(2, 0, 2, 5);
        gbc.gridwidth = 1; gbc.weightx = 0; gbc.gridx = 0;
        JLabel pathLabel = new JLabel("Path");
        pathLabel.setPreferredSize(labelSize);
        rightPanel.add(pathLabel, gbc);
        pathValueField = new JTextField(20);
        gbc.gridx = 1; gbc.weightx = 1.0;
        rightPanel.add(pathValueField, gbc);
        JButton openBtn = new JButton("Open");
        openBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                if (f.isDirectory() || f.getName().endsWith(".pld")) pathValueField.setText(f.getAbsolutePath());
            }
        });
        gbc.gridx = 2; gbc.weightx = 0;
        rightPanel.add(openBtn, gbc); gbc.gridy++;

        gbc.gridx = 0; gbc.weightx = 0;
        JLabel typeLabel = new JLabel("Type");
        typeLabel.setPreferredSize(labelSize);
        rightPanel.add(typeLabel, gbc);
        pathTypeCombo = new JComboBox<>(new VariableType[]{VariableType.FIXED, VariableType.WORDLIST, VariableType.VARIABLE_POOL});
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.gridwidth = 2;
        rightPanel.add(pathTypeCombo, gbc); gbc.gridy++;

        gbc.gridx = 0; gbc.weightx = 0; gbc.gridwidth = 1;
        JLabel drLabel = new JLabel("Detection Rule");
        drLabel.setPreferredSize(labelSize);
        rightPanel.add(drLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.gridwidth = 2;
        rightPanel.add(detectionRulesPanel, gbc); gbc.gridy++;

        // Variables
        gbc.insets = new Insets(12, 0, 0, 0);
        variableTablePanel.setOnVariableSelected(variable -> {
            if (variable != null) {
                pathTypeCombo.setSelectedItem(variable.getType());
                String value = "";
                switch (variable.getType()) {
                    case FIXED: value = variable.getFixedValue(); break;
                    case WORDLIST: value = variable.getPayloadPath(); break;
                    case VARIABLE_POOL: value = variable.getPoolRef(); break;
                }
                pathValueField.setText(value != null ? value : "");
            }
        });
        rightPanel.add(wrapSection(
            new SectionSeparator("Variables", "Define and configure <<VAR>> placeholders"),
            variableTablePanel), gbc); gbc.gridy++;

        // Encoder Chain
        gbc.insets = new Insets(12, 0, 0, 0);
        rightPanel.add(wrapSection(
            new SectionSeparator("Encoder Chain", "Apply encoding chains to payloads"),
            encoderChainPanel), gbc); gbc.gridy++;

        // Attack Settings
        gbc.insets = new Insets(12, 0, 0, 0);
        rightPanel.add(wrapSection(
            new SectionSeparator("Attack Settings", "Threads, delays, and retry behavior"),
            attackSettingsPanel), gbc); gbc.gridy++;

        // Vertical glue
        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        rightPanel.add(Box.createVerticalGlue(), gbc); gbc.gridy++;

        // Start Attack
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(12, 0, 0, 0);
        rightPanel.add(startBtn, gbc);

        JScrollPane rightScroll = new JScrollPane(rightPanel);
        rightScroll.setPreferredSize(new Dimension(360, 400));
        mainSplit.setRightComponent(rightScroll);

        add(mainSplit, BorderLayout.CENTER);
    }

    private JPanel wrapSection(JComponent header, JComponent content) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.add(header);
        wrapper.add(content);
        return wrapper;
    }

    public void setOnStartAttack(Runnable callback) { this.onStartAttack = callback; }

    public void importRequest(String requestText, String responseText) { importRequest(currentFlow, requestText, responseText); }
    public void importRequestToFlow(Flow flow, String requestText, String responseText) { importRequest(flow, requestText, responseText); }

    private void importRequest(Flow flow, String requestText, String responseText) {
        if (flow == null) { flow = new Flow("Flow 1"); }
        if (!flowTabBar.getFlows().contains(flow)) { flowTabBar.addFlowTab(flow); }
        selectFlow(flow);
        var stages = flow.getStages();
        Stage targetStage = null;
        if (!stages.isEmpty()) {
            Stage lastStage = stages.get(stages.size() - 1);
            if (lastStage.getRawRequest() == null || lastStage.getRawRequest().isEmpty()) targetStage = lastStage;
        }
        if (targetStage == null) {
            int num = stages.size() + 1;
            targetStage = flow.addStage("Stage " + num);
            stageTabBar.addStageTab(targetStage);
        }
        targetStage.setRawRequest(requestText);
        targetStage.setRawResponse(responseText);
        detectVariables(targetStage, requestText);
        stageTabBar.selectStage(targetStage);
    }

    public java.util.List<Flow> getAllFlows() { return flowTabBar.getFlows(); }
    public void selectFlow(Flow flow) { flowTabBar.selectFlow(flow); }

    private void detectVariables(Stage stage, String requestText) {
        Pattern pattern = Pattern.compile("<<(\\w+)>>");
        Matcher matcher = pattern.matcher(requestText);
        while (matcher.find()) {
            String varName = matcher.group(1);
            boolean exists = stage.getVariables().stream().anyMatch(v -> v.getName().equals(varName));
            if (!exists) stage.getVariables().add(new Variable(varName, VariableType.FIXED));
        }
    }

    public void createDefaultFlow() {
        Flow flow = new Flow("Flow 1");
        flow.addStage("Stage 1");
        flowTabBar.addFlowTab(flow);
    }

    public Flow getCurrentFlow() { return currentFlow; }

    public void applyCurrentSettings() {
        if (currentStage != null) currentStage.setRawRequest(requestResponsePanel.getRequestText());
        if (currentFlow != null) {
            attackSettingsPanel.applyTo(currentFlow.getAttackConfig());
            currentFlow.getEnabledDetectionRules().clear();
            String rule = detectionRulesPanel.getSelectedRule();
            if (rule != null) currentFlow.getEnabledDetectionRules().add(rule);
        }
    }
}
