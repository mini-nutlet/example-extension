package io.github.mininutlet.rules;

import io.github.mininutlet.model.AttackResult;
import io.github.mininutlet.model.DetectionResult;

import java.util.regex.Pattern;

public class LogInjectionRule implements DetectionRule {

    private static final Pattern[] LOG_INJECTION_PATTERNS = {
        Pattern.compile("\\r\\n.*(ERROR|WARN|INFO|DEBUG|FATAL)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("%0[dD]%0[aA].*(ERROR|WARN|INFO)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\r\n\\d{4}-\\d{2}-\\d{2}", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\r\n\\[.*\\]\\[.*\\]\\[.*\\]", Pattern.CASE_INSENSITIVE),
        Pattern.compile("%0[dD]%0[aA]\\d{4}-\\d{2}-\\d{2}", Pattern.CASE_INSENSITIVE)
    };

    @Override
    public String name() { return "Log Injection"; }

    @Override
    public String description() { return "Detect log injection via CRLF and log forging patterns"; }

    @Override
    public boolean isEnabledByDefault() { return true; }

    @Override
    public DetectionResult evaluate(AttackResult result) {
        if (result.getStatusCode() <= 0) {
            return DetectionResult.REQUEST_FAILED;
        }
        String response = result.getResponse();
        if (response == null || response.isEmpty()) {
            return DetectionResult.REQUEST_FAILED;
        }

        for (Pattern p : LOG_INJECTION_PATTERNS) {
            if (p.matcher(response).find()) {
                return DetectionResult.CONFIRMED_INJECTION;
            }
        }

        String payload = extractPayloadFromVariables(result);
        if (payload != null && (payload.contains("\r\n") || payload.contains("%0d%0a") || payload.contains("%0D%0A"))) {
            if (response.contains(payload) || response.contains(payload.replace("\r\n", "%0d%0a"))) {
                return DetectionResult.CONFIRMED_INJECTION;
            }
        }

        AttackResult.StageResult lastStage = getLastStageResult(result);
        if (lastStage != null && lastStage.getOriginalResponse() != null
                && lastStage.getStatusCode() != result.getStatusCode()) {
            return DetectionResult.SUSPECTED_INJECTION;
        }

        return DetectionResult.SAFE;
    }

    private String extractPayloadFromVariables(AttackResult result) {
        if (!result.getResolvedVariables().isEmpty()) {
            return result.getResolvedVariables().values().iterator().next();
        }
        return null;
    }

    private AttackResult.StageResult getLastStageResult(AttackResult result) {
        if (result.getStageResults().isEmpty()) {
            return null;
        }
        return result.getStageResults().get(result.getStageResults().size() - 1);
    }
}
