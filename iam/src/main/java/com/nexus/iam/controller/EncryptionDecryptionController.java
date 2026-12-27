package com.nexus.iam.controller;

import com.nexus.iam.annotation.LogActivity;
import com.nexus.iam.service.interfaces.EncryptionDecryptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/iam/encryption-decryption")
@RequiredArgsConstructor
public class EncryptionDecryptionController {

    private final EncryptionDecryptionService encryptionDecryptionService;

    @LogActivity("Encrypt")
    @PostMapping("/encrypt")
    public ResponseEntity<?> encrypt(@RequestBody String payload) {
        return encryptionDecryptionService.encrypt(payload);
    }

    @LogActivity("Decrypt")
    @PostMapping("/decrypt")
    public ResponseEntity<?> decrypt(@RequestBody String payload) {
        return encryptionDecryptionService.decrypt(payload);
    }
}
