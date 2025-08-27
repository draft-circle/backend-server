package com.writerbubble.draftcircle.services.fanfic;

import com.writerbubble.draftcircle.models.fanfics.FanficDescription;
import com.writerbubble.draftcircle.models.users.User;

public interface FanficDescriptionService {
    FanficDescription createFanfic(FanficDescription fanfic, User currentUser);
}