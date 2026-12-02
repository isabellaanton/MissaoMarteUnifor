package br.unifor.missaomarte.servidor.seguranca;

import br.unifor.missaomarte.servidor.usuario.Usuario;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    private static final Logger LOG = LoggerFactory.getLogger(TokenService.class);
    private final JwtEncoder encoder;
    private final JwtDecoder decoder;
    private final Duration duracao;

    public TokenService(@Value("${missaomarte.jwt-segredo:}") String segredo,
                        @Value("${missaomarte.jwt-duracao:PT2H}") Duration duracao) {
        byte[] bytes;
        if (segredo == null || segredo.isBlank()) {
            bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
            LOG.warn("MISSAOMARTE_JWT_SEGREDO não definido; tokens serão invalidados quando o servidor reiniciar.");
        } else {
            bytes = segredo.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            if (bytes.length < 32) throw new IllegalStateException("MISSAOMARTE_JWT_SEGREDO deve ter pelo menos 32 bytes UTF-8.");
        }
        SecretKey key = new SecretKeySpec(bytes, "HmacSHA256");
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        this.decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        this.duracao = duracao;
    }

    public String emitir(Usuario usuario) {
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("missao-marte")
                .subject(usuario.getId().toString())
                .issuedAt(agora)
                .expiresAt(agora.plus(duracao))
                .build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }

    public JwtDecoder decoder() { return decoder; }
    public long expiraEmSegundos() { return duracao.toSeconds(); }
}
