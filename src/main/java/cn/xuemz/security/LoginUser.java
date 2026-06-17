package cn.xuemz.security;

import cn.xuemz.constants.Constants;
import cn.xuemz.pojo.entity.SysUserDo;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 登录用户上下文
 */
@Getter
public class LoginUser implements UserDetails {

    private final SysUserDo sysUserDo;
    private final List<String> roleCodes;
    private final String token;

    public LoginUser(SysUserDo sysUserDo, List<String> roleCodes, String token) {
        this.sysUserDo = sysUserDo;
        this.roleCodes = roleCodes == null ? Collections.emptyList() : roleCodes;
        this.token = token;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roleCodes.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return sysUserDo.getAccount();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return sysUserDo.getState() != null && sysUserDo.getState() == Constants.USER_STATE_START;
    }

}
