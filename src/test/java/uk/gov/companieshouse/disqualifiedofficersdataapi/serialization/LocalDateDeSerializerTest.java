package uk.gov.companieshouse.disqualifiedofficersdataapi.serialization;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.StringNode;
import uk.gov.companieshouse.disqualifiedofficersdataapi.exceptions.BadRequestException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocalDateDeSerializerTest {
    private LocalDateDeSerializer deserializer;

    @Mock
    private JsonParser jsonParser;

    @Mock
    private DeserializationContext deserializationContext;

    @BeforeEach
    void setUp() {
        deserializer = new LocalDateDeSerializer();
    }

    @Test
    void whenDeserializtionInvokedAndException_thenBadRequestExceptionThrown() {
        when(jsonParser.readValueAsTree()).thenThrow(new NullPointerException("Test Message"));

        assertThatThrownBy(
                () -> deserializer.deserialize(jsonParser, deserializationContext)
        ).isInstanceOf(BadRequestException.class)
                .hasMessage("Test Message");
    }

    @Test
    void whenDeserializationInvokedWithNonNullDateString_thenBadRequestExceptionThrown() {
        final JsonNode jsonNode = mock(JsonNode.class);

        when(jsonParser.readValueAsTree()).thenReturn(jsonNode);

        final JsonNode dateNode = StringNode.valueOf("2026-11-10T01:45:56Z");

        when(jsonNode.get("$date")).thenReturn(dateNode);

        final LocalDate deserializedLocalDate = deserializer.deserialize(jsonParser, deserializationContext);

        assertThat(deserializedLocalDate)
                .isNotNull()
                .isEqualTo(LocalDate.of(2026, 11, 10));
    }

    @Test
    void whenDeserializationInvokedWithNullNullDateString_thenBadRequestExceptionThrown() {
        final JsonNode jsonNode = mock(JsonNode.class);

        when(jsonParser.readValueAsTree()).thenReturn(jsonNode);

        final JsonNode dateNode = mock(JsonNode.class);

        when(jsonNode.get("$date")).thenReturn(dateNode);

        final JsonNode numberLongNode = mock(JsonNode.class);
        when(dateNode.get("$numberLong")).thenReturn(numberLongNode);
        when(numberLongNode.asLong()).thenReturn(1462515182933L);

        final LocalDate deserializedLocalDate = deserializer.deserialize(jsonParser, deserializationContext);

        assertThat(deserializedLocalDate)
                .isNotNull()
                .isEqualTo(LocalDate.of(2016, 5, 6));
    }


    @ParameterizedTest(name = "{index}: {0}ms -> {1}")
    @CsvSource({
            "-43200000, 1969-12-31",     // before 1970 (1969-12-31T12:00:00Z)
            "43200000,  1970-01-01",     // on 1970     (1970-01-01T12:00:00Z)
            "543672000000, 1987-03-25"  // after 1970  (1987-03-25T12:00:00Z)
    })
    void whenDeserializationInvokedWithDatesBeforeOnAndAfter1970(long epochMillis, LocalDate expected) {
        final JsonNode jsonNode = mock(JsonNode.class);
        when(jsonParser.readValueAsTree()).thenReturn(jsonNode);

        final JsonNode dateNode = mock(JsonNode.class);
        when(jsonNode.get("$date")).thenReturn(dateNode);

        final JsonNode numberLongNode = mock(JsonNode.class);
        when(dateNode.get("$numberLong")).thenReturn(numberLongNode);
        when(numberLongNode.asLong()).thenReturn(epochMillis);

        assertThat(deserializer.deserialize(jsonParser, deserializationContext))
                .isEqualTo(expected);
    }

}
