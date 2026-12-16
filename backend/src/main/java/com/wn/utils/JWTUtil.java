package com.wn.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.wn.entity.User;

import java.util.Date;

public class JWTUtil {
    public static final String SECRET_KEY = System.getenv("JWT_SECRET");
    public static final long TOKEN_EXPIRE_TIME = 7 * 24 * 60 * 60 * 1000; // 7天过期
    private static final String ISSUER = "football_platform";

    private static Algorithm algorithm() {
        if (SECRET_KEY == null || SECRET_KEY.length() < 32) {
            throw new IllegalStateException("JWT_SECRET must be configured with at least 32 characters");
        }
        return Algorithm.HMAC256(SECRET_KEY);
    }

    /**
     * 生成签名（使用User实体）
     */
    public static String generateToken(User user) {
        Date now = new Date();
        Algorithm algorithm = algorithm();

        String token = JWT.create()
                .withIssuer(ISSUER)
                .withIssuedAt(now)
                .withExpiresAt(new Date(now.getTime() + TOKEN_EXPIRE_TIME))
                .withClaim("id", user.getId())
                .withClaim("email", user.getEmail())
                .withClaim("username", user.getUsername())
                .withClaim("role", user.getRole())
                .sign(algorithm);
        return token;
    }

    /**
     * 验证token
     */
    public static TokenEnum verify(String token) {
        try {
            Algorithm algorithm = algorithm();
            JWTVerifier verifier = JWT.require(algorithm)
                    .withIssuer(ISSUER)
                    .build();
            verifier.verify(token);
            return TokenEnum.TOKENSUCCESS;
        } catch (TokenExpiredException e) {
            return TokenEnum.TOKENEXPIRE;
        } catch (Exception e) {
            return TokenEnum.TOKENINVALID;
        }
    }

    /**
     * 获取token剩余过期时间（毫秒）
     */
    public static long getTokenRemainingTime(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            Date expiresDate = jwt.getExpiresAt();
            Date currentDate = new Date();
            long remainingTime = expiresDate.getTime() - currentDate.getTime();
            return Math.max(remainingTime, 0);
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * 刷新token
     */
    public static String refresh(String token) {
        try {
            DecodedJWT jwt = JWT.decode(token);
            Long userId = jwt.getClaim("id").asLong();
            String email = jwt.getClaim("email").asString();
            String username = jwt.getClaim("username").asString();
            String role = jwt.getClaim("role").asString();

            Algorithm algorithm = algorithm();
            Date now = new Date();

            return JWT.create()
                    .withClaim("id", userId)
                    .withClaim("email", email)
                    .withClaim("username", username)
                    .withClaim("role", role)
                    .withIssuer(ISSUER)
                    .withIssuedAt(now)
                    .withExpiresAt(new Date(now.getTime() + TOKEN_EXPIRE_TIME))
                    .sign(algorithm);
        } catch (JWTDecodeException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 从token获取用户ID
     */
    public static Long getUserId(String token) {
        try {
            return JWT.decode(token).getClaim("id").asLong();
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 从token获取邮箱
     */
    public static String getEmail(String token) {
        try {
            return JWT.decode(token).getClaim("email").asString();
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 从token获取用户名
     */
    public static String getUsername(String token) {
        try {
            return JWT.decode(token).getClaim("username").asString();
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 从token获取角色
     */
    public static String getRole(String token) {
        try {
            return JWT.decode(token).getClaim("role").asString();
        } catch (Exception ex) {
            return null;
        }
    }
}
