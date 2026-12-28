package eu.lpinto.universe.controllers;

import eu.lpinto.universe.controllers.exceptions.PermissionDeniedException;
import eu.lpinto.universe.persistence.entities.Organization;
import eu.lpinto.universe.persistence.entities.Worker;
import eu.lpinto.universe.persistence.facades.OrganizationFacade;
import eu.lpinto.universe.persistence.facades.UserFacade;
import eu.lpinto.universe.persistence.facades.WorkerFacade;
import java.util.Collections;
import java.util.HashMap;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.Silent.class)
public class OrganizationControllerPermissionsTest {

    private static final Long USER = 1L;
    private static final Long ORGANIZATION = 10L;

    @Mock
    private OrganizationFacade facade;

    @Mock
    private UserFacade userFacade;

    @Mock
    private WorkerFacade workerFacade;

    @InjectMocks
    private OrganizationController controller;

    @Before
    public void setUp() throws Exception {
        Organization saved = new Organization(ORGANIZATION);
        saved.setEnable(true);
        when(facade.retrieve(ORGANIZATION)).thenReturn(saved);
    }

    @Test
    public void workersEditTheirOrganization() throws Exception {
        when(workerFacade.findByOrganizationAndUser(ORGANIZATION, USER)).thenReturn(Collections.singletonList(new Worker(100L)));

        assertEdits();
    }

    @Test
    public void godUsersEditEveryOrganization() throws Exception {
        when(userFacade.isGod(USER)).thenReturn(true);

        assertEdits();
    }

    @Test
    public void othersDoNotEditTheOrganization() throws Exception {
        assertThrows(PermissionDeniedException.class, () -> controller.update(USER, new HashMap<>(), new Organization(ORGANIZATION)));
        assertThrows(PermissionDeniedException.class, () -> controller.delete(USER, new HashMap<>(), ORGANIZATION));

        verify(facade, never()).edit(any(Organization.class));
    }

    private void assertEdits() throws Exception {
        controller.update(USER, new HashMap<>(), new Organization(ORGANIZATION));
        controller.delete(USER, new HashMap<>(), ORGANIZATION);

        verify(facade, times(2)).edit(any(Organization.class));
    }
}
