package eu.lpinto.universe.controllers;

import eu.lpinto.universe.controllers.exceptions.PreConditionException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class OrganizationControllerTest {

    @Test
    public void emptyRegionIsNoRegion() throws PreConditionException {
        assertNull(OrganizationController.regionOf("PT", null));
        assertNull(OrganizationController.regionOf("PT", ""));
        assertNull(OrganizationController.regionOf("PT", "  "));
    }

    @Test
    public void regionIsTrimmedAndUpperCased() throws PreConditionException {
        assertEquals("PT-20", OrganizationController.regionOf("PT", "PT-20"));
        assertEquals("PT-30", OrganizationController.regionOf(" pt ", " pt-30 "));
    }

    @Test
    public void regionIsAcceptedWhenTheCountryIsUnknown() throws PreConditionException {
        assertEquals("PT-20", OrganizationController.regionOf(null, "PT-20"));
        assertEquals("PT-20", OrganizationController.regionOf(" ", "PT-20"));
    }

    @Test
    public void malformedRegionIsRefused() {
        assertRefused("PT", "Azores");
        assertRefused("PT", "20");
        assertRefused("PT", "PT-");
        assertRefused("PT", "PT-2000");
    }

    @Test
    public void regionOfAnotherCountryIsRefused() {
        assertRefused("ES", "PT-20");
    }

    private static void assertRefused(final String country, final String region) {
        PreConditionException ex = assertThrows(PreConditionException.class, () -> OrganizationController.regionOf(country, region));
        assertTrue(ex.getErrors().containsKey("region"));
    }
}
