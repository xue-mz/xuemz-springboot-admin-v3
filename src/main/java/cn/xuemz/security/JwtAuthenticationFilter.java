package cn.xuemz.security;

import cn.xuemz.cache.redis.RoleCodesCache;
import cn.xuemz.cache.redis.SysUserTokenCache;
import cn.xuemz.constants.Constants;
import cn.xuemz.exception.BusinessException;
import cn.xuemz.pojo.entity.SysUserDo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * JWT + Redis 会话校验过滤器
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Resource
    private JwtTokenProvider jwtTokenProvider;

    @Resource
    private SysUserTokenCache sysUserTokenCache;

    @Resource
    private RoleCodesCache roleCodesCache;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);
        if (StringUtils.hasText(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
            authenticateToken(token);
        }
        filterChain.doFilter(request, response);
    }

    private void authenticateToken(String token) {
        try {
            String account = jwtTokenProvider.getAccountFromToken(token);
            SysUserDo sysUserDo = sysUserTokenCache.getUserInfoByToken(token);
            if (sysUserDo == null) {
                SecurityContextHolder.clearContext();
                log.debug("JWT 会话不存在或已过期, account={}", account);
                return;
            }
            if (!account.equals(sysUserDo.getAccount())) {
                SecurityContextHolder.clearContext();
                log.warn("JWT 账号不匹配, tokenAccount={}, sessionAccount={}", account, sysUserDo.getAccount());
                return;
            }

            List<String> roleCodes = roleCodesCache.getRoleCodes(account);
            if (roleCodes.isEmpty()) {
                SecurityContextHolder.clearContext();
                log.debug("JWT 角色缓存为空, account={}", account);
                return;
            }

            LoginUser loginUser = new LoginUser(sysUserDo, roleCodes, token);
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(loginUser, token, loginUser.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (BusinessException e) {
            SecurityContextHolder.clearContext();
            log.debug("JWT 令牌无效: code={}, msg={}", e.getCode(), e.getMsg());
        } catch (DataAccessException e) {
            SecurityContextHolder.clearContext();
            log.error("JWT 认证 Redis 访问失败", e);
        } catch (Exception e) {
            SecurityContextHolder.clearContext();
            log.warn("JWT 认证过程发生异常", e);
        }
    }

    private String resolveToken(HttpServletRequest request) {
        String authorization = request.getHeader(Constants.AUTHORIZATION_HEADER);
        if (StringUtils.hasText(authorization) && authorization.startsWith(Constants.BEARER_PREFIX)) {
            return authorization.substring(Constants.BEARER_PREFIX.length()).trim();
        }
        return null;
    }

}
