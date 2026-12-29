package com.example.bank_service.Service;

import com.example.bank_service.DTO.request.AuthenticationRequest;
import com.example.bank_service.DTO.request.IntrospectRequest;
import com.example.bank_service.DTO.request.RefreshRequest;
import com.example.bank_service.DTO.response.AuthenticationResponse;
import com.example.bank_service.DTO.response.IntrospectResponse;
import com.example.bank_service.Entity.InvalidatedToken;
import com.example.bank_service.Entity.User;
import com.example.bank_service.Exception.AppException;
import com.example.bank_service.Exception.ErrorCode;
import com.example.bank_service.Repository.InvalidatedTokenRepository;
import com.example.bank_service.Repository.UserRepository;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationService {
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    InvalidatedTokenRepository invalidatedTokenRepository;
    JwtDecoder jwtDecoder;

    @NonFinal
    @Value("${jwt.signerKey}")
    protected String signerKey;

    @NonFinal
    @Value("${jwt.valid-duration}")
    protected long validDuration;

    @NonFinal
    @Value("${jwt.refreshable-duration}")
    protected long refreshDuration;

    public IntrospectResponse introspect(IntrospectRequest request) {
        boolean isValid = true;
        try {
            jwtDecoder.decode(request.token());
        } catch (Exception e) {
            isValid = false;
        }
        return IntrospectResponse.builder().valid(isValid).build();
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        User user = userRepository
                .findByUserName(request.userName())
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
        boolean authenticated = passwordEncoder.matches(request.password(), user.getPassword());
        if (!authenticated) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        var token = genToken(user);
        return AuthenticationResponse.builder().token(token).authenticated(true).build();
    }

    private String genToken(User user) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUserName())
                .issuer("bank_service")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(validDuration, ChronoUnit.SECONDS).toEpochMilli()))
                .claim("scope", buildScope(user))
                .jwtID(UUID.randomUUID().toString())
                .build();
        Payload payload = new Payload(jwtClaimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(header, payload);
        try {
            jwsObject.sign(new MACSigner(signerKey.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Failed to generate token", e);
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
    }

    private String buildScope(User user) {
        StringJoiner stringJoiner = new StringJoiner(" ");
        if (!CollectionUtils.isEmpty(user.getRoles())) {
            user.getRoles().forEach(role -> {
                stringJoiner.add("ROLE_" + role.getName());

                if (!CollectionUtils.isEmpty(role.getPermissions())) {
                    role.getPermissions().forEach(permissions -> stringJoiner.add(permissions.getName()));
                }
            });
        }
        return stringJoiner.toString();
    }

    public void logout(Jwt jwt) {
        var invalidToken = InvalidatedToken.builder()
                .id(jwt.getId())
                .expiryTime(jwt.getIssuedAt().plus(refreshDuration, ChronoUnit.SECONDS))
                .build();
        invalidatedTokenRepository.save(invalidToken);
    }

    public AuthenticationResponse refreshToken(RefreshRequest refreshRequest) throws ParseException, JOSEException {
        SignedJWT signedJWT = SignedJWT.parse(refreshRequest.token());
        var claims = signedJWT.getJWTClaimsSet();
        var refreshExpiry = claims.getIssueTime().toInstant().plus(refreshDuration, ChronoUnit.SECONDS);
        if (!signedJWT.verify(new MACVerifier(signerKey.getBytes()))
                || refreshExpiry.isBefore(Instant.now())
                || invalidatedTokenRepository.existsById(claims.getJWTID())) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        var invalidToken = new InvalidatedToken(claims.getJWTID(), refreshExpiry);
        invalidatedTokenRepository.save(invalidToken);
        var user = userRepository
                .findByUserName(claims.getSubject())
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
        return AuthenticationResponse.builder()
                .token(genToken(user))
                .authenticated(true)
                .build();
    }
}
