package io.github.mininutlet.ui.config;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.ui.editor.HttpRequestEditor;
import burp.api.montoya.ui.editor.HttpResponseEditor;
import io.github.mininutlet.common.BurpStyleButton;
import io.github.mininutlet.common.SectionSeparator;
import io.github.mininutlet.core.DetectionEngine;
import io.github.mininutlet.core.EncodingChain;
import io.github.mininutlet.model.*;
import io.github.mininutlet.ui.panel.*;

import javax.swing.*;
import java.awt.*;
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
    private final BurpStyleButton startBtn;
    private final EncodingChain encodingChain;
    private final DetectionEngine detectionEngine;
    private JPanel rightPanel;

    private Flow currentFlow;
    private Stage currentStage;
    private Runnable onStartAttack;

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

        startBtn = new BurpStyleButton("Start Attack");
        startBtn.setPreferredSize(new Dimension(120, 32));
        startBtn.setForeground(Color.WHITE);
        startBtn.setBackground(new Color(200, 50, 10));
        startBtn.setFont(startBtn.getFont().deriveFont(Font.BOLD));
        startBtn.addActionListener(e -> {
            if (onStartAttack != null) onStartAttack.run();
        });

        setupFlowBar();
        setupMainContent();
    }

    private void setupFlowBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(flowTabBar, BorderLayout.CENTER);

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnWrap.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        btnWrap.add(startBtn);
        topBar.add(btnWrap, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        flowTabBar.setOnFlowSelected(flow -> {
            currentFlow = flow;
            stageTabBar.clear();
            for (Stage stage : flow.getStages()) {
                stageTabBar.addStageTab(stage);
            }
            if (!flow.getStages().isEmpty()) {
                stageTabBar.selectStage(flow.getStages().get(0));
            }
        });
        flowTabBar.setOnFlowAdded(() -> {
            int num = flowTabBar.getFlows().size() + 1;
            Flow flow = new Flow("Flow " + num);
            flow.addStage("Stage 1");
            flowTabBar.addFlowTab(flow);
        });
        flowTabBar.setOnFlowClosed(flow -> {
            flowTabBar.closeFlowTab(flow);
            Flow selected = flowTabBar.getSelectedFlow();
            currentFlow = selected;
            if (selected != null) {
                stageTabBar.clear();
                for (Stage stage : selected.getStages()) {
                    stageTabBar.addStageTab(stage);
                }
                if (!selected.getStages().isEmpty()) {
                    stageTabBar.selectStage(selected.getStages().get(0));
                }
            } else {
                currentStage = null;
                stageTabBar.clear();
                requestResponsePanel.clearRequest();
                requestResponsePanel.clearResponse();
            }
        });

        stageTabBar.setOnStageSelected(stage -> {
            currentStage = stage;
            requestResponsePanel.setRequestText(stage.getRawRequest());
            requestResponsePanel.setResponseText(stage.getRawResponse());
            variableTablePanel.setVariables(stage.getVariables());
            extractionRulePanel.setRules(stage.getExtractionRules());
        });
        stageTabBar.setOnStageClosed((stage, index) -> {
            stageTabBar.closeStageTab(stage, index);
            stageTabBar.refreshStageNames();
            Stage selected = stageTabBar.getSelectedStage();
            if (selected != null) {
                currentStage = selected;
                requestResponsePanel.setRequestText(selected.getRawRequest());
                requestResponsePanel.setResponseText(selected.getRawResponse());
                variableTablePanel.setVariables(selected.getVariables());
                extractionRulePanel.setRules(selected.getExtractionRules());
            }
        });
    }

    private void setupMainContent() {
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setResizeWeight(0.6);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(stageTabBar, BorderLayout.WEST);
        leftPanel.add(requestResponsePanel, BorderLayout.CENTER);
        mainSplit.setLeftComponent(leftPanel);

        rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        rightPanel.add(new SectionSeparator("Variables"));
        rightPanel.add(variableTablePanel);
        rightPanel.add(Box.createVerticalStrut(4));
        rightPanel.add(new SectionSeparator("Encoder Chain"));
        rightPanel.add(encoderChainPanel);
        rightPanel.add(Box.createVerticalStrut(4));
        rightPanel.add(new SectionSeparator("Extraction Rules"));
        rightPanel.add(extractionRulePanel);
        rightPanel.add(Box.createVerticalStrut(4));
        rightPanel.add(new SectionSeparator("Attack Settings"));
        rightPanel.add(attackSettingsPanel);
        rightPanel.add(Box.createVerticalStrut(4));
        rightPanel.add(new SectionSeparator("Detection Rule"));
        rightPanel.add(detectionRulesPanel);

        JScrollPane rightScroll = new JScrollPane(rightPanel);
        rightScroll.setPreferredSize(new Dimension(340, 400));
        mainSplit.setRightComponent(rightScroll);

        add(mainSplit, BorderLayout.CENTER);
    }

    public void setOnStartAttack(Runnable callback) {
        this.onStartAttack = callback;
    }

    public void importRequest(String requestText, String responseText) {
        importRequest(currentFlow, requestText, responseText);
    }

    public void importRequestToFlow(Flow flow, String requestText, String responseText) {
        importRequest(flow, requestText, responseText);
    }

    private void importRequest(Flow flow, String requestText, String responseText) {
        if (flow == null) {
            flow = new Flow("Flow 1");
        }
        if (!flowTabBar.getFlows().contains(flow)) {
            flowTabBar.addFlowTab(flow);
        }
        selectFlow(flow);
        var stages = flow.getStages();
        Stage targetStage = null;
        if (!stages.isEmpty()) {
            Stage lastStage = stages.get(stages.size() - 1);
            if (lastStage.getRawRequest() == null || lastStage.getRawRequest().isEmpty()) {
                targetStage = lastStage;
            }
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

    public java.util.List<Flow> getAllFlows() {
        return flowTabBar.getFlows();
    }

    public void selectFlow(Flow flow) {
        flowTabBar.selectFlow(flow);
    }

    private void detectVariables(Stage stage, String requestText) {
        Pattern pattern = Pattern.compile("<<(\\w+)>>");
        Matcher matcher = pattern.matcher(requestText);
        while (matcher.find()) {
            String varName = matcher.group(1);
            boolean exists = stage.getVariables().stream().anyMatch(v -> v.getName().equals(varName));
            if (!exists) {
                stage.getVariables().add(new Variable(varName, VariableType.FIXED));
            }
        }
    }

    public void createDefaultFlow() {
        Flow flow = new Flow("Flow 1");
        flow.addStage("Stage 1");
        flowTabBar.addFlowTab(flow);
    }

    public Flow getCurrentFlow() {
        return currentFlow;
    }

    public void applyCurrentSettings() {
        if (currentStage != null) {
            currentStage.setRawRequest(requestResponsePanel.getRequestText());
        }
        if (currentFlow != null) {
            attackSettingsPanel.applyTo(currentFlow.getAttackConfig());
            currentFlow.getEnabledDetectionRules().clear();
            String selectedRule = detectionRulesPanel.getSelectedRule();
            if (selectedRule != null) {
                currentFlow.getEnabledDetectionRules().add(selectedRule);
            }
        }
    }
}
