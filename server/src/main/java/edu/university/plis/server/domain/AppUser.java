package edu.university.plis.server.domain;

import edu.university.plis.shared.model.RoleName;
import jakarta.persistence.*;

@Entity
@Table(name = "app_users", uniqueConstraints = @UniqueConstraint(name = "uk_user_username", columnNames = "username"))
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private RoleName role;

    @Column(name = "display_name", nullable = false, length = 120)
    private String displayName;

    @Column(nullable = false)
    private boolean enabled = true;

    // Wrapper + DB default so existing rows (pre-flag databases upgraded with
    // ddl-auto=update) read as false instead of failing on a NULL column.
    @Column(name = "must_change_password", columnDefinition = "boolean default false")
    private Boolean mustChangePassword = false;

    protected AppUser() {
    }

    public AppUser(String username, String passwordHash, RoleName role, String displayName) {
        this(username, passwordHash, role, displayName, false);
    }

    public AppUser(String username, String passwordHash, RoleName role, String displayName,
                   boolean mustChangePassword) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.displayName = displayName;
        this.mustChangePassword = mustChangePassword;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public RoleName getRole() {
        return role;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void updatePasswordHash(String newPasswordHash) {
        passwordHash = newPasswordHash;
    }

    /** True while the account still uses a teacher-issued / default initial password. */
    public boolean isMustChangePassword() {
        return Boolean.TRUE.equals(mustChangePassword);
    }

    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
