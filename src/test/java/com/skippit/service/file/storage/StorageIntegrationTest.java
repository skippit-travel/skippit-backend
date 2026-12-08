package com.skippit.service.file.storage;

import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.model.settings.CompanyDetails;
import com.skippit.security.model.AuthUser;
import com.skippit.security.model.jwt.TokenProvider;
import com.skippit.security.service.CustomUserDetailsService;
import com.skippit.service.file.UploadFacade;
import com.skippit.service.settings.CompanyDetailsService;
import com.skippit.repository.file.SkippitFileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.LinkedMultiValueMap;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import com.fasterxml.jackson.databind.JsonNode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@EnabledIfEnvironmentVariable(named = "SKIPPIT_STORAGE_TESTS", matches = "true")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.profiles.active=storage-test",
        "spring.datasource.url=${TEST_DATABASE_URL:jdbc:postgresql://127.0.0.1:55433/skippit}",
        "spring.datasource.username=skippit", "spring.datasource.password=phase3-test",
        "skippit.storage.endpoint=${TEST_STORAGE_ENDPOINT:http://127.0.0.1:19000}",
        "skippit.storage.public-url=${TEST_STORAGE_ENDPOINT:http://127.0.0.1:19000}/phase3",
        "skippit.storage.bucket=phase3", "skippit.storage.access-key=phase3test",
        "skippit.storage.secret-key=phase3-test-secret", "skippit.storage.path-style=true",
        "skippit.security.authentication.jwt.base64-secret=cGhhc2UtdGhyZWUtc3RvcmFnZS10ZXN0LW9ubHktbm90LWEtcmVhbC1zZWNyZXQtMDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "skippit.security.provider.facebook.app-id=test", "skippit.security.provider.google.consumer-id=test",
        "skippit.security.provider.facebook.app-secret=test", "skippit.security.provider.google.consumer-secret=test",
        "skippit.security.provider.twitter.consumer-secret=test"
})
class StorageIntegrationTest {
    @Autowired UploadFacade uploads;
    @Autowired SkippitFileRepository files;
    @Autowired CompanyDetailsService companies;
    @Autowired JdbcTemplate jdbc;
    @Autowired TransactionTemplate transaction;
    @Autowired StorageDeletionService deletions;
    @Autowired StorageDeletionDrain drain;
    @Autowired StorageProperties properties;
    @Autowired S3Client client;
    @Autowired TestRestTemplate rest;
    @Autowired TokenProvider tokens;
    @SpyBean S3ObjectStorage storage;
    @SpyBean MediaProcessor processor;
    @Autowired javax.sql.DataSource dataSource;
    @MockBean CustomUserDetailsService users;

    @BeforeEach
    void setup() {
        reset(storage, processor);
        try {
            client.headBucket(r -> r.bucket("phase3"));
        } catch (software.amazon.awssdk.services.s3.model.NoSuchBucketException exception) {
            client.createBucket(r -> r.bucket("phase3"));
        }
        client.putBucketPolicy(r -> r.bucket("phase3").policy("{\"Version\":\"2012-10-17\",\"Statement\":[{\"Effect\":\"Allow\",\"Principal\":\"*\",\"Action\":[\"s3:GetObject\"],\"Resource\":[\"arn:aws:s3:::phase3/*\"]}]}"));
        jdbc.update("insert into skp_user_details(id, status) values (-301, 'ACTIVE') on conflict do nothing");
        jdbc.update("insert into skp_user(id, user_details_fk, email, status) values (-301, -301, 'phase3@example.test', 'ACTIVE') on conflict do nothing");
        jdbc.update("insert into skp_product(id, user_fk, discriminator, status) values (-301, -301, 'SKIPPER', 'ACTIVE') on conflict do nothing");
        jdbc.update("insert into skp_crew(id) values (-301) on conflict do nothing");
        when(users.loadUserByUsername(anyString())).thenReturn(authUser());
    }

    private AuthUser authUser() {
        return new AuthUser(-301L, "phase3@example.test", "test", List.of(new SimpleGrantedAuthority("ADMIN_AUTHORITY")));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "TEST_STORAGE_RESTART", matches = "true")
    void persistedMediaSurvivesBackendRestart() throws Exception {
        var persisted = files.findAll();
        assertThat(persisted).isNotEmpty();
        for (var file : persisted) {
            for (String key : MediaKeys.keys(file.getFilename(), file.getContentType())) {
                var response = HttpClient.newHttpClient().send(
                        HttpRequest.newBuilder(URI.create(properties.getPublicUrl() + "/" + key)).build(),
                        HttpResponse.BodyHandlers.ofByteArray());
                assertThat(response.statusCode()).isEqualTo(200);
                assertThat(response.body()).isEqualTo(storage.get(key));
            }
        }
    }

    @Test
    void realHttpUploadsEveryCategoryAndAnonymousDownloadsAllSizes() throws Exception {
        for (UploadType type : UploadType.values()) {
            byte[] bytes = type == UploadType.CV ? "%PDF-1.4\nphase3".getBytes() : MediaProcessorTest.image("png");
            var body = new LinkedMultiValueMap<String, Object>();
            var partHeaders = new HttpHeaders();
            partHeaders.setContentType(type == UploadType.CV ? MediaType.APPLICATION_PDF : MediaType.IMAGE_PNG);
            body.add("file", new HttpEntity<>(new ByteArrayResource(bytes) {
                @Override public String getFilename() { return type == UploadType.CV ? "cv.pdf" : "photo.png"; }
            }, partHeaders));
            body.add("uploadType", type.name());
            body.add("owner", "-301");
            var headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.setBearerAuth(tokens.createToken(new UsernamePasswordAuthenticationToken(authUser(), "", authUser().getAuthorities()), false));
            var response = rest.postForEntity("/api/media", new HttpEntity<>(body, headers), JsonNode.class);
            assertThat(response.getStatusCode()).as(response.toString()).isEqualTo(HttpStatus.CREATED);
            JsonNode dto = response.getBody();
            assertThat(dto).isNotNull();
            for (String field : type == UploadType.CV ? List.of("url") : List.of("original", "thumbnail", "small", "medium", "large")) {
                var download = HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(dto.get(field).asText())).build(), HttpResponse.BodyHandlers.ofByteArray());
                assertThat(download.statusCode()).isEqualTo(200);
                assertThat(download.body()).isNotEmpty();
            }
            if (type == UploadType.IDENTITY_CARD) {
                assertThat(files.findById(dto.get("id").asLong()).orElseThrow().getStatus().name()).isEqualTo("HIDDEN");
            }
            var file = files.findById(dto.get("id").asLong()).orElseThrow();
            Path root = Path.of(".plans/scratch/media-snapshot");
            String originalKey = MediaKeys.key(file.getFilename(), file.getContentType(), SkippitFile.SIZE.ORIGINAL);
            Files.createDirectories(root.resolve(originalKey).getParent());
            Files.write(root.resolve(originalKey), storage.get(originalKey));
            Files.writeString(Path.of(".plans/scratch/" + type.name().toLowerCase() + "-dto.json"), dto.toString());
        }
    }

    @Test
    void failedReplacementRollsBackRowAndPreservesPreviousPhoto() throws Exception {
        var previous = uploads.upload(-301L, UploadType.USER, new MockMultipartFile("file", "photo.jpg", "image/jpeg", MediaProcessorTest.image("jpg")), null);
        long count = files.count();
        var beforeKeys = client.listObjectsV2(r -> r.bucket("phase3")).contents().stream()
                .map(software.amazon.awssdk.services.s3.model.S3Object::key).sorted().toList();
        doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            if (key.contains("--320")) throw new IllegalStateException("Simulated unavailable storage");
            return invocation.callRealMethod();
        }).when(storage).put(anyString(), any(), anyString());
        assertThatThrownBy(() -> uploads.upload(-301L, UploadType.USER,
                new MockMultipartFile("file", "photo.jpg", "image/jpeg", MediaProcessorTest.image("jpg")), null))
                .hasMessageContaining("Simulated unavailable storage");
        assertThat(files.count()).isEqualTo(count);
        assertThat(client.listObjectsV2(r -> r.bucket("phase3")).contents().stream()
                .map(software.amazon.awssdk.services.s3.model.S3Object::key).sorted().toList()).isEqualTo(beforeKeys);
        assertThat(files.existsById(previous.getId())).isTrue();
        assertThat(storage.get(MediaKeys.key(previous.getFilename(), previous.getContentType(), SkippitFile.SIZE.ORIGINAL))).isNotEmpty();
        assertThat(jdbc.queryForObject("select count(*) from skp_storage_deletion where filename = ?", Integer.class, previous.getFilename())).isZero();
    }

    @Test
    void logoDeleteEndpointClearsReferenceAndDeletesObjects() throws Exception {
        var file = uploads.upload(-301L, UploadType.COMPANY_LOGO,
                new MockMultipartFile("file", "photo.jpg", "image/jpeg", MediaProcessorTest.image("jpg")), null);
        var company = companies.save(CompanyDetails.builder().logo(file).build());
        jdbc.update("update skp_company_details set user_fk = -301 where id = ?", company.getId());
        var headers = new HttpHeaders();
        headers.setBearerAuth(tokens.createToken(new UsernamePasswordAuthenticationToken(authUser(), "", authUser().getAuthorities()), false));
        var response = rest.exchange("/api/companies/" + company.getId() + "/logo", HttpMethod.DELETE,
                new HttpEntity<>(headers), String.class);
        assertThat(response.getStatusCode()).as(response.toString()).isEqualTo(HttpStatus.OK);
        assertThat(companies.findById(company.getId()).orElseThrow().getLogo()).isNull();
        assertThat(files.existsById(file.getId())).isFalse();
        for (String key : MediaKeys.keys(file.getFilename(), file.getContentType())) {
            assertThatThrownBy(() -> storage.get(key)).isInstanceOf(NoSuchKeyException.class);
        }
        companies.hardDelete(company.getId());
    }

    @Test
    void processingAndStorageWritesDoNotHoldDatabaseTransactions() throws Exception {
        doAnswer(invocation -> {
            assertThat(org.springframework.transaction.support.TransactionSynchronizationManager.isActualTransactionActive()).isFalse();
            assertThat(org.springframework.transaction.support.TransactionSynchronizationManager.hasResource(dataSource)).isFalse();
            return invocation.callRealMethod();
        }).when(processor).prepare(any(), any(), any());
        doAnswer(invocation -> {
            assertThat(org.springframework.transaction.support.TransactionSynchronizationManager.isActualTransactionActive()).isFalse();
            assertThat(org.springframework.transaction.support.TransactionSynchronizationManager.hasResource(dataSource)).isFalse();
            return invocation.callRealMethod();
        }).when(storage).put(anyString(), any(), anyString());
        var file = uploads.upload(-301L, UploadType.GALLERY,
                new MockMultipartFile("file", "photo.jpg", "image/jpeg", MediaProcessorTest.image("jpg")), null);
        verify(processor).prepare(any(), any(), any());
        verify(storage, times(5)).put(anyString(), any(), anyString());
        uploads.delete(authUser(), file.getId());
    }

    @Test
    void databaseFailurePreservesPreviousPhotoAndRemovesNewObjects() throws Exception {
        var previous = uploads.upload(-301L, UploadType.USER,
                new MockMultipartFile("file", "photo.jpg", "image/jpeg", MediaProcessorTest.image("jpg")), null);
        long count = files.count();
        var keys = client.listObjectsV2(r -> r.bucket("phase3")).contents().stream()
                .map(software.amazon.awssdk.services.s3.model.S3Object::key).sorted().toList();
        assertThatThrownBy(() -> uploads.upload(-301L, UploadType.USER,
                new MockMultipartFile("file", "x".repeat(300) + ".jpg", "image/jpeg", MediaProcessorTest.image("jpg")), null))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
        assertThat(files.count()).isEqualTo(count);
        assertThat(files.existsById(previous.getId())).isTrue();
        assertThat(client.listObjectsV2(r -> r.bucket("phase3")).contents().stream()
                .map(software.amazon.awssdk.services.s3.model.S3Object::key).sorted().toList()).isEqualTo(keys);
    }

    @Test
    void drainCommitsEachFileAndContinuesPastBadRows() throws Exception {
        for (String filename : List.of("aaa-drain", "ccc-drain")) {
            storage.put(MediaKeys.key(filename, SkippitFile.ContentType.PDF, SkippitFile.SIZE.ORIGINAL), new byte[]{1}, "application/pdf");
            jdbc.update("insert into skp_storage_deletion(filename, content_type) values (?, 'PDF')", filename);
        }
        jdbc.update("insert into skp_storage_deletion(filename, content_type) values ('bbb-bad', 'INVALID')");
        try {
            assertThatThrownBy(() -> drain.drain())
                    .isInstanceOf(IllegalStateException.class).hasMessageContaining("1 failed files");
            for (String filename : List.of("aaa-drain", "ccc-drain")) {
                assertThat(jdbc.queryForObject("select count(*) from skp_storage_deletion where filename = ?", Integer.class, filename)).isZero();
                assertThatThrownBy(() -> storage.get(MediaKeys.key(filename, SkippitFile.ContentType.PDF, SkippitFile.SIZE.ORIGINAL)))
                        .isInstanceOf(NoSuchKeyException.class);
            }
            assertThat(jdbc.queryForObject("select count(*) from skp_storage_deletion where filename = 'bbb-bad'", Integer.class)).isEqualTo(1);
        } finally {
            jdbc.update("delete from skp_storage_deletion where filename = 'bbb-bad'");
        }
    }

    @Test
    void cascadeDeletionIsCommittedBeforeObjectCleanupAndFailuresCanBeRetried() throws Exception {
        var file = uploads.upload(-301L, UploadType.COMPANY_LOGO,
                new MockMultipartFile("file", "photo.jpg", "image/jpeg", MediaProcessorTest.image("jpg")), null);
        var company = companies.save(CompanyDetails.builder().logo(file).build());
        doThrow(new IllegalStateException("Simulated deletion outage")).when(storage).delete(anyString());
        companies.hardDelete(company.getId());
        assertThat(files.existsById(file.getId())).isFalse();
        assertThat(jdbc.queryForObject("select count(*) from skp_storage_deletion where filename = ?", Integer.class, file.getFilename())).isEqualTo(1);
        reset(storage);
        deletions.deletePending(file.getFilename());
        for (String key : MediaKeys.keys(file.getFilename(), file.getContentType())) {
            assertThatThrownBy(() -> storage.get(key)).isInstanceOf(NoSuchKeyException.class);
        }
        assertThat(jdbc.queryForObject("select count(*) from skp_storage_deletion where filename = ?", Integer.class, file.getFilename())).isZero();
    }

    @Test
    void rolledBackDeletionKeepsObjectsAndOwnerChecksStillApply() throws Exception {
        var file = uploads.upload(-301L, UploadType.GALLERY,
                new MockMultipartFile("file", "photo.jpg", "image/jpeg", MediaProcessorTest.image("jpg")), null);
        uploads.delete(new AuthUser(-999L, "other", "", List.of()), file.getId());
        assertThat(files.existsById(file.getId())).isTrue();
        transaction.executeWithoutResult(status -> {
            files.deleteById(file.getId());
            files.flush();
            status.setRollbackOnly();
        });
        assertThat(files.existsById(file.getId())).isTrue();
        assertThat(storage.get(MediaKeys.key(file.getFilename(), file.getContentType(), SkippitFile.SIZE.ORIGINAL))).isNotEmpty();
        uploads.delete(authUser(), file.getId());
        assertThat(files.existsById(file.getId())).isFalse();
        for (String key : MediaKeys.keys(file.getFilename(), file.getContentType())) {
            assertThatThrownBy(() -> storage.get(key)).isInstanceOf(NoSuchKeyException.class);
        }
    }
}
