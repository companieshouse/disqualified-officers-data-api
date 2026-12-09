package uk.gov.companieshouse.disqualifiedofficersdataapi.converter;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
import uk.gov.companieshouse.disqualifiedofficersdataapi.serialization.LocalDateDeSerializer;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.gov.companieshouse.api.disqualification.NaturalDisqualificationApi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DisqualifiedNaturalOfficerReadConverterTest {

    private static final String OFFICER_NAME = "officer";
    
    private DisqualifiedNaturalOfficerReadConverter converter;

    @BeforeEach
    void setUp() {
        SimpleModule module = new SimpleModule();
        module.addDeserializer(LocalDate.class, new LocalDateDeSerializer());
        converter = new DisqualifiedNaturalOfficerReadConverter(
                JsonMapper.builder().addModule(module).build());
    }

    @Test
    void canConvertDocument() {
        Document document = new Document("forename", OFFICER_NAME);
        NaturalDisqualificationApi disqualification = converter.convert(document);

        assertNotNull(disqualification);
        assertEquals(OFFICER_NAME, disqualification.getForename());
    }

    @ParameterizedTest(name = "date of birth {0}")
    @ValueSource(strings = {"1969-12-31", "1970-01-01", "1987-03-25"})
    void canConvertDocumentForDatesBeforeOnAndAfter1970(String dateOfBirthString) {
        LocalDate dateOfBirth = LocalDate.parse(dateOfBirthString);
        Date dob = Date.from(dateOfBirth.atStartOfDay(ZoneOffset.UTC).toInstant());
        Document document = new Document("forename", OFFICER_NAME).append("date_of_birth", dob);

        NaturalDisqualificationApi disqualification = converter.convert(document);

        assertNotNull(disqualification);
        assertEquals(OFFICER_NAME, disqualification.getForename());
        assertEquals(dateOfBirth, disqualification.getDateOfBirth());
    }

}
