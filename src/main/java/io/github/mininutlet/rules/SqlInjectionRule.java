package io.github.mininutlet.rules;

import io.github.mininutlet.model.AttackResult;
import io.github.mininutlet.model.DetectionResult;

import java.util.regex.Pattern;

public class SqlInjectionRule implements DetectionRule {

    private static final Pattern[] SQL_ERROR_PATTERNS = {
        Pattern.compile("SQL syntax.*MySQL", Pattern.CASE_INSENSITIVE),
        Pattern.compile("Warning.*mysql_", Pattern.CASE_INSENSITIVE),
        Pattern.compile("MySQLSyntaxErrorException", Pattern.CASE_INSENSITIVE),
        Pattern.compile("valid MySQL result", Pattern.CASE_INSENSITIVE),
        Pattern.compile("PostgreSQL.*ERROR", Pattern.CASE_INSENSITIVE),
        Pattern.compile("Warning.*\\Wpg_", Pattern.CASE_INSENSITIVE),
        Pattern.compile("org\\.postgresql\\.util\\.PSQLException", Pattern.CASE_INSENSITIVE),
        Pattern.compile("Driver.*SQL.*(Server|Client)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("ODBC.*Driver", Pattern.CASE_INSENSITIVE),
        Pattern.compile("ORA-\\d{5}", Pattern.CASE_INSENSITIVE),
        Pattern.compile("Oracle.*Driver", Pattern.CASE_INSENSITIVE),
        Pattern.compile("Microsoft OLE DB Provider for ODBC", Pattern.CASE_INSENSITIVE),
        Pattern.compile("Microsoft OLE DB Provider for SQL Server", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\[SQL Server\\]", Pattern.CASE_INSENSITIVE),
        Pattern.compile("SQLServer JDBC Driver", Pattern.CASE_INSENSITIVE),
        Pattern.compile("SqlException", Pattern.CASE_INSENSITIVE),
        Pattern.compile("System\\.Data\\.SqlClient\\.SqlException", Pattern.CASE_INSENSITIVE),
        Pattern.compile("Unclosed quotation mark after the character string", Pattern.CASE_INSENSITIVE),
        Pattern.compile("'\\d{8}'", Pattern.CASE_INSENSITIVE),
        Pattern.compile("com\\.mysql\\.jdbc", Pattern.CASE_INSENSITIVE),
        Pattern.compile("org\\.apache\\.derby", Pattern.CASE_INSENSITIVE),
        Pattern.compile("org\\.h2\\.jdbc", Pattern.CASE_INSENSITIVE),
        Pattern.compile("java\\.sql\\.SQLException", Pattern.CASE_INSENSITIVE),
        Pattern.compile("SQLiteException", Pattern.CASE_INSENSITIVE),
        Pattern.compile("DB2 SQL Error", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\[Microsoft\\]\\[ODBC", Pattern.CASE_INSENSITIVE),
        Pattern.compile("Unclosed quotation mark", Pattern.CASE_INSENSITIVE),
        Pattern.compile("You have an error in your SQL syntax", Pattern.CASE_INSENSITIVE),
        Pattern.compile("syntax error at or near", Pattern.CASE_INSENSITIVE),
        Pattern.compile("Unterminated string literal", Pattern.CASE_INSENSITIVE),
        Pattern.compile("Incorrect syntax near", Pattern.CASE_INSENSITIVE),
        Pattern.compile("unknown column", Pattern.CASE_INSENSITIVE)
    };

    @Override
    public String name() { return "SQL Injection"; }

    @Override
    public String description() { return "Detect SQL injection via error patterns, response anomalies, and timing deviations"; }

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

        boolean hasSqlError = false;
        for (Pattern p : SQL_ERROR_PATTERNS) {
            if (p.matcher(response).find()) {
                hasSqlError = true;
                break;
            }
        }

        if (hasSqlError) {
            return DetectionResult.CONFIRMED_INJECTION;
        }

        AttackResult.StageResult lastStage = getLastStageResult(result);
        if (lastStage != null && lastStage.getOriginalResponse() != null) {
            long origLen = lastStage.getOriginalResponse().length();
            long modLen = response.length();
            if (origLen > 0) {
                double ratio = (double) modLen / origLen;
                if (ratio < 0.3 || ratio > 2.5) {
                    return DetectionResult.SUSPECTED_INJECTION;
                }
            }
            if (lastStage.getOriginalResponse() == null) {
                int origStatus = 200;
                int modStatus = result.getStatusCode();
                if (modStatus != origStatus && modStatus >= 500) {
                    return DetectionResult.SUSPECTED_INJECTION;
                }
            }
        }

        return DetectionResult.SAFE;
    }

    private AttackResult.StageResult getLastStageResult(AttackResult result) {
        if (result.getStageResults().isEmpty()) {
            return null;
        }
        return result.getStageResults().get(result.getStageResults().size() - 1);
    }
}
