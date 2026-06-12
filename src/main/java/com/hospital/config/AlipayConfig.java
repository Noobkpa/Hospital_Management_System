package com.hospital.config;

public class AlipayConfig {
    public static final String DEFAULT_GATEWAY = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";

    private final String appId;
    private final String privateKey;
    private final String alipayPublicKey;
    private final String gatewayUrl;
    private final String returnUrl;
    private final String notifyUrl;

    private AlipayConfig(String appId, String privateKey, String alipayPublicKey,
                         String gatewayUrl, String returnUrl, String notifyUrl) {
        this.appId = appId;
        this.privateKey = privateKey;
        this.alipayPublicKey = alipayPublicKey;
        this.gatewayUrl = gatewayUrl;
        this.returnUrl = returnUrl;
        this.notifyUrl = notifyUrl;
    }

    public static AlipayConfig fromEnv() {
        return new AlipayConfig(
                env("ALIPAY_APP_ID"),
                env("ALIPAY_PRIVATE_KEY"),
                env("ALIPAY_PUBLIC_KEY"),
                defaultIfBlank(env("ALIPAY_GATEWAY_URL"), DEFAULT_GATEWAY),
                env("ALIPAY_RETURN_URL"),
                env("ALIPAY_NOTIFY_URL")
        );
    }

    public boolean isReady() {
        return !isBlank(appId) && !isBlank(privateKey) && !isBlank(alipayPublicKey)
                && !isBlank(returnUrl) && !isBlank(notifyUrl);
    }

    public String missingMessage() {
        return "支付宝沙箱环境变量未配置完整，请检查 ALIPAY_APP_ID、ALIPAY_PRIVATE_KEY、"
                + "ALIPAY_PUBLIC_KEY、ALIPAY_RETURN_URL、ALIPAY_NOTIFY_URL。";
    }

    public String getAppId() {
        return appId;
    }

    public String getPrivateKey() {
        return privateKey;
    }

    public String getAlipayPublicKey() {
        return alipayPublicKey;
    }

    public String getGatewayUrl() {
        return gatewayUrl;
    }

    public String getReturnUrl() {
        return returnUrl;
    }

    public String getNotifyUrl() {
        return notifyUrl;
    }

    private static String env(String key) {
        String value = System.getenv(key);
        return value == null ? "" : value.trim();
    }

    private static String defaultIfBlank(String value, String defaultValue) {
        return isBlank(value) ? defaultValue : value;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
