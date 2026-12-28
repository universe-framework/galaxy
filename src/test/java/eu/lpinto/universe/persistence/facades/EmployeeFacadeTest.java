package eu.lpinto.universe.persistence.facades;

import eu.lpinto.universe.persistence.entities.Employee;
import eu.lpinto.universe.persistence.entities.User;
import javax.persistence.EntityManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class EmployeeFacadeTest {

    @Mock
    private EntityManager em;

    @Mock
    private CompanyFacade companyFacade;

    @InjectMocks
    private EmployeeFacade facade;

    @Test
    public void editKeepsTheUser() throws Exception {
        assertEquals(Long.valueOf(1L), editedUser(new User(1L)));
    }

    @Test
    public void editSetsAMissingUser() throws Exception {
        assertEquals(Long.valueOf(2L), editedUser(null));
    }

    private Long editedUser(final User savedUser) throws Exception {
        Employee saved = new Employee(5L);
        saved.setUser(savedUser);
        when(em.find(Employee.class, 5L)).thenReturn(saved);
        Employee edited = new Employee(5L);
        edited.setUser(new User(2L));

        facade.edit(edited);

        verify(em).merge(edited);
        return edited.getUser().getId();
    }
}
