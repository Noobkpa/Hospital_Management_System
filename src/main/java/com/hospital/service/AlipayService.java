package com.hospital.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.hospital.config.AlipayConfig;
import com.hospital.entity.PaymentOrder;

import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

public class AlipayService {
    private static final String FORMAT = "json";
    private static final String CHARSET = "UTF-8";
    private static final String SIGN_TYPE = "RSA2";
    private static final String PRODUCT_CODE = "FAST_INSTANT_TRADE_PAY";

    private final AlipayConfig config;

    public AlipayService() {
        this(AlipayConfig.fromEnv());
    }

    public AlipayService(AlipayConfig config) {
        this.config = config;
    }

    public boolean isReady() {
        return config.isReady();
    }

    public String missingMessage() {
        return config.missingMessage();
    }

    public String buildPagePayForm(PaymentOrder order, String subject) {
        ensureReady();
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setReturnUrl(config.getReturnUrl());
        request.setNotifyUrl(config.getNotifyUrl());
        request.setBizContent("{"
                + "\"out_trade_no\":\"" + escapeJson(order.getOutTradeNo()) + "\","
                + "\"product_code\":\"" + PRODUCT_CODE + "\","
                + "\"total_amount\":\"" + order.getTotalAmount().setScale(2, RoundingMode.HALF_UP).toPlainString() + "\","
                + "\"subject\":\"" + escapeJson(subject) + "\""
                + "}");
        try {
            return client().pageExecute(request).getBody();
        } catch (AlipayApiException e) {
            throw new RuntimeException("生成支付宝支付表单失败", e);
        }
    }

    public boolean verify(Map<String, String[]> parameterMap) {
        ensureReady();
        Map<String, String> params = new HashMap<>();
        parameterMap.forEach((key, values) -> {
            if (values != null && values.length > 0) {
                params.put(key, values[0]);
            }
        });
        try {
            return AlipaySignature.rsaCheckV1(params, config.getAlipayPublicKey(), CHARSET, SIGN_TYPE);
        } catch (AlipayApiException e) {
            throw new RuntimeException("支付宝回调验签失败", e);
        }
    }

    private AlipayClient client() {
        return new DefaultAlipayClient(
                config.getGatewayUrl(),
                config.getAppId(),
                config.getPrivateKey(),
                FORMAT,
                CHARSET,
                config.getAlipayPublicKey(),
                SIGN_TYPE
        );
    }

    private void ensureReady() {
        if (!config.isReady()) {
            throw new IllegalStateException(config.missingMessage());
        }
    }

    private static String escapeJson(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
