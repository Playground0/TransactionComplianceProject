
package com.company.compliance.reader;

import com.company.compliance.models.Rule;
import com.company.compliance.models.RuleField;
import com.company.compliance.models.RuleOperator;
import com.company.compliance.models.Severity;
import com.company.compliance.exception.InputValidationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RuleCsvReaderTest {

    private static final String HEADER =
        "rule_id,rule_name,field,operator,value,severity";

    @TempDir
    Path tempDir;

    private RuleCsvReader reader;

    @BeforeEach
    void setUp() {
        reader = new RuleCsvReader();
    }

    // --------------------------------------------------
    // Valid input tests
    // --------------------------------------------------

    @Test
    void shouldReadAllRulesSuccessfully() throws IOException {

        List<Rule> rules = reader.read(writeCsv(validRulesCsv()));

        assertEquals(8, rules.size());

        Rule firstRule = rules.get(0);

        assertEquals("R001", firstRule.ruleId());
        assertEquals("large_transaction", firstRule.ruleName());
        assertEquals(RuleField.AMOUNT, firstRule.field());
        assertEquals(RuleOperator.GREATER_THAN, firstRule.operator());
        assertEquals("10000", firstRule.value());
        assertEquals(Severity.HIGH, firstRule.severity());

        Rule secondRule = rules.get(1);

        assertEquals(RuleField.COUNTRY, secondRule.field());
        assertEquals(RuleOperator.IN, secondRule.operator());
        assertEquals("IR,KP,SY", secondRule.value());
    }

    @Test
    void shouldPreserveRuleOrder() throws IOException {

        String csv = HEADER + """
            \nR003,rule_three,amount,gt,3000,HIGH
            R001,rule_one,amount,gt,1000,LOW
            R002,rule_two,amount,lt,500,MEDIUM
            """;

        List<Rule> rules = reader.read(writeCsv(csv));

        assertEquals(
            List.of("R003", "R001", "R002"),
            rules.stream()
                .map(Rule::ruleId)
                .toList()
        );
    }

    @Test
    void shouldParseQuotedCommaSeparatedValues() throws IOException {

        String csv = singleRuleCsv(
            "R001",
            "high_risk_country",
            "country",
            "in",
            "\"IR,KP,SY\"",
            "HIGH"
        );

        List<Rule> rules = reader.read(writeCsv(csv));

        assertEquals(1, rules.size());
        assertEquals("IR,KP,SY", rules.get(0).value());
    }

    @Test
    void shouldSupportDifferentColumnOrder() throws IOException {

        String csv = """
            value,severity,rule_id,field,rule_name,operator
            10000,HIGH,R001,amount,large_transaction,gt
            """;

        List<Rule> rules = reader.read(writeCsv(csv));

        assertEquals(1, rules.size());

        Rule rule = rules.get(0);

        assertEquals("R001", rule.ruleId());
        assertEquals("large_transaction", rule.ruleName());
        assertEquals(RuleField.AMOUNT, rule.field());
        assertEquals(RuleOperator.GREATER_THAN, rule.operator());
        assertEquals("10000", rule.value());
        assertEquals(Severity.HIGH, rule.severity());
    }

    @Test
    void shouldIgnoreAdditionalColumns() throws IOException {

        String csv = """
            rule_id,rule_name,field,operator,value,severity,description
            R001,large_transaction,amount,gt,10000,HIGH,Additional information
            """;

        List<Rule> rules = reader.read(writeCsv(csv));

        assertEquals(1, rules.size());
        assertEquals("R001", rules.get(0).ruleId());
    }

    @Test
    void shouldAcceptHeaderOnlyCsv() throws IOException {

        List<Rule> rules = reader.read(writeCsv(HEADER));

        assertTrue(rules.isEmpty());
    }

    // --------------------------------------------------
    // Empty and header validation tests
    // --------------------------------------------------

    @Test
    void shouldRejectEmptyCsvFile() throws IOException {

        Path file = writeCsv("");

        assertThrows(
            InputValidationException.class,
            () -> reader.read(file)
        );
    }

    @Test
    void shouldRejectMissingRequiredHeaders() throws IOException {

        String csv = """
            rule_id,rule_name,field,operator,value
            R001,test_rule,amount,gt,10000
            """;

        Path file = writeCsv(csv);

        assertThrows(
            InputValidationException.class,
            () -> reader.read(file)
        );
    }

    @Test
    void shouldRejectDuplicateHeaders() throws IOException {

        String csv = """
            rule_id,rule_name,field,operator,value,severity,severity
            R001,test_rule,amount,gt,10000,HIGH,HIGH
            """;

        Path file = writeCsv(csv);

        assertThrows(
            InputValidationException.class,
            () -> reader.read(file)
        );
    }

    @Test
    void shouldRejectBlankHeader() throws IOException {

        String csv = """
            rule_id,,field,operator,value,severity
            R001,test_rule,amount,gt,10000,HIGH
            """;

        Path file = writeCsv(csv);

        assertThrows(
            InputValidationException.class,
            () -> reader.read(file)
        );
    }

    // --------------------------------------------------
    // Required field validation tests
    // --------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {
        "rule_id",
        "rule_name",
        "field",
        "operator",
        "value",
        "severity"
    })
    void shouldRejectBlankRequiredFields(String blankField)
        throws IOException {

        String[] values = {
            "R001",
            "test_rule",
            "amount",
            "gt",
            "10000",
            "HIGH"
        };

        List<String> headers = List.of(
            "rule_id",
            "rule_name",
            "field",
            "operator",
            "value",
            "severity"
        );

        int index = headers.indexOf(blankField);
        values[index] = "";

        String csv = HEADER + "\n" + String.join(",", values);

        assertThrows(
            InputValidationException.class,
            () -> reader.read(writeCsv(csv))
        );
    }

    @Test
    void shouldRejectInconsistentColumnCount() throws IOException {

        String csv = """
            rule_id,rule_name,field,operator,value,severity
            R001,test_rule,amount,gt,10000
            """;

        assertThrows(
            InputValidationException.class,
            () -> reader.read(writeCsv(csv))
        );
    }

    // --------------------------------------------------
    // Enum validation tests
    // --------------------------------------------------

    @Test
    void shouldRejectUnsupportedField() throws IOException {

        String csv = singleRuleCsv(
            "R001", "test_rule", "unknown_field",
            "gt", "100", "HIGH"
        );

        assertThrows(
            InputValidationException.class,
            () -> reader.read(writeCsv(csv))
        );
    }

    @Test
    void shouldRejectUnsupportedOperator() throws IOException {

        String csv = singleRuleCsv(
            "R001", "test_rule", "amount",
            "contains", "100", "HIGH"
        );

        assertThrows(
            InputValidationException.class,
            () -> reader.read(writeCsv(csv))
        );
    }

    @Test
    void shouldRejectCaseMismatchInOperator() throws IOException {

        String csv = singleRuleCsv(
            "R001", "test_rule", "amount",
            "GT", "100", "HIGH"
        );

        assertThrows(
            InputValidationException.class,
            () -> reader.read(writeCsv(csv))
        );
    }

    @Test
    void shouldRejectUnsupportedSeverity() throws IOException {

        String csv = singleRuleCsv(
            "R001", "test_rule", "amount",
            "gt", "100", "EXTREME"
        );

        assertThrows(
            InputValidationException.class,
            () -> reader.read(writeCsv(csv))
        );
    }

    // --------------------------------------------------
    // Numeric validation tests
    // --------------------------------------------------

    @ParameterizedTest
    @CsvSource({
        "amount,gt,INVALID",
        "amount,lt,ABC",
        "timestamp.hour,gt,INVALID"
    })
    void shouldRejectInvalidNumericThreshold(
        String field,
        String operator,
        String value
    ) throws IOException {

        String csv = singleRuleCsv(
            "R001",
            "test_rule",
            field,
            operator,
            value,
            "HIGH"
        );

        assertThrows(
            InputValidationException.class,
            () -> reader.read(writeCsv(csv))
        );
    }

    @Test
    void shouldRejectNumericOperatorOnStringField()
        throws IOException {

        String csv = singleRuleCsv(
            "R001",
            "test_rule",
            "country",
            "gt",
            "100",
            "HIGH"
        );

        assertThrows(
            InputValidationException.class,
            () -> reader.read(writeCsv(csv))
        );
    }

    @Test
    void shouldAcceptDecimalNumericThreshold() throws IOException {

        String csv = singleRuleCsv(
            "R001",
            "test_rule",
            "amount",
            "gt",
            "10000.50",
            "HIGH"
        );

        List<Rule> rules = reader.read(writeCsv(csv));

        assertEquals("10000.50", rules.get(0).value());
    }

    // --------------------------------------------------
    // IN operator validation tests
    // --------------------------------------------------

    @Test
    void shouldRejectBlankValuesInInOperatorList()
        throws IOException {

        String csv = singleRuleCsv(
            "R001",
            "test_rule",
            "country",
            "in",
            "\"IR,,SY\"",
            "HIGH"
        );

        assertThrows(
            InputValidationException.class,
            () -> reader.read(writeCsv(csv))
        );
    }

    @Test
    void shouldRejectTrailingBlankValueInInOperatorList()
        throws IOException {

        String csv = singleRuleCsv(
            "R001",
            "test_rule",
            "country",
            "in",
            "\"IR,KP,\"",
            "HIGH"
        );

        assertThrows(
            InputValidationException.class,
            () -> reader.read(writeCsv(csv))
        );
    }

    // --------------------------------------------------
    // Duplicate rule validation
    // --------------------------------------------------

    @Test
    void shouldRejectDuplicateRuleIds() throws IOException {

        String csv = """
            rule_id,rule_name,field,operator,value,severity
            R001,rule_one,amount,gt,10000,HIGH
            R001,rule_two,amount,lt,500,LOW
            """;

        assertThrows(
            InputValidationException.class,
            () -> reader.read(writeCsv(csv))
        );
    }

    // --------------------------------------------------
    // File handling tests
    // --------------------------------------------------

    @Test
    void shouldThrowIOExceptionWhenFileDoesNotExist() {

        Path missingFile = tempDir.resolve("missing-rules.csv");

        assertThrows(
            IOException.class,
            () -> reader.read(missingFile)
        );
    }

    // --------------------------------------------------
    // Immutability tests
    // --------------------------------------------------

    @Test
    void shouldReturnImmutableRuleList() throws IOException {

        List<Rule> rules = reader.read(
            writeCsv(singleRuleCsv(
                "R001",
                "test_rule",
                "amount",
                "gt",
                "10000",
                "HIGH"
            ))
        );

        assertThrows(
            UnsupportedOperationException.class,
            () -> rules.clear()
        );
    }

    // --------------------------------------------------
    // Test data helpers
    // --------------------------------------------------

    private Path writeCsv(String csv) throws IOException {

        Path file = tempDir.resolve("rules.csv");

        return Files.writeString(file, csv);
    }

    private String singleRuleCsv(
        String ruleId,
        String ruleName,
        String field,
        String operator,
        String value,
        String severity
    ) {

        return HEADER + "\n"
            + ruleId + ","
            + ruleName + ","
            + field + ","
            + operator + ","
            + value + ","
            + severity;
    }

    private String validRulesCsv() {

        return """
            rule_id,rule_name,field,operator,value,severity
            R001,large_transaction,amount,gt,10000,HIGH
            R002,high_risk_country,country,in,"IR,KP,SY",HIGH
            R003,late_night_transaction,timestamp.hour,gt,22,MEDIUM
            R004,very_large_transaction,amount,gt,40000,CRITICAL
            R005,small_transaction,amount,lt,1000,LOW
            R006,wire_transfer,transaction_type,eq,WIRE_TRANSFER,MEDIUM
            R007,business_account,account_type,eq,BUSINESS,LOW
            R008,non_usd_currency,currency,neq,USD,LOW
            """;
    }
}
