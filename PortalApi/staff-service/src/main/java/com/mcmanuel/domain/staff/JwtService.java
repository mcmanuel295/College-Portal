package com.mcmanuel.domain.staff;

<<<<<<< HEAD
=======
import com.mcmanuel.enums.Role;
>>>>>>> b7bc713b220e64ff7364ce93602269a728dc7eeb
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

<<<<<<< HEAD
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
=======
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
>>>>>>> b7bc713b220e64ff7364ce93602269a728dc7eeb
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.function.Function;

@Service
public class JwtService {
    @Value("${jwt_secret}")
    private String secretKeyString ;

    @Value("${TOKEN_EXPIRATION}")
    private long TOKEN_EXPIRATION;

<<<<<<< HEAD
    public JwtService() throws NoSuchAlgorithmException {}


    public SecretKey key(){
        return Keys.hmacShaKeyFor(secretKeyString.getBytes(StandardCharsets.UTF_8));
=======
    public JwtService() throws NoSuchAlgorithmException {
//        KeyGenerator keyGen = KeyGenerator.getInstance("Hmac SHA256");
//        SecretKey secretKey =keyGen.generateKey();
//        secretKeyString = Base64.getEncoder().encodeToString(secretKey.getEncoded());

    }

    public SecretKey key(){
        return new SecretKeySpec(Base64.getDecoder().decode( secretKeyString.getBytes()),"HmacSHA 256");
>>>>>>> b7bc713b220e64ff7364ce93602269a728dc7eeb
    }

    public String generateToken(String username, List<String> roles){
        Map<String,Object> claims = new HashMap<>();
        claims.put("roles", roles);
        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()+TOKEN_EXPIRATION))
                .signWith(key())
                .compact();
    }


    private Claims extractClaims(String token){

        return Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();

    }

    private  <T> T extractClaim(String token,Function<Claims,T> claimResolver){
       return claimResolver.apply(extractClaims(token));
    }


    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }


    public boolean verify(UserDetails userDetails, String token) {
        return userDetails.getUsername().equals(extractUsername(token)) && extractExpirationDate(token).after(new Date());
    }

    private Date extractExpirationDate(String token){
        return extractClaim(token,Claims::getExpiration);
    }
}
