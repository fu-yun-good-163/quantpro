package com.quantpro.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 业务自定义配置，前缀 {@code quantpro.*}，对应 {@code application.yml} / 环境变量。
 */
@Data
@ConfigurationProperties(prefix = "quantpro")
public class QuantProProperties {

    /** JWT 相关子配置。 */
    private Jwt jwt = new Jwt();
    /** API Key 落库 AES 密钥：取 UTF-8 前 32 字节，不足补 0（与历史 Python 行为一致）。 */
    private String encryptKey = "CHANGE_ME_32_BYTES_STRING_______";
    /** 运行环境标识，可用于日志或特性开关。 */
    private String env = "development";

    /** JWT 签发参数：密钥、算法名、过期分钟数。 */
    @Data
    public static class Jwt {
        /** HMAC 签名用密钥原文，内部会 SHA-256 派生。 */
        private String secret = "CHANGE_ME";
        /** 算法标识，当前实现固定 HS256。 */
        private String algorithm = "HS256";
        /** Access Token 有效时长（分钟）。 */
        private long expireMinutes = 10080;
    }
}
