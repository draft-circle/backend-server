package com.writerbubble.draftcircle.models.base;

import com.writerbubble.draftcircle.models.users.User;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;

/**
 * An abstract base class for auditable entities with ownership information.
 */
@Getter
@MappedSuperclass
public abstract class OwnedBaseEntity extends BaseEntity {

    @CreatedBy
    @ManyToOne
    @JoinColumn(name = "created_by", updatable = false)
    protected User createdBy;

    @LastModifiedBy
    @ManyToOne
    @JoinColumn(name = "updated_by")
    protected User updatedBy;

}
