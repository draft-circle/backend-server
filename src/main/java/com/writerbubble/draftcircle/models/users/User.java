package com.writerbubble.draftcircle.models.users;

import com.writerbubble.draftcircle.annotations.MinimumAge;
import com.writerbubble.draftcircle.enums.UserRole;
import com.writerbubble.draftcircle.models.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;


import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.Objects;

/**
 * The user entity
 * <p>
 * Meant to extend the default user profile from Spring Security
 * A unique profile meant for the user to authenticate and access
 * certain services of the application</p>
 *
 * <p><b>Notes:</b> <code>UserDetails</code> was removed after delegating authentication to Keycloak</p>
 */
@Setter
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_user_email", columnList = "email"),
        @Index(name = "idx_user_username", columnList = "username"),
        @Index(name = "idx_user_last_seen", columnList = "last_seen_at")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_email", columnNames = "email"),
        @UniqueConstraint(name = "uk_user_username", columnNames = "username")
})
public class User extends BaseEntity {
    /**
     * ID of the user. Must be unique.
     */
    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Email of the user. Required.
     * <p>
     * Ex. `ficwriter@example.com`
     */
    @Getter
    @Column(unique = true, nullable = false)
    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;


    /**
     * Username of the user. Required. Must be between 5 and 50 characters. Only alphanumerical characters and _, - allowed.
     * <p>
     * Ex. ficwriter37_ofthe-woods
     */
    @Getter
    @Column(unique = true, nullable = false)
    @NotBlank(message = "Username is required")
    @Size(min = 5, max = 50, message = "Username must be between 5 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Username can only contain letters, numbers, underscores, and hyphens")
    private String username;


    /**
     * <p>Keycloak ID of the user. Unique.</p>
     * <p><i>Ex. 12345678-1234-1234-1234-123456789abcde</i></p>
     * <p>It comes from the <code>sub</code> attribute of the JWT token.</p>
     */
    @Getter
    @Column(name = "keycloak_id", unique = true, nullable = false, updatable = false)
    private String keycloakId;

    /**
     * The role of the user. Can be NORMAL, STAFF, BANNED or ADMIN.
     * <p>Every new user is coming by default with the NORMAL role, which gives regular permissions.</p>
     * <p>Users with the STAFF or ADMIN role are under promotion.</p>
     */
    @Getter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role = UserRole.NORMAL;

    /**
     * <p>The date of birth. <b>Required.</b></p>
     * <p>Every user must be at least 13 years old or older. Birth date is then determined if the user is under 18 or not.</p>
     * <p>Users under 18 are flagged as minors and thus can't access to explicit content, nor tag their stories as explicit.</p>
     */
    @Getter
    @Column(nullable = false)
    @NotNull(message = "Date of birth is required")
    @MinimumAge(value = 13, message = "You must be at least 13 years old to register")
    private LocalDate dateOfBirth;



    /**
     * <p>The timestamp at which the user showed last signs of activity.</p>
     * <p>Automatically records the timestamp at which the user made an action.</p>
     */
    @Getter
    @Column(name = "last_seen_at")
    private LocalDateTime lastSeenAt;

    /**
     * <p>Checks if the user is activated.</p>
     */
    @Getter
    @Column(name = "is_active")
    private boolean isActive = true;

    @Getter
    @Column(name = "email_verified")
    private boolean emailVerified = false;

    @Getter
    @Column(name = "email_verification_token")
    private String emailVerificationToken;

    /**
     * Timestamp showing when the account was deactivated.
     */
    @Getter
    @Column(name = "deactivated_at")
    private LocalDateTime deactivatedAt;

    /**
     * <p>Checks if the user is online or not.</p>
     */
    @Getter
    @Column(name = "is_online")
    private boolean isOnline = true;

    // One-to-one relationships
    /**
     * One-to-one relationship with the author's profile. Every registered and active user automatically has
     * a bare-minimum author profile that they can modify to their liking, upon account activation.
     */
    @Getter
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private AuthorProfile authorProfile;

    /**
     * One-to-one relationship with the user's preferences. Every registered and active user automatically
     * has user preferences by default that they can modify to their liking, upon account activation.
     */
    @Getter
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private UserPreferences userPreferences;

    // Constructors
    public User() {
    }

    public User(String email, String username,  LocalDate dateOfBirth, UserRole role) {
        this.email = email;
        this.username = username;
        this.dateOfBirth = dateOfBirth;
        this.role = role;
    }


    public boolean isMinor(Clock clock) {
        LocalDate today = LocalDate.now(clock);
        return Period.between(dateOfBirth, today).getYears() < 18;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", username='" + username + '\'' +
                ", password='[PROTECTED]'" +
                ", role=" + role +
                ", dateOfBirth=" + dateOfBirth +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", lastSeenAt=" + lastSeenAt +
                ", isActive=" + isActive +
                ", deactivatedAt=" + deactivatedAt +
                ", isOnline=" + isOnline +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public void deactivate(Clock clock) {
        this.isActive = false;
        this.deactivatedAt = LocalDateTime.now(clock);
        this.isOnline = false;
    }

    public void reactivate() {
        this.isActive = true;
        this.deactivatedAt = null;
    }

    public int getAge(Clock clock) {
        return Period.between(dateOfBirth, LocalDate.now(clock)).getYears();
    }


}
