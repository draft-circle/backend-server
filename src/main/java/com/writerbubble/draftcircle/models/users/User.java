package com.writerbubble.draftcircle.models.users;

import com.writerbubble.draftcircle.annotations.MinimumAge;
import com.writerbubble.draftcircle.enums.UserRole;
import com.writerbubble.draftcircle.models.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;


import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * The user entity
 * <p>
 * Meant to extend the default user profile from Spring Security
 * A unique profile meant for the user to authenticate and access
 * certain services of the application
 */
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_user_email", columnList = "email"),
        @Index(name = "idx_user_username", columnList = "username"),
        @Index(name = "idx_user_last_seen", columnList = "last_seen_at")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_email", columnNames = "email"),
        @UniqueConstraint(name = "uk_user_username", columnNames = "username")
})
public class User extends BaseEntity implements UserDetails {
    /**
     * ID of the user. Must be unique.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Email of the user. Required.
     * <p>
     * Ex. `ficwriter@example.com`
     */
    @Column(unique = true, nullable = false)
    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    /**
     * Username of the user. Required. Must be between 5 and 50 characters. Only alphanumerical characters and _, - allowed.
     * <p>
     * Ex. ficwriter37_ofthe-woods
     */
    @Column(unique = true, nullable = false)
    @NotBlank(message = "Username is required")
    @Size(min = 5, max = 50, message = "Username must be between 5 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Username can only contain letters, numbers, underscores, and hyphens")
    private String username;

    /**
     * The password of the user. Required.
     * <p>
     * As an entity, the password is stored as the encrypted version of what the user passed into input, using a secret
     * key. Rules for password validation is at least 14 characters long and lower than 64 characters.
     * It must contain a mix of:
     * <ul>
     *     <li>Upper case letters (A-Z)</li>
     *     <li>Lower case letters (a-z)</li>
     *     <li>Digits (0-9)</li>
     *     <li>Special characters (<code>!@#$%^&*()</code>)</li>
     * </ul>
     * <p>
     * The password must not be too common (eg. 123456789abcde or sunshine) and must not be too close to the username.
     * <p>The password stored in entity is the hashed password.</p>
     */
    @Column(nullable = false)
    @NotNull(message = "Password is required")
    private String password;

    /**
     * The role of the user. Can be NORMAL, STAFF, BANNED or ADMIN.
     * <p>Every new user is coming by default with the NORMAL role, which gives regular permissions.</p>
     * <p>Users with the STAFF or ADMIN role are under promotion.</p>
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role = UserRole.NORMAL;

    /**
     * <p>The date of birth. <b>Required.</b></p>
     * <p>Every user must be at least 13 years old or older. Birth date is then determined if the user is under 18 or not.</p>
     * <p>Users under 18 are flagged as minors and thus can't access to explicit content, nor tag their stories as explicit.</p>
     */
    @Column(nullable = false)
    @NotNull(message = "Date of birth is required")
    @MinimumAge(value = 13, message = "You must be at least 13 years old to register")
    private LocalDate dateOfBirth;



    /**
     * <p>The timestamp at which the user showed last signs of activity.</p>
     * <p>Automatically records the timestamp at which the user made an action.</p>
     */
    @Column(name = "last_seen_at")
    private LocalDateTime lastSeenAt;

    /**
     * <p>Checks if the user is activated.</p>
     */
    @Column(name = "is_active")
    private boolean isActive = true;

    @Column(name = "email_verified")
    private boolean emailVerified = false;

    @Column(name = "email_verification_token")
    private String emailVerificationToken;

    /**
     * Timestamp showing when the account was deactivated.
     */
    @Column(name = "deactivated_at")
    private LocalDateTime deactivatedAt;

    /**
     * <p>Checks if the user is online or not.</p>
     */
    @Column(name = "is_online")
    private boolean isOnline = true;

    // One-to-one relationships
    /**
     * One-to-one relationship with the author's profile. Every registered and active user automatically has
     * a bare-minimum author profile that they can modify to their liking, upon account activation.
     */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private AuthorProfile authorProfile;

    /**
     * One-to-one relationship with the user's preferences. Every registered and active user automatically
     * has user preferences by default that they can modify to their liking, upon account activation.
     */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private UserPreferences userPreferences;

    // Constructors
    public User() {
    }

    public User(String email, String username, String password, LocalDate dateOfBirth, UserRole role) {
        this.email = email;
        this.username = username;
        this.password = password;
        this.dateOfBirth = dateOfBirth;
        this.role = role;
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return isActive && deactivatedAt == null;
    }

    @Override
    public boolean isAccountNonLocked() {
        return isActive && role != UserRole.BANNED;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return isActive;
    }

    @Override
    public boolean isEnabled() {
        return isActive;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public void setPassword(String password) {
        this.password = password;
    }


    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public AuthorProfile getAuthorProfile() {
        return authorProfile;
    }

    public void setAuthorProfile(AuthorProfile authorProfile) {
        this.authorProfile = authorProfile;
    }

    public UserPreferences getUserPreferences() {
        return userPreferences;
    }

    public void setUserPreferences(UserPreferences userPreferences) {
        this.userPreferences = userPreferences;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public boolean isMinor(Clock clock) {
        LocalDate today = LocalDate.now(clock);
        return Period.between(dateOfBirth, today).getYears() < 18;
    }

    public LocalDateTime getLastSeenAt() {
        return lastSeenAt;
    }

    public boolean isOnline() {
        return isOnline;
    }

    public void setOnline(boolean online) {
        isOnline = online;
    }

    public void setLastSeenAt(LocalDateTime lastSeenAt) {
        this.lastSeenAt = lastSeenAt;
    }

    public LocalDateTime getDeactivatedAt() {
        return deactivatedAt;
    }

    public void setDeactivatedAt(LocalDateTime deactivatedAt) {
        this.deactivatedAt = deactivatedAt;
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


    public boolean isEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    public String getEmailVerificationToken() {
        return emailVerificationToken;
    }

    public void setEmailVerificationToken(String emailVerificationToken) {
        this.emailVerificationToken = emailVerificationToken;
    }


}
