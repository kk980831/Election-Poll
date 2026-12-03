package com.electionpoll.vote.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.kms.KmsClient;
import software.amazon.awssdk.services.kms.model.DecryptRequest;
import software.amazon.awssdk.services.kms.model.GenerateDataKeyRequest;
import software.amazon.awssdk.services.kms.model.GenerateDataKeyResponse;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * Envelope encryption for ballots: each vote gets its own fresh AES-256 data
 * key (via KMS GenerateDataKey), which encrypts the actual choice with
 * AES-256-GCM. Only the *wrapped* (KMS-encrypted) data key is stored
 * alongside the ciphertext — the plaintext data key never touches disk.
 * Decrypting a single ballot later (e.g. for a court-ordered recount)
 * requires a call back to KMS, which is itself logged in CloudTrail —
 * so any decryption is independently auditable.
 */
@Service
public class BallotEncryptionService {

    private static final String KMS_KEY_ID_PROP = "${security.kms-key-id}";
    private static final int GCM_TAG_LENGTH_BITS = 128;
    private final KmsClient kmsClient;
    private final String kmsKeyId;
    private final SecureRandom secureRandom = new SecureRandom();

    public BallotEncryptionService(KmsClient kmsClient, @Value(KMS_KEY_ID_PROP) String kmsKeyId) {
        this.kmsClient = kmsClient;
        this.kmsKeyId = kmsKeyId;
    }

    public record EncryptedBallot(byte[] ciphertext, byte[] wrappedDataKey, byte[] nonce) {}

    public EncryptedBallot encrypt(String plaintextChoice) {
        try {
            GenerateDataKeyResponse dataKeyResponse = kmsClient.generateDataKey(GenerateDataKeyRequest.builder()
                .keyId(kmsKeyId)
                .keySpec("AES_256")
                .build());

            byte[] plainDataKey = dataKeyResponse.plaintext().asByteArray();
            byte[] wrappedDataKey = dataKeyResponse.ciphertextBlob().asByteArray();

            byte[] nonce = new byte[12];
            secureRandom.nextBytes(nonce);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE,
                new SecretKeySpec(plainDataKey, "AES"),
                new GCMParameterSpec(GCM_TAG_LENGTH_BITS, nonce));

            byte[] ciphertext = cipher.doFinal(plaintextChoice.getBytes(StandardCharsets.UTF_8));

            java.util.Arrays.fill(plainDataKey, (byte) 0); // zero the key material once used

            return new EncryptedBallot(ciphertext, wrappedDataKey, nonce);
        } catch (Exception e) {
            throw new IllegalStateException("Ballot encryption failed", e);
        }
    }

    /** Used only by an authorized tallying/recount job — not exposed over the public API. */
    public String decrypt(byte[] ciphertext, byte[] wrappedDataKey, byte[] nonce) {
        try {
            byte[] plainDataKey = kmsClient.decrypt(DecryptRequest.builder()
                .keyId(kmsKeyId)
                .ciphertextBlob(SdkBytes.fromByteArray(wrappedDataKey))
                .build()).plaintext().asByteArray();

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE,
                new SecretKeySpec(plainDataKey, "AES"),
                new GCMParameterSpec(GCM_TAG_LENGTH_BITS, nonce));

            byte[] plaintext = cipher.doFinal(ciphertext);
            java.util.Arrays.fill(plainDataKey, (byte) 0);
            return new String(plaintext, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Ballot decryption failed", e);
        }
    }
}
