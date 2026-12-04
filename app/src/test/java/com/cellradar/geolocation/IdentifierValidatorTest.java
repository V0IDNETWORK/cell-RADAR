package com.cellradar.geolocation;

import com.cellradar.domain.model.CellRecord;
import org.junit.Test;
import static org.junit.Assert.*;

public class IdentifierValidatorTest {
    private CellRecord record(String mcc, String mnc, String area, String cellId) {
        return new CellRecord("LTE", mcc, mnc, cellId, area, "42", "1300",
                -95, 3, -95, -10, null, 12, null,
                1, 0, true, 1L, 2L);
    }

    @Test public void acceptsIranianThreeDigitMccAndTwoDigitMnc() {
        assertTrue(IdentifierValidator.isValid(record("432", "11", "12345", "678901")));
    }

    @Test public void acceptsThreeDigitMncAndLargeNumericCellId() {
        assertTrue(IdentifierValidator.isValid(record("432", "123", "65535", "68719476735")));
    }

    @Test public void rejectsMissingOrNonNumericIdentifiers() {
        assertFalse(IdentifierValidator.isValid(record(null, "11", "123", "456")));
        assertFalse(IdentifierValidator.isValid(record("432", "1A", "123", "456")));
        assertFalse(IdentifierValidator.isValid(record("432", "11", "-1", "456")));
    }
}
