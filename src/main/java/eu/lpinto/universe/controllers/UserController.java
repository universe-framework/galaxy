package eu.lpinto.universe.controllers;

import eu.lpinto.universe.api.util.Digest;
import eu.lpinto.universe.controllers.exceptions.PermissionDeniedException;
import eu.lpinto.universe.controllers.exceptions.PreConditionException;
import eu.lpinto.universe.controllers.exceptions.UnknownIdException;
import eu.lpinto.universe.persistence.entities.EmailValidation;
import eu.lpinto.universe.persistence.entities.Image;
import eu.lpinto.universe.persistence.entities.User;
import eu.lpinto.universe.persistence.facades.EmailValidationFacade;
import eu.lpinto.universe.persistence.facades.TokenFacade;
import eu.lpinto.universe.persistence.facades.UserFacade;
import java.util.Calendar;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ejb.EJB;
import javax.ejb.Stateless;

/**
 * Controller for User entity.
 *
 * @author Luis Pinto <code>- mail@lpinto.eu</code>
 */
@Stateless
public class UserController extends AbstractControllerCRUD<User> {

    @EJB
    private UserFacade facade;

    @EJB
    private TokenFacade tokenFacade;

    @EJB
    private EmailController emailController;

    @EJB
    private ImageController imageController;

    @EJB
    private EmailValidationFacade emailValidationFacade;

    public UserController() {
        super(User.class.getCanonicalName());
    }

    /*
     * CRUD
     */
    @Override
    public void doCreate(Long userID, Map<String, Object> options, User entity) throws UnknownIdException, PermissionDeniedException, PreConditionException {

        Image newImage = null;

        if (entity.getCurrentAvatar() != null) {
            newImage = entity.getCurrentAvatar();
            entity.setCurrentAvatar(null);
        }

        super.doCreate(userID, options, entity);

        try {
            if (newImage != null) {
                newImage.setName("User_" + entity.getId() + "_Image#1");
                imageController.create(entity.getId(), options, newImage);
                entity.setCurrentAvatar(newImage);
            }
        } catch (RuntimeException ex) {
            super.delete(userID, options, entity.getId());
            throw ex;
        }

        /*
         * Email validation - best effort.
         *
         * Sending the validation email (SMTP) or persisting the validation record must never
         * abort registration: an email-infrastructure outage previously bubbled up as a generic
         * HTTP 500 and, worse, rolled the freshly created account back. Log and carry on so the
         * user is created; the address can be validated later.
         */
        if (entity.getBaseUrl() != null) {
            try {
                EmailValidation newEmailValidation = new EmailValidation(entity.getEmail(), entity.getBaseUrl(), entity.getName());
                emailValidationFacade.create(newEmailValidation);
                newEmailValidation.setCode();
                emailValidationFacade.edit(newEmailValidation);

                emailController.sendValidation((String) options.get("locale"), entity.getEmail(), entity.getName(), newEmailValidation.getUrl());
            } catch (RuntimeException | PreConditionException ex) {
                Logger.getLogger(UserController.class.getName()).log(Level.SEVERE,
                        "User " + entity.getId() + " was created but the validation email step failed; continuing without aborting signup.", ex);
            }
        }
    }

    @Override
    public void doUpdate(Long userID, Map<String, Object> options, User entity) throws PreConditionException {
        Image newImage = null;

        try {
            User savedUser = doRetrieve(userID, options, userID);

            if (entity.getCurrentAvatar() != null) {
                if (savedUser.getCurrentAvatar() != null) {
                    Image savedAvatar = savedUser.getCurrentAvatar();
                    if (savedAvatar.getUrl().equals(entity.getCurrentAvatar().getUrl())) {
                        entity.setCurrentAvatar(savedAvatar);
                    } else {
                        newImage = entity.getCurrentAvatar();
                        entity.setCurrentAvatar(null);
                    }
                }

            }

            if (entity.getPassword() == null) {
                entity.setPassword(savedUser.getPassword());
            }

            entity.setGod(savedUser.getGod());

        } catch (UnknownIdException ex) {
            throw new PreConditionException("id", "Unknown");
        }

        super.doUpdate(userID, options, entity);

        if (newImage != null) {
            try {
                newImage.setName("User_" + entity.getId() + "_Image#2");
                imageController.create(entity.getId(), options, newImage);
                entity.setCurrentAvatar(newImage);

            } catch (UnknownIdException ex) {
                throw new PreConditionException("id", "Unknown");

            } catch (PermissionDeniedException ex) {
                throw new PreConditionException("image", "missing create permissions");
            }
        }
    }

    @Override
    public void doDelete(final Long userID, final Map<String, Object> options, final User savedEntity) throws PreConditionException {
        emailController.sendAccountDeletionRequest(
                savedEntity.getId(),
                savedEntity.getName(),
                savedEntity.getEmail(),
                getCandidateRequestContextValue(options, "requestSource", "source", "x-request-source", "X-Request-Source"),
                getCandidateRequestContextValue(options, "authenticatedClient", "client", "clientId", "x-client-id", "X-Client-Id", "X-Client-ID"),
                getCandidateRequestContextValue(options, "requestIp", "remoteAddr", "ip", "x-forwarded-for", "X-Forwarded-For"),
                getCandidateRequestContextValue(options, "userAgent", "user-agent", "User-Agent"),
                getCandidateRequestContextValue(options, "requestId", "x-request-id", "X-Request-Id")
        );
        savedEntity.setDeleted(Calendar.getInstance());
        facade.edit(savedEntity);
        tokenFacade.delete(savedEntity.getId());
    }

    private String getCandidateRequestContextValue(final Map<String, Object> options, final String... keys) {
        if (options == null || keys == null) {
            return null;
        }

        for(final String key : keys) {
            if (key == null) {
                continue;
            }

            final Object value = options.get(key);
            if (value == null) {
                continue;
            }

            final String normalized = String.valueOf(value).trim();
            if (!normalized.isEmpty()) {
                return normalized;
            }
        }

        return null;
    }

    /*
     * Custom controller services
     */
    public User retrieveByEmail(final Long userID, final String email) throws UnknownIdException, PreConditionException {
        /*
         * Preconditions
         */
        if (userID == null) {
            throw missingParameter("userID");
        }

        if (email == null) {
            throw missingParameter("email");
        }

        /*
         * Body
         */
        User savedUser;

        try {
            savedUser = facade.findByEmail(email);

        } catch (RuntimeException ex) {
            throw internalError(ex);
        }

        if (savedUser == null) {
            throw new UnknownIdException(User.class.getCanonicalName(), -1L);
        }

        if (userID.equals(savedUser.getId()) || isSystemAdmin(userID)) {
            /*
             * Own data, or admin - Retrieve all data
             */
            return savedUser;
        } else {
            /*
             * TODO retrieve only public data
             */
            return savedUser;
        }
    }

    public User retrieveByEmailINTERNAL(final String email) throws UnknownIdException, PreConditionException {
        /*
         * Preconditions
         */
        if (email == null) {
            throw missingParameter("email");
        }

        /*
         * Body
         */
        User savedUser;

        try {
            savedUser = facade.findByEmail(email);

        } catch (RuntimeException ex) {
            throw internalError(ex);
        }

        if (savedUser == null) {
            throw new UnknownIdException(User.class.getCanonicalName(), -1L);
        }

        return savedUser;
    }

    public void recoverPassword(final String lang, final String email) throws PreConditionException {
        try {
            User user = retrieveByEmailINTERNAL(email);
            String newPassword = "" + Calendar.getInstance().getTimeInMillis();
            user.setPassword(Digest.getSHA(newPassword));
            facade.edit(user);

            emailController.recoverPassword(lang, email, newPassword);

        } catch (UnknownIdException ex) {
            Logger.getLogger(UserController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    public UserFacade getFacade() {
        return facade;
    }

    @Override
    public Boolean assertPremissionsRead(Long userID, User entity) throws PermissionDeniedException {
        return true;
    }

    @Override
    public Boolean assertPremissionsUpdateDelete(Long userID, User entity) throws PermissionDeniedException {
        return userID.equals(entity.getId());
    }
}
