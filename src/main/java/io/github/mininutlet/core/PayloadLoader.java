package io.github.mininutlet.core;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PayloadLoader {

    public Map<String, List<String>> loadPayloads(String path) throws IOException {
        Map<String, List<String>> payloadGroups = new LinkedHashMap<>();
        File file = new File(path);
        if (!file.exists()) {
            return payloadGroups;
        }
        if (file.isFile() && path.endsWith(".pld")) {
            String groupName = file.getName().replace(".pld", "");
            payloadGroups.put(groupName, readLines(file));
        } else if (file.isDirectory()) {
            collectPldFiles(file, payloadGroups);
        }
        return payloadGroups;
    }

    private void collectPldFiles(File dir, Map<String, List<String>> payloadGroups) throws IOException {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(".pld")) {
                String groupName = f.getName().replace(".pld", "");
                payloadGroups.put(groupName, readLines(f));
            } else if (f.isDirectory()) {
                collectPldFiles(f, payloadGroups);
            }
        }
    }

    private List<String> readLines(File file) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }
        }
        return lines;
    }
}
