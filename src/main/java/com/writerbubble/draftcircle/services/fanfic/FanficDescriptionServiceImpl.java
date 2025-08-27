package com.writerbubble.draftcircle.services.fanfic;


import com.writerbubble.draftcircle.enums.UserRole;
import com.writerbubble.draftcircle.models.fanfics.FanficDescription;
import com.writerbubble.draftcircle.models.users.AuthorProfile;
import com.writerbubble.draftcircle.models.users.User;
import com.writerbubble.draftcircle.repositories.fanfics.FanficDescriptionRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class FanficDescriptionServiceImpl implements FanficDescriptionService {
    private final FanficDescriptionRepository fanficRepo;

    public FanficDescriptionServiceImpl(FanficDescriptionRepository fanficRepo) {
        this.fanficRepo = fanficRepo;
    }

    /**
     * <p>Creates the fanfic through the service.</p>
     *
     * <p>The conditions to create a fanfiction must be the following:</p>
     *
     * <ul>
     *    <li>The current user must be active, meaning their email must be verified</li>
     *    <li>The current user must have an <code>AuthorProfile</code> available</li>
     * </ul>
     *
     * @param fanfic The fanfiction
     * @param currentUser The user creating the fanfiction
     * @return The <code>FanficDescription</code> ready to be persisted
     */
    @Override
    public FanficDescription createFanfic(FanficDescription fanfic, User currentUser) {
        AuthorProfile profile = currentUser.getAuthorProfile();

        if (profile == null || !currentUser.isActive()) {
            throw new AccessDeniedException("User does not have an activated author profile.");
        }

        if (currentUser.getRole() == UserRole.BANNED) {
            throw new AccessDeniedException("Banned users cannot create fanfics.");
        }

        fanfic.setAuthor(profile);
        return fanficRepo.save(fanfic);


    }
}
