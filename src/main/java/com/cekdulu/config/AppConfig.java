package com.cekdulu.config;

import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.RestClient;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.cekdulu.adapter.ai.AiResponseParser;
import com.cekdulu.adapter.ai.MockAiClient;
import com.cekdulu.adapter.ai.OpenAiCompatibleClient;
import com.cekdulu.adapter.ai.PemeriksaAi;
import com.cekdulu.adapter.ai.PromptBuilder;
import com.cekdulu.adapter.repository.SchemaInitializer;
import com.cekdulu.adapter.security.BcryptPasswordHasher;
import com.cekdulu.adapter.storage.FileProfilePhotoRepository;
import com.cekdulu.domain.PasswordHasher;
import com.cekdulu.domain.checker.PemeriksaFactory;
import com.cekdulu.domain.checker.PemeriksaPolaPesan;
import com.cekdulu.domain.checker.PemeriksaTautan;
import com.cekdulu.domain.checker.SkorRisikoBerbobot;
import com.cekdulu.domain.checker.SkorRisikoStrategy;
import com.cekdulu.domain.repository.IAiClient;
import com.cekdulu.domain.repository.IAiAnalyzer;
import com.cekdulu.domain.repository.IKartuEdukasiRepository;
import com.cekdulu.domain.repository.INotifikasiRepository;
import com.cekdulu.domain.repository.IPolaPenipuanRepository;
import com.cekdulu.domain.repository.IProfilePhotoRepository;
import com.cekdulu.domain.repository.IRelasiKeluargaRepository;
import com.cekdulu.domain.repository.IRiwayatRepository;
import com.cekdulu.domain.repository.IUserRepository;
import com.cekdulu.framework.auth.AuthSession;
import com.cekdulu.usecase.AuthUseCase;
import com.cekdulu.usecase.AdminUseCase;
import com.cekdulu.usecase.EdukasiUseCase;
import com.cekdulu.usecase.KeluargaUseCase;
import com.cekdulu.usecase.NotifikasiUseCase;
import com.cekdulu.usecase.PolaUseCase;
import com.cekdulu.usecase.PeriksaUseCase;
import com.cekdulu.usecase.ProfilUseCase;
import com.cekdulu.usecase.RiwayatUseCase;

/**
 * Merangkai semua bean secara manual (gaya proyek referensi).
 * Setiap use case baru didaftarkan di sini.
 */
@Configuration
public class AppConfig {

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper().findAndRegisterModules();
    }

    @Bean
    public PasswordHasher passwordHasher() {
        return new BcryptPasswordHasher();
    }

    @Bean(initMethod = "initialize")
    public SchemaInitializer schemaInitializer(
            JdbcTemplate jdbcTemplate,
            IUserRepository userRepository,
            PasswordHasher passwordHasher,
            @Value("${app.root-username}") String rootUsername,
            @Value("${app.root-password}") String rootPassword) {
        return new SchemaInitializer(jdbcTemplate, userRepository, passwordHasher,
                rootUsername, rootPassword);
    }

    @Bean
    public AuthSession authSession(IUserRepository userRepository) {
        return new AuthSession(userRepository);
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository userRepository, PasswordHasher passwordHasher) {
        return new AuthUseCase(userRepository, passwordHasher);
    }

    @Bean
    public AdminUseCase adminUseCase(
            IUserRepository userRepository,
            IRiwayatRepository riwayatRepository) {
        return new AdminUseCase(userRepository, riwayatRepository);
    }

    @Bean
    public IProfilePhotoRepository profilePhotoRepository(
            @Value("${app.profile-photo-directory:uploads/profile-photos}") String directory) {
        return new FileProfilePhotoRepository(Path.of(directory));
    }

    @Bean
    public WebMvcConfigurer profilePhotoResourceHandler(
            @Value("${app.profile-photo-directory:uploads/profile-photos}") String directory) {
        String location = Path.of(directory).toAbsolutePath().normalize().toUri().toString();
        String resourceLocation = location.endsWith("/") ? location : location + "/";
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                registry.addResourceHandler("/uploads/**").addResourceLocations(resourceLocation);
            }
        };
    }

    @Bean
    public ProfilUseCase profilUseCase(
            IUserRepository userRepository,
            IProfilePhotoRepository profilePhotoRepository,
            PasswordHasher passwordHasher) {
        return new ProfilUseCase(userRepository, profilePhotoRepository, passwordHasher);
    }

    @Bean
    @ConditionalOnProperty(name = "app.ai.provider", havingValue = "mock", matchIfMissing = true)
    public IAiClient mockAiClient(ObjectMapper objectMapper) {
        return new MockAiClient(objectMapper);
    }

    @Bean
    @ConditionalOnProperty(name = "app.ai.provider", havingValue = "openai")
    public IAiClient openAiCompatibleClient(
            RestClient.Builder builder,
            ObjectMapper objectMapper,
            @Value("${app.ai.api-key:}") String apiKey,
            @Value("${app.ai.endpoint}") String endpoint,
            @Value("${app.ai.model}") String model,
            @Value("${app.ai.timeout-seconds:15}") int timeoutSeconds) {
        return new OpenAiCompatibleClient(builder, endpoint, apiKey, model, timeoutSeconds, objectMapper);
    }

    @Bean
    public PromptBuilder promptBuilder() {
        return new PromptBuilder();
    }

    @Bean
    public AiResponseParser aiResponseParser(ObjectMapper objectMapper) {
        return new AiResponseParser(objectMapper);
    }

    @Bean
    public IAiAnalyzer pemeriksaAi(
            IAiClient aiClient, PromptBuilder promptBuilder, AiResponseParser responseParser) {
        return new PemeriksaAi(aiClient, promptBuilder, responseParser);
    }

    @Bean
    public PemeriksaFactory pemeriksaFactory(
            PemeriksaPolaPesan pesan,
            PemeriksaTautan tautan) {
        return new PemeriksaFactory(java.util.List.of(pesan, tautan));
    }

    @Bean
    public PemeriksaPolaPesan pemeriksaPolaPesan(IPolaPenipuanRepository polaRepository) {
        return new PemeriksaPolaPesan(polaRepository);
    }

    @Bean
    public PemeriksaTautan pemeriksaTautan() {
        return new PemeriksaTautan();
    }

    @Bean
    public SkorRisikoStrategy skorRisikoStrategy() { return new SkorRisikoBerbobot(); }

    @Bean
    public PeriksaUseCase periksaUseCase(
            PemeriksaFactory pemeriksaFactory,
            IAiAnalyzer pemeriksaAi,
            SkorRisikoStrategy skorStrategy,
            ApplicationEventPublisher eventPublisher,
            IRiwayatRepository riwayatRepository) {
        return new PeriksaUseCase(
                pemeriksaFactory, pemeriksaAi, skorStrategy, eventPublisher, riwayatRepository);
    }

    @Bean
    public PolaUseCase polaUseCase(
            IPolaPenipuanRepository polaRepository, IUserRepository userRepository) {
        return new PolaUseCase(polaRepository, userRepository);
    }

    @Bean
    public RiwayatUseCase riwayatUseCase(IRiwayatRepository riwayatRepository) {
        return new RiwayatUseCase(riwayatRepository);
    }

    @Bean
    public EdukasiUseCase edukasiUseCase(IKartuEdukasiRepository kartuRepository) {
        return new EdukasiUseCase(kartuRepository);
    }

    @Bean
    public KeluargaUseCase keluargaUseCase(
            IRelasiKeluargaRepository relasiRepository,
            IUserRepository userRepository,
            INotifikasiRepository notifikasiRepository) {
        return new KeluargaUseCase(relasiRepository, userRepository, notifikasiRepository);
    }

    @Bean
    public NotifikasiUseCase notifikasiUseCase(INotifikasiRepository notifikasiRepository) {
        return new NotifikasiUseCase(notifikasiRepository);
    }
}
