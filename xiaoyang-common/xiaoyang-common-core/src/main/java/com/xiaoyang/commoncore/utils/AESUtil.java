package com.xiaoyang.commoncore.utils;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.DigestUtil;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;

/**
 * AES工具类
 */
public class AESUtil {

    // key密钥
    private static final byte[] KEYS = "12345678abcdefgh".getBytes(StandardCharsets.UTF_8);

    /**
     * 加密
     * @param data
     * @return
     */
    public static String encryptHex(String data) {
        if (StringUtils.isNotEmpty(data)) {
            return SecureUtil.aes(KEYS).encryptHex(data);
        }
        return null;
    }

    /**
     * 解密
     * @param data
     * @return
     */
    public static String decryptStr(String data) {
        if (StringUtils.isNotEmpty(data)) {
            return SecureUtil.aes(KEYS).decryptStr(data);
        }
        return null;
    }

    // todo 删
    public static void main(String[] args) {
        String nums = "18888888888";
        String s = encryptHex(nums);
        System.out.println(s);
        String s1 = decryptStr(s);
        System.out.println(s1);

        String password = "123456";
        String s2 = encryptHex(password);
        System.out.println(s2); // 加密传输
        System.out.println(DigestUtil.sha256Hex(s2)); // 加密存储
    }
}
