package io.github.mininutlet.rules;

import io.github.mininutlet.model.AttackResult;
import io.github.mininutlet.model.DetectionResult;

import java.util.regex.Pattern;

public class XssInjectionRule implements DetectionRule {

    private static final Pattern[] XSS_PATTERNS = {
        Pattern.compile("<script[^>]*>.*?</script>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
        Pattern.compile("javascript\\s*:", Pattern.CASE_INSENSITIVE),
        Pattern.compile("on(load|click|mouseover|error|focus|blur)\\s*=", Pattern.CASE_INSENSITIVE),
        Pattern.compile("<img[^>]+onerror\\s*=", Pattern.CASE_INSENSITIVE),
        Pattern.compile("<svg[^>]+onload\\s*=", Pattern.CASE_INSENSITIVE),
        Pattern.compile("alert\\s*\\(\\s*[0-9XxSs]{0,10}\\s*\\)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("document\\.cookie", Pattern.CASE_INSENSITIVE),
        Pattern.compile("document\\.location", Pattern.CASE_INSENSITIVE),
        Pattern.compile("<iframe[^>]*srcdoc", Pattern.CASE_INSENSITIVE),
        Pattern.compile("SrFf<ScRiP", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\$\\{.*\\}", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\{\\{.*\\}\\}", Pattern.CASE_INSENSITIVE),
        Pattern.compile("&lt;script[^&]*&gt;", Pattern.CASE_INSENSITIVE),
        Pattern.compile("%3Cscript", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\"\\s*><script", Pattern.CASE_INSENSITIVE),
        Pattern.compile("'>\\s*<script", Pattern.CASE_INSENSITIVE)
    };

    @Override
    public String name() { return "XSS Injection"; }

    @Override
    public String description() { return "Detect XSS injection via script reflection, event handlers, and DOM manipulation patterns"; }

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

        AttackResult.StageResult lastStage = getLastStageResult(result);
        String requestPayload = extractPayload(result);

        boolean foundXss = false;
        for (Pattern p : XSS_PATTERNS) {
            if (p.matcher(response).find()) {
                foundXss = true;
                break;
            }
        }

        if (foundXss) {
            return DetectionResult.CONFIRMED_INJECTION;
        }

        if (requestPayload != null && response.contains(requestPayload)) {
            return DetectionResult.SUSPECTED_INJECTION;
        }

        if (lastStage != null && lastStage.getOriginalResponse() != null && response.length() > lastStage.getOriginalResponse().length() * 1.5) {
            return DetectionResult.SUSPECTED_INJECTION;
        }

        return DetectionResult.SAFE;
    }

    private String extractPayload(AttackResult result) {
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
