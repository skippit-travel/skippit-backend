package com.skippit.storage;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;

@Service
public class S3ObjectStorage {
    private final S3Client client;
    private final String bucket;
    private final String privateBucket;

    public S3ObjectStorage(S3Client client, StorageProperties properties) {
        this.client = client;
        this.bucket = properties.getBucket();
        this.privateBucket = properties.getPrivateBucket();
    }

    public void put(String key, byte[] content, String contentType) {
        client.putObject(r -> r.bucket(bucket).key(key).contentType(contentType), RequestBody.fromBytes(content));
    }

    public byte[] get(String key) {
        return client.getObjectAsBytes(r -> r.bucket(bucket).key(key)).asByteArray();
    }

    public void delete(String key) {
        client.deleteObject(r -> r.bucket(bucket).key(key));
    }

    public void putPrivate(String key, byte[] content, String contentType) {
        String target = privateBucket();
        client.putObject(r -> r.bucket(target).key(key).contentType(contentType), RequestBody.fromBytes(content));
    }

    public byte[] getPrivate(String key) {
        String target = privateBucket();
        return client.getObjectAsBytes(r -> r.bucket(target).key(key)).asByteArray();
    }

    public void deletePrivate(String key) {
        String target = privateBucket();
        client.deleteObject(r -> r.bucket(target).key(key));
    }

    private String privateBucket() {
        if (privateBucket == null || privateBucket.isBlank() || privateBucket.equals(bucket)) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Private storage is not configured");
        }
        return privateBucket;
    }
}
