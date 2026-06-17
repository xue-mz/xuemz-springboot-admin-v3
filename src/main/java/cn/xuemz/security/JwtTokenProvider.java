package cn.xuemz.security;

import cn.xuemz.enums.CustomExceptionEnums;
import cn.xuemz.exception.BusinessException;
import cn.xuemz.utils.DataVerifyUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 签发与解析
 */
@Component
public class JwtTokenProvider {

    private static final String CLAIM_ACCOUNT = "claim";

    @Resource
    private JwtProperties jwtProperties;

    public String createToken(String account) {
        DataVerifyUtils.objIsBlankError(account);
        Date now = new Date();
        return Jwts.builder()
                .claim(CLAIM_ACCOUNT, account)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + jwtProperties.getExpirationMs()))
                .signWith(signingKey())
                .compact();
    }

    public Claims parseToken(String token) {
        DataVerifyUtils.objIsBlankError(token);
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            if (claims == null) {
                throw new BusinessException(CustomExceptionEnums.Token_Proof_Verify_0004);
            }
            return claims;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(CustomExceptionEnums.Token_Proof_Verify_0004);
        }
    }

    public String getAccountFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get(CLAIM_ACCOUNT, String.class);
    }

    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

}
