# Implementation Plan: Chain Brute Force BurpSuite Extension

## Project Overview
- Semi-automatic chained request brute-force detection plugin for BurpSuite
- Uses Montoya API 2025.10, JDK21 (min JDK17), Maven managed

## Steps

### Step 1: Update pom.xml + Create settings.xml
- Add Montoya API 2025.10 dependency (provided scope)
- Add json-path dependency
- Add maven-assembly-plugin for building fat JAR
- Create settings.xml with Aliyun mirror

### Step 2: Model Layer
- Flow.java, Stage.java, Variable.java, ExtractionRule.java
- DetectionResult.java (CONFIRMED/SUSPICIOUS/FAILED/SAFE)
- AttackConfig.java, AttackResult.java

### Step 3: DetectionRule Interface + 3 Built-in Rules
- DetectionRule interface
- SqlInjectionRule.java, XssInjectionRule.java, LogInjectionRule.java

### Step 4: PayloadEncoder Interface + 3 Built-in Encoders
- PayloadEncoder interface
- UrlEncoder.java, Base64Encoder.java, GzipEncoder.java

### Step 5: Core Engine
- PayloadLoader.java (load .pld files/folders)
- EncodingChain.java (chain encoders)
- ResponseExtractor.java (Regex/JSONPath/XPath/Header/Cookie)
- VariableResolver.java (resolve <<VAR>> with Fixed/Wordlist/Pool)
- RequestBuilder.java (build final request with variables replaced)
- DetectionEngine.java (apply detection rules, produce graded results)
- ChainExecutor.java (orchestrate execution, thread pool, pause/stop/restart)

### Step 6: UI Common Components
- BurpStyleButton.java, BurpStyleLabel.java, BurpStyleTextField.java, BurpStyleComboBox.java
- SectionSeparator.java

### Step 7: Configuration Panel Components
- FlowTabBar.java, StageTabBar.java (JTabbedPane.LEFT)
- RequestResponsePanel.java ([Requests|Response])
- VariableTablePanel.java, EncoderChainPanel.java
- ExtractionRulePanel.java (with Preview dialog)
- AttackSettingsPanel.java, DetectionRulesPanel.java

### Step 8: ConfigurationTab (3-column layout, registered to BurpSuite)

### Step 9: ProgressDialog (independent window, multi-instance, Pause/Stop/Restart)

### Step 10: DetailDialog (ResultTable, StageOverview, RequestResponseViewer, DiffViewer)

### Step 11: BurpExtender Entry Point (register ConfigurationTab)

### Step 12: Maven Package + Git Commit
