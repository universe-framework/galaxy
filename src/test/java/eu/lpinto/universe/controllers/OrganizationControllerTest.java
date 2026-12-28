package eu.lpinto.universe.controllers;

import eu.lpinto.universe.controllers.exceptions.PreConditionException;
import eu.lpinto.universe.persistence.entities.Organization;
import eu.lpinto.universe.persistence.facades.OrganizationFacade;
import java.util.HashMap;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class OrganizationControllerTest {

    @Mock
    private OrganizationFacade facade;

    @InjectMocks
    private OrganizationController controller;

    @Test
    public void updateSavesTheOrganization() throws Exception {
        Organization organization = new Organization(1L);
        when(facade.retrieve(1L)).thenReturn(new Organization(1L));

        controller.doUpdate(2L, new HashMap<>(), organization);

        verify(facade).edit(organization);
    }

    @Test
    public void updateReportsARefusedSave() throws Exception {
        Organization organization = new Organization(1L);
        PreConditionException refusal = new PreConditionException("name", "used");
        when(facade.retrieve(1L)).thenReturn(new Organization(1L));
        doThrow(refusal).when(facade).edit(organization);

        assertSame(refusal, assertThrows(PreConditionException.class, () -> controller.doUpdate(2L, new HashMap<>(), organization)));
    }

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
