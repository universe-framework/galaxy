package eu.lpinto.universe.controllers;

import eu.lpinto.universe.controllers.exceptions.PermissionDeniedException;
import eu.lpinto.universe.persistence.entities.Invite;
import eu.lpinto.universe.persistence.entities.Organization;
import java.util.HashMap;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class InviteControllerPermissionsTest {

    private final Organization organization = new Organization(10L);
    private final Invite invite = new Invite(organization, "ana@example.com", "http://localhost/", "Ana");

    @Mock
    private WorkerController workerController;

    @Mock
    private OrganizationController organizationController;

    @InjectMocks
    private InviteController controller;

    @Test
    public void onlyAdministratorsInvite() {
        assertThrows(PermissionDeniedException.class, () -> controller.create(1L, new HashMap<>(), invite));

        verifyNoInteractions(organizationController);
    }

    @Test
    public void administratorsInvite() throws Exception {
        when(workerController.isAdministrator(1L, organization)).thenReturn(true);

        assertEquals(true, controller.assertPremissionsCreate(1L, invite));
    }
}
