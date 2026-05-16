package com.quantpro.service;

import com.quantpro.config.QuantProProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/**
 * 交易所 API 明文加解密：AES-256-GCM，与历史 Python 服务格式兼容（nonce+密文 Base64）。
 */
@Service
@RequiredArgsConstructor
public class CryptoService {

    /** GCM 随机 nonce 长度（字节）。 */
    private static final int GCM_IV_LENGTH = 12;
    /** GCM 认证标签长度（位）。 */
    private static final int GCM_TAG_LENGTH = 128;

    /** 读取加密密钥配置。 */
    private final QuantProProperties properties;
    /** 生成随机 IV。 */
    private final SecureRandom random = new SecureRandom();

    /** 从配置构造 32 字节 AES 密钥。 */
    private byte[] aesKey() {
        byte[] raw = properties.getEncryptKey().getBytes(StandardCharsets.UTF_8);
        byte[] key = Arrays.copyOf(raw, 32);
        if (raw.length < 32) {
            Arrays.fill(key, raw.length, 32, (byte) 0);
        }
        return key;
    }

    /** 明文加密为 Base64 串（内含 nonce）。 */
    public String encrypt(String plaintext) {
        try {
            byte[] iv = new byte[GCM_IV_LENGTH];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(aesKey(), "AES"), spec);
            byte[] ct = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            byte[] out = new byte[iv.length + ct.length];
            System.arraycopy(iv, 0, out, 0, iv.length);
            System.arraycopy(ct, 0, out, iv.length, ct.length);
            return Base64.getEncoder().encodeToString(out);
        } catch (Exception e) {
            throw new IllegalStateException("encrypt failed", e);
        }
    }

    /** 将 {@link #encrypt(String)} 的结果解密回明文。 */
    public String decrypt(String ciphertextB64) {
        try {
            byte[] data = Base64.getDecoder().decode(ciphertextB64);
            byte[] iv = Arrays.copyOfRange(data, 0, GCM_IV_LENGTH);
            byte[] ct = Arrays.copyOfRange(data, GCM_IV_LENGTH, data.length);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(aesKey(), "AES"), spec);
            byte[] plain = cipher.doFinal(ct);
            return new String(plain, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("decrypt failed", e);
        }
    }

    /** 列表展示用掩码，保留前后若干字符。 */
    public static String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 8) {
            return "****";
        }
        return apiKey.substring(0, 4) + "****" + apiKey.substring(apiKey.length() - 4);
    }
}
