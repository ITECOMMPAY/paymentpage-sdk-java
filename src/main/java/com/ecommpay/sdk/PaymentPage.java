package com.ecommpay.sdk;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Class for build payment URL
 */
public class PaymentPage
{
    /**
     * Signature params delimiter, removed from payment params keys and values
     */
    private static final String SIGNATURE_DELIMITER = ";";

    /**
     * payment domain with path
     */
    private String baseUrl = "https://paymentpage.ecommpay.com/payment";

    /**
     * Signature handler for generate signature
     */
    private SignatureHandler signatureHandler;

    /**
     * com.ecommpay.sdk.PaymentPage constructor
     * @param signHandler signature handler for generate signature
     */
    public PaymentPage(SignatureHandler signHandler) {
        signatureHandler = signHandler;
    }

    /**
     * Method for set base payment page URL
     * @param url
     * @return
     */
    public PaymentPage setBaseUrl(String url) {
        baseUrl = url;

        return this;
    }

    /**
     * Method build payment URL
     * @param payment com.ecommpay.sdk.Payment instance with payment params
     * @return string URL that you can use for redirect on payment page
     */
    public String getUrl(Payment payment) {
        sanitizeParams(payment.getParams());
        payment.setParam("signature", signatureHandler.sign(payment.getParams()));

        return
            baseUrl
                .concat("?")
                .concat(payment.toString());

    }

    /**
     * Method for remove signature delimiter from params keys and string values
     * @param params map with params
     */
    private void sanitizeParams(Map<String, Object> params) {
        Map<String, Object> sanitized = new HashMap<String, Object>();

        for (Map.Entry<String, Object> entry : params.entrySet()) {
            sanitized.put(entry.getKey().replace(SIGNATURE_DELIMITER, ""), sanitizeValue(entry.getValue()));
        }

        params.clear();
        params.putAll(sanitized);
    }

    /**
     * Method for remove signature delimiter from param value
     * @param value param value
     * @return sanitized value
     */
    private Object sanitizeValue(Object value) {
        if (value instanceof String) {
            return ((String) value).replace(SIGNATURE_DELIMITER, "");
        }

        if (value instanceof Map) {
            Map<String, Object> map = new HashMap<String, Object>((Map<String, Object>) value);
            sanitizeParams(map);

            return map;
        }

        if (value instanceof List) {
            List<Object> list = new ArrayList<Object>();

            for (Object item : (List<Object>) value) {
                list.add(sanitizeValue(item));
            }

            return list;
        }

        return value;
    }


}
