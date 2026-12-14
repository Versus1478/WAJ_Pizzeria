package sk.ukf.pizzeria.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class AppUserDetails implements UserDetails {

	private static final long serialVersionUID = 1L;

	private final Long id;
	private final String email;
	private final String password;
	private final String displayName;
	private final List<SimpleGrantedAuthority> authorities;

	public AppUserDetails(Long id, String email, String password, String displayName, List<SimpleGrantedAuthority> authorities) {
		this.id = id;
		this.email = email;
		this.password = password;
		this.displayName = displayName;
		this.authorities = authorities;
	}

	public Long getId() {
		return id;
	}

	public String getDisplayName() {
		return displayName;
	}

	public boolean hasRole(String role) {
		return authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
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
		return email;
	}

}
