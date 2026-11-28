package com.raju.learning.config;

import static org.springframework.security.core.authority.FactorGrantedAuthority.OTT_AUTHORITY;
import static org.springframework.security.core.authority.FactorGrantedAuthority.PASSWORD_AUTHORITY;

import java.io.IOException;
import java.time.Duration;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.extern.slf4j.Slf4j;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.authentication.ott.JdbcOneTimeTokenService;
import org.springframework.security.authentication.ott.OneTimeToken;
import org.springframework.security.authentication.ott.OneTimeTokenService;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.authorization.AuthorizationManagerFactories;
import org.springframework.security.authorization.RequiredFactor;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authorization.EnableMultiFactorAuthentication;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.ott.DefaultGenerateOneTimeTokenRequestResolver;
import org.springframework.security.web.authentication.ott.GenerateOneTimeTokenRequestResolver;
import org.springframework.security.web.authentication.ott.OneTimeTokenGenerationSuccessHandler;

import com.raju.learning.model.AppUser;
import com.raju.learning.repository.AppUserRepository;

// @formatter:off

@Configuration(proxyBeanMethods = false)
@EnableMultiFactorAuthentication(authorities = {PASSWORD_AUTHORITY, OTT_AUTHORITY})
@Slf4j
class SecurityDefaultsConfig {

  @Bean
  SecurityFilterChain app(HttpSecurity http,
      AuthorizationManager<Object> passwordIn1m,
      GenerateOneTimeTokenRequestResolver ottRequestResolver,
      ObjectProvider<Customizer<HttpSecurity>> customizers) {
    log.debug("Creating SecurityFilterChain for handling requests!!");
    http.authorizeHttpRequests((authz) -> authz
            .requestMatchers(PathRequest.toH2Console()).permitAll()
            .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
            .requestMatchers("/css/**").permitAll()
            .requestMatchers("/profile").access(passwordIn1m))
        .csrf((csrf) -> csrf.ignoringRequestMatchers(PathRequest.toH2Console()))
        .headers((headers) -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
        .formLogin(Customizer.withDefaults())
        .oneTimeTokenLogin((ott) -> ott.generateRequestResolver(ottRequestResolver));

    // 1. Apply customizers FIRST so their requestMatchers are registered before anyRequest()
    customizers.orderedStream().forEach((customizer) -> customizer.customize(http));

    // 2. Register anyRequest().authenticated() LAST
    http.authorizeHttpRequests((authz) -> authz.anyRequest().authenticated());

    return http.build();
  }

  @Bean
  AuthorizationManager<Object> passwordIn1m() {
    log.debug("Creating AuthorizationManager for handling password for 1 minute!!");
    return AuthorizationManagerFactories.multiFactor()
        .requireFactor((f) -> f.passwordAuthority().validDuration(Duration.ofMinutes(1)))
        .requireFactor(RequiredFactor.Builder::ottAuthority)
        .build()
        .authenticated();
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    log.debug("Creating PasswordEncoder for handling password encoding!!");
    // return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    return new BCryptPasswordEncoder();
  }

  @Bean
  CommandLineRunner seedDefaultUser(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
    log.debug("Seeding some sample data!!");
    return (_) -> {
      if (userRepository.findByUsername("user").isEmpty()) {
        userRepository.save(AppUser.builder()
            .username("user")
            .password(passwordEncoder.encode("password"))
            .authorities("app")
            .enabled(true)
            .build());
        log.info("Seeded default user 'user' into H2 database.");
      }
    };
  }

  @Bean
  GenerateOneTimeTokenRequestResolver ottRequestResolver(@Value("${app.security.ott.expires-in:2m}") Duration expiresIn) {
    log.debug("Creating GenerateOneTimeTokenRequestResolver for handling one time token for time: {}!!", expiresIn);
    DefaultGenerateOneTimeTokenRequestResolver resolver = new DefaultGenerateOneTimeTokenRequestResolver();
    resolver.setExpiresIn(expiresIn);
    return resolver;
  }

  @Bean
  OneTimeTokenService oneTimeTokenService(JdbcOperations jdbcOperations) {
    JdbcOneTimeTokenService service = new JdbcOneTimeTokenService(jdbcOperations);
    service.setCleanupCron("0 */5 * * * *"); // Purge expired tokens every 5 minutes
    return service;
  }

  @Bean
  OneTimeTokenGenerationSuccessHandler ottSuccessHandler() {
    return new LoggingOneTimeTokenGenerationSuccessHandler();
  }

  static final class LoggingOneTimeTokenGenerationSuccessHandler implements OneTimeTokenGenerationSuccessHandler {

    private static final String TOKEN_TEMPLATE = """
        \n********************************************************
        
        Use this one-time token: %s
        
        ********************************************************""";

    @Override
    public void handle(@NonNull HttpServletRequest request, HttpServletResponse response, OneTimeToken oneTimeToken) throws IOException {
      log.info("{}", String.format(TOKEN_TEMPLATE, oneTimeToken.getTokenValue()));
      response.sendRedirect("/login/ott");
    }

  }

}

//@formatter:on
