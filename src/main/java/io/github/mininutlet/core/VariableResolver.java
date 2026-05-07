package io.github.mininutlet.core;

import io.github.mininutlet.model.Stage;
import io.github.mininutlet.model.Variable;
import io.github.mininutlet.model.VariableType;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VariableResolver {
    private final PayloadLoader payloadLoader = new PayloadLoader();
    private Map<String, List<String>> loadedPayloads = new LinkedHashMap<>();

    public VariableIteration buildIteration(Stage stage, Map<String, String> poolVariables) {
        List<Variable> wordlistVariables = new ArrayList<>();
        List<Variable> fixedVariables = new ArrayList<>();
        List<Variable> poolVars = new ArrayList<>();

        for (Variable v : stage.getVariables()) {
            if (!v.isFilled()) continue;
            switch (v.getType()) {
                case WORDLIST:
                    wordlistVariables.add(v);
                    break;
                case FIXED:
                    fixedVariables.add(v);
                    break;
                case VARIABLE_POOL:
                    poolVars.add(v);
                    break;
            }
        }

        List<List<String>> payloadColumns = new ArrayList<>();
        for (Variable v : wordlistVariables) {
            List<String> payloads = loadedPayloads.get(v.getPayloadPath());
            if (payloads == null) {
                try {
                    Map<String, List<String>> groups = payloadLoader.loadPayloads(v.getPayloadPath());
                    for (List<String> list : groups.values()) {
                        payloadColumns.add(list);
                    }
                } catch (IOException e) {
                    payloadColumns.add(new ArrayList<>());
                }
            } else {
                payloadColumns.add(payloads);
            }
        }

        return new VariableIteration(fixedVariables, wordlistVariables, poolVars, payloadColumns, poolVariables);
    }

    public void clearCache() {
        loadedPayloads.clear();
    }

    public static class VariableIteration {
        private final List<Variable> fixedVariables;
        private final List<Variable> wordlistVariables;
        private final List<Variable> poolVariables;
        private final List<List<String>> payloadColumns;
        private final Map<String, String> poolValues;
        private int[] indices;
        private boolean finished;

        VariableIteration(List<Variable> fixed, List<Variable> wordlist, List<Variable> pool,
                          List<List<String>> columns, Map<String, String> poolValues) {
            this.fixedVariables = fixed;
            this.wordlistVariables = wordlist;
            this.poolVariables = pool;
            this.payloadColumns = columns;
            this.poolValues = poolValues;
            this.indices = new int[columns.size()];
            this.finished = columns.isEmpty();
        }

        public boolean hasNext() {
            return !finished;
        }

        public Map<String, String> next() {
            Map<String, String> vars = new LinkedHashMap<>();
            for (Variable v : fixedVariables) {
                vars.put(v.getName(), v.getFixedValue());
            }
            for (Variable v : poolVariables) {
                String val = poolValues != null ? poolValues.get(v.getPoolRef()) : null;
                vars.put(v.getName(), val != null ? val : "");
            }
            for (int i = 0; i < payloadColumns.size(); i++) {
                if (i < wordlistVariables.size()) {
                    String colVal = payloadColumns.get(i).get(indices[i]);
                    vars.put(wordlistVariables.get(i).getName(), colVal);
                }
            }
            advance();
            return vars;
        }

        public int totalCombinations() {
            if (payloadColumns.isEmpty()) return 1;
            int total = 1;
            for (List<String> col : payloadColumns) {
                total *= col.size();
            }
            return total;
        }

        private void advance() {
            for (int i = indices.length - 1; i >= 0; i--) {
                indices[i]++;
                if (indices[i] < payloadColumns.get(i).size()) {
                    return;
                }
                indices[i] = 0;
            }
            finished = true;
        }
    }
}
