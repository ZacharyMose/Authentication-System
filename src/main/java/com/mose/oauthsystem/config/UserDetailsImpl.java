package com.mose.oauthsystem.config;

import com.mose.oauthsystem.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import net.minidev.json.annotate.JsonIgnore;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
public class UserDetailsImpl implements UserDetails {
    @Getter
    private Long id;
    private String username;
    @Getter
    private String email;

    @JsonIgnore
    private String password; // Don't include password in json response
    private boolean enabled;
    private boolean accountNonLocked;

    @Getter
    private boolean emailVerified;

    private Collection<? extends GrantedAuthority> authorities;

    /*
    Build UserDetails implementation
    This static factory method converts our user entity to UserDetails
    * */
    public static UserDetailsImpl build(User user) {
        // convert roles to spring security authorities
        Collection<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getRoleName()))
                .collect(Collectors.toList());

        return new UserDetailsImpl(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPassword(),
                user.isEnabled(),
                user.getAccountLocked(),
                user.getAccountLocked(),
                authorities
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

      /* Account locking - based on our accountLocked field
     * Returns false if account is locked due to failed login attempts
     */
    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

      /* Credentials expiration - we don't implement password expiration, so always return true
            * Can be extended to force password changes after certain period
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Account enabled - based on our enabled field
     * Allows admins to disable accounts without deletion
     */
    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
