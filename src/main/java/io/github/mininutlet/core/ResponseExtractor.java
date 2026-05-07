package io.github.mininutlet.core;

import io.github.mininutlet.model.ExtractType;
import io.github.mininutlet.model.ExtractionRule;

import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ResponseExtractor {

    public Map<String, String> extract(String response, List<ExtractionRule> rules, String rawResponse) {
        Map<String, String> variables = new LinkedHashMap<>();
        if (response == null || response.isEmpty()) {
            return variables;
        }
        for (ExtractionRule rule : rules) {
            try {
                String value = extractValue(response, rule, rawResponse);
                if (value != null && !value.isEmpty()) {
                    variables.put(rule.getVariableName(), value);
                }
            } catch (Exception e) {
                // skip failed extractions
            }
        }
        return variables;
    }

    private String extractValue(String response, ExtractionRule rule, String rawResponse) throws Exception {
        switch (rule.getType()) {
            case REGEX:
                return extractRegex(response, rule.getExpression());
            case JSONPATH:
                return extractJsonPath(response, rule.getExpression());
            case XPATH:
                return extractXPath(response, rule.getExpression());
            case HEADER:
                return extractHeader(rawResponse != null ? rawResponse : response, rule.getExpression());
            case COOKIE:
                return extractCookie(rawResponse != null ? rawResponse : response, rule.getExpression());
            default:
                return null;
        }
    }

    private String extractRegex(String body, String expression) {
        Pattern pattern = Pattern.compile(expression, Pattern.DOTALL | Pattern.MULTILINE);
        Matcher matcher = pattern.matcher(body);
        if (matcher.find()) {
            return matcher.groupCount() > 0 ? matcher.group(1) : matcher.group();
        }
        return null;
    }

    private String extractJsonPath(String body, String expression) {
        try {
            Object result = com.jayway.jsonpath.JsonPath.read(body, expression);
            if (result == null) return null;
            if (result instanceof List) {
                List<?> list = (List<?>) result;
                return list.isEmpty() ? null : String.valueOf(list.get(0));
            }
            return String.valueOf(result);
        } catch (Exception e) {
            return null;
        }
    }

    private String extractXPath(String body, String expression) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new InputSource(new StringReader(body)));
        XPath xpath = XPathFactory.newInstance().newXPath();
        return (String) xpath.evaluate(expression, doc, XPathConstants.STRING);
    }

    private String extractHeader(String rawResponse, String headerName) {
        String[] lines = rawResponse.split("\\r?\\n");
        Pattern p = Pattern.compile("^" + Pattern.quote(headerName) + "\\s*:\\s*(.+)$", Pattern.CASE_INSENSITIVE);
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i];
            if (line.isEmpty()) break;
            Matcher m = p.matcher(line);
            if (m.find()) {
                return m.group(1).trim();
            }
        }
        return null;
    }

    private String extractCookie(String rawResponse, String cookieName) {
        String[] lines = rawResponse.split("\\r?\\n");
        Pattern setCookie = Pattern.compile("^Set-Cookie\\s*:\\s*(.*)$", Pattern.CASE_INSENSITIVE);
        for (String line : lines) {
            Matcher m = setCookie.matcher(line);
            if (m.find()) {
                String cookie = m.group(1);
                Pattern cookiePattern = Pattern.compile(
                        "(?:^|;\\s*)" + Pattern.quote(cookieName) + "=([^;]*)",
                        Pattern.CASE_INSENSITIVE);
                Matcher cm = cookiePattern.matcher(cookie);
                if (cm.find()) {
                    return cm.group(1);
                }
            }
        }
        return null;
    }
}
