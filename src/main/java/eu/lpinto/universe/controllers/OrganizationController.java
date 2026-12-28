package eu.lpinto.universe.controllers;

import eu.lpinto.universe.controllers.exceptions.PermissionDeniedException;
import eu.lpinto.universe.controllers.exceptions.PreConditionException;
import eu.lpinto.universe.controllers.exceptions.UnexpectedException;
import eu.lpinto.universe.controllers.exceptions.UnknownIdException;
import eu.lpinto.universe.persistence.entities.*;
import eu.lpinto.universe.persistence.facades.CompanyFacade;
import eu.lpinto.universe.persistence.facades.OrganizationFacade;
import eu.lpinto.universe.persistence.facades.UserFacade;
import eu.lpinto.universe.persistence.facades.WorkerFacade;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ejb.EJB;
import javax.ejb.Stateless;

/**
 *
 * @author Rita
 */
@Stateless
public class OrganizationController extends AbstractControllerCRUD<Organization> {

    private static final Boolean ENABLE_DEFAULT = true;
    private static final Boolean WORKER_ENABLE_DEFAULT = true;

    @EJB
    private OrganizationFacade facade;

    @EJB
    private CompanyFacade companyFacade;

    @EJB
    private UserFacade userFacade;

    @EJB
    private WorkerFacade workerFacade;

    /*
     * Controllers
     */
    public OrganizationController() {
        super(Organization.class.getCanonicalName());
    }

    /*
     * Public methods
     */
    @Override
    public Organization doRetrieve(Long userID, Map<String, Object> options, Long id) throws UnknownIdException, PreConditionException {
        return getFacade().retrieveAndFilterIP(id, (String) options.get("remoteAddr"));
    }

    @Override
    public void doCreate(final Long userID, final Map<String, Object> options, Organization newOrganization) throws PreConditionException, UnknownIdException, PermissionDeniedException {

        /*
         * Preconditions
         */
        final String key = "user";
        if (false == options.containsKey(key)) {
            throw new UnexpectedException("Missing userID");
        }

        if (newOrganization.getCompany() == null || newOrganization.getCompany().getId() == null) {
            throw new UnexpectedException("Missing company id");
        }

        newOrganization.setRegion(regionOf(newOrganization.getCountry(), newOrganization.getRegion()));

        /*
         * Method Body
         */
        Company savedCompany = companyFacade.retrieve(newOrganization.getCompany().getId());

        if (savedCompany == null) {
            throw new PreConditionException("company", "unknown");
        }

        List<Employee> employees = savedCompany.getEmployees();

        Employee currentEmployee = null;

        for (Employee employee : employees) {
            if (employee.getUser() != null && userID.equals(employee.getUser().getId())) {
                currentEmployee = employee;
            }
        }

        if (currentEmployee == null) {
            throw new PreConditionException("organization.company", "User is not a employee");
        }

        User user = userFacade.retrieve(userID);

        /*
         * Creates a new Organization
         */
        if (newOrganization instanceof UniverseEntity) {
            Organization organizationEntity = (Organization) newOrganization;

            Calendar newNow = options.get("now") == null ? new GregorianCalendar() : (Calendar) options.get("now");
            organizationEntity.setCreated(newNow);
            organizationEntity.setUpdated(newNow);
        }

        newOrganization.setEnable(ENABLE_DEFAULT);
        newOrganization.setCompany(currentEmployee.getCompany());
        super.doCreate(userID, options, newOrganization);

        Worker worker = new Worker();
        worker.setName(currentEmployee.getUser().getName());
        worker.setEmail(user.getEmail());
        worker.setRole(WorkerProfile.ADMIN);
        worker.setEnable(WORKER_ENABLE_DEFAULT);
        worker.setOrganization(newOrganization);
        worker.setEmployee(currentEmployee);
        workerFacade.create(worker);
    }

    @Override
    public void doUpdate(final Long userID, final Map<String, Object> options, Organization newOrganization) throws PreConditionException {
        /* A client that does not know the region sends none: the organization keeps its region. An empty region removes it. */
        boolean keepRegion = newOrganization.getRegion() == null;

        if (false == keepRegion) {
            newOrganization.setRegion(regionOf(newOrganization.getCountry(), newOrganization.getRegion()));
        }

        try {
            Organization savedOrganization = super.doRetrieve(userID, options, newOrganization.getId());

            if (savedOrganization.getWorkers() != null && !savedOrganization.getWorkers().isEmpty()) {
                newOrganization.setWorkers(savedOrganization.getWorkers());
            }

            if (newOrganization.getEnable() == null) {
                newOrganization.setEnable(savedOrganization.getEnable());
            }

            if (keepRegion) {
                newOrganization.setRegion(savedOrganization.getRegion());
            }

            newOrganization.setExternalID(savedOrganization.getExternalID());
            newOrganization.setCompany(savedOrganization.getCompany());

            super.doUpdate(userID, options, newOrganization);

        } catch (UnknownIdException | PreConditionException ex) {
            Logger.getLogger(OrganizationController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /*
     * The region of an organization is the ISO 3166-2 code of a subdivision of its country, such as PT-20 for the Azores
     * or PT-30 for Madeira. An empty region is no region.
     */
    static String regionOf(final String country, final String region) throws PreConditionException {
        if (region == null || region.trim().isEmpty()) {
            return null;
        }

        String code = region.trim().toUpperCase(Locale.ROOT);

        if (false == code.matches("[A-Z]{2}-[A-Z0-9]{1,3}")) {
            throw new PreConditionException("region", "must be an ISO 3166-2 code, such as PT-20");
        }

        if (country != null && false == country.trim().isEmpty() && false == code.startsWith(country.trim().toUpperCase(Locale.ROOT) + "-")) {
            throw new PreConditionException("region", "must be a region of the country " + country.trim());
        }

        return code;
    }

    @Override
    public void doDelete(final Long userID, final Map<String, Object> options, Organization savedOrganization) throws PreConditionException {
        try {
            Organization organization = super.doRetrieve(userID, options, savedOrganization.getId());
            savedOrganization.setExternalID(organization.getExternalID());
            savedOrganization.setEnable(false);
            savedOrganization.setCompany(organization.getCompany());
            super.doUpdate(userID, options, savedOrganization);
        } catch (UnknownIdException ex) {
            Logger.getLogger(OrganizationController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /*
     * Helpers
     */
    @Override
    public Boolean assertPremissionsCreate(Long userID, Organization entity) throws PermissionDeniedException {
        if (entity.getId() == null && userID != null) {
            return true;
        }
        throw new PermissionDeniedException();
    }

    @Override
    public Boolean assertPremissionsRead(Long userID, Organization entity) throws PermissionDeniedException {
        return true;
    }

    @Override
    public Boolean assertPremissionsUpdateDelete(Long userID, Organization entity) throws PermissionDeniedException {
        if (false == isMember(userID, entity.getId())) {
            throw new PermissionDeniedException();
        }

        try {
            Organization savedOrganization = super.doRetrieve(userID, new HashMap<>(0), entity.getId());
            if (savedOrganization.getEnable() == true) {
                return true;
            } else {
                throw new PermissionDeniedException();
            }
        } catch (UnknownIdException | PreConditionException ex) {
            Logger.getLogger(OrganizationController.class.getName()).log(Level.SEVERE, null, ex);
        }
        return true;
    }

    private boolean isMember(final Long userID, final Long organizationID) {
        return userID != null
               && (isSystemAdmin(userID)
                   || userFacade.isGod(userID)
                   || false == workerFacade.findByOrganizationAndUser(organizationID, userID).isEmpty());
    }

    /*
     * Getters / Setters
     */
    @Override
    public OrganizationFacade getFacade() {
        return facade;
    }

}
