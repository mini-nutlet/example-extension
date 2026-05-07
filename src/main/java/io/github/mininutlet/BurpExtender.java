package io.github.mininutlet;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import burp.api.montoya.core.ByteArray;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.ui.contextmenu.ContextMenuEvent;
import burp.api.montoya.ui.contextmenu.ContextMenuItemsProvider;
import io.github.mininutlet.core.ChainExecutor;
import io.github.mininutlet.core.DetectionEngine;
import io.github.mininutlet.core.EncodingChain;
import io.github.mininutlet.model.Flow;
import io.github.mininutlet.ui.config.ConfigurationTab;
import io.github.mininutlet.ui.detail.DetailDialog;
import io.github.mininutlet.ui.progress.ProgressDialog;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BurpExtender implements BurpExtension {

    private MontoyaApi api;
    private ConfigurationTab configurationTab;
    private EncodingChain encodingChain;
    private DetectionEngine detectionEngine;
    private final List<ChainExecutor> runningExecutors = new ArrayList<>();

    @Override
    public void initialize(MontoyaApi api) {
        this.api = api;
        api.extension().setName("Chain Brute Force");

        encodingChain = new EncodingChain();
        detectionEngine = new DetectionEngine();
        configurationTab = new ConfigurationTab(api, encodingChain, detectionEngine);

        configurationTab.setOnStartAttack(() -> startAttack());
        configurationTab.createDefaultFlow();

        api.userInterface().registerSuiteTab("Chain Brute Force", configurationTab);
        registerContextMenu();
    }

    private void registerContextMenu() {
        api.userInterface().registerContextMenuItemsProvider(new ContextMenuItemsProvider() {
            @Override
            public List<Component> provideMenuItems(ContextMenuEvent event) {
                List<Component> items = new ArrayList<>();
                java.util.List<burp.api.montoya.http.message.HttpRequestResponse> selected = event.selectedRequestResponses();
                if (selected != null && !selected.isEmpty()) {
                    JMenuItem sendItem = new JMenuItem("Send to Chain Brute Force");
                    sendItem.addActionListener(e -> {
                        for (var rr : selected) {
                            String requestText = rr.request().toString();
                            String responseText = rr.response() != null ? rr.response().toString() : "";
                            if (requestText == null || requestText.isEmpty() || responseText == null || responseText.isEmpty()) {
                                continue;
                            }
                            SwingUtilities.invokeLater(() -> {
                                Flow targetFlow = showFlowSelectionDialog(configurationTab);
                                if (targetFlow != null) {
                                    configurationTab.importRequestToFlow(targetFlow, requestText, responseText);
                                }
                            });
                        }
                    });
                    items.add(sendItem);
                }
                return items;
            }
        });
    }

    private void startAttack() {
        configurationTab.applyCurrentSettings();
        Flow flow = configurationTab.getCurrentFlow();
        if (flow == null) {
            JOptionPane.showMessageDialog(configurationTab, "No Flow selected", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (flow.getStages().isEmpty()) {
            JOptionPane.showMessageDialog(configurationTab, "Flow has no stages", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        for (var stage : flow.getStages()) {
            if (stage.getRawRequest() == null || stage.getRawRequest().isEmpty()) {
                JOptionPane.showMessageDialog(configurationTab, "Stage \"" + stage.getName() + "\" has no request", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (stage.getRawResponse() == null || stage.getRawResponse().isEmpty()) {
                JOptionPane.showMessageDialog(configurationTab, "Stage \"" + stage.getName() + "\" has no baseline response. Import a request from proxy history.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!stage.allVariablesFilled()) {
                int choice = JOptionPane.showConfirmDialog(configurationTab,
                        "Stage \"" + stage.getName() + "\" has unfilled variables. Continue anyway?",
                        "Warning", JOptionPane.YES_NO_OPTION);
                if (choice != JOptionPane.YES_OPTION) return;
            }
        }

        detectionEngine.setEnabledRules(flow.getEnabledDetectionRules());
        ChainExecutor executor = new ChainExecutor(flow, encodingChain, detectionEngine);
        runningExecutors.add(executor);

        Frame owner = (Frame) SwingUtilities.getWindowAncestor(configurationTab);
        ProgressDialog progressDialog = new ProgressDialog(owner, flow.getName());
        DetailDialog detailDialog = new DetailDialog(owner, flow.getName());
        detailDialog.setFlow(flow);

        executor.setListener(new ChainExecutor.ExecutorListener() {
            @Override
            public void onProgress(int completed, int total, io.github.mininutlet.model.AttackResult lastResult) {
                progressDialog.updateProgress(completed, total, lastResult);
            }

            @Override
            public void onComplete() {
                progressDialog.onComplete();
                detailDialog.setResults(executor.getResults());
            }

            @Override
            public void onError(String message) {
                progressDialog.onError(message);
            }
        });

        progressDialog.setOnPause(() -> {
            if (progressDialog.isVisible()) {
                executor.pause();
            } else {
                executor.resume();
            }
        });
        progressDialog.setOnStop(() -> executor.stop());
        progressDialog.setOnViewDetail(() -> {
            detailDialog.setResults(executor.getResults());
            detailDialog.showDialog();
        });

        new Thread(() -> {
            executor.execute(requestText -> {
                ByteArray body = ByteArray.byteArray(requestText.getBytes());
                HttpRequest httpRequest = HttpRequest.httpRequest(body);
                var response = api.http().sendRequest(httpRequest);
                return response.response().toString();
            });
            SwingUtilities.invokeLater(() -> {
                runningExecutors.remove(executor);
            });
        }).start();
        progressDialog.setVisible(true);
        progressDialog.startClock();
    }

    private Flow showFlowSelectionDialog(ConfigurationTab configTab) {
        java.util.List<Flow> flows = configTab.getAllFlows();
        String[] flowNames = new String[flows.size() + 1];
        for (int i = 0; i < flows.size(); i++) {
            flowNames[i] = flows.get(i).getName();
        }
        flowNames[flows.size()] = "--- Create New Flow ---";

        String selected = (String) JOptionPane.showInputDialog(
                configTab,
                "Select target Flow:",
                "Send to Chain Brute Force",
                JOptionPane.PLAIN_MESSAGE,
                null,
                flowNames,
                flows.isEmpty() ? flowNames[0] : flows.get(0).getName());

        if (selected == null) return null;
        if (selected.equals("--- Create New Flow ---")) {
            int num = flows.size() + 1;
            Flow newFlow = new Flow("Flow " + num);
            newFlow.addStage("Stage 1");
            configTab.selectFlow(newFlow);
            return newFlow;
        }
        for (Flow f : flows) {
            if (f.getName().equals(selected)) {
                return f;
            }
        }
        return null;
    }
}
