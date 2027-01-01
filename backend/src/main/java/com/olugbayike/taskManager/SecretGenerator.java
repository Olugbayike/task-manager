package com.olugbayike.taskManager;

import io.jsonwebtoken.io.Encoders;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;

public class SecretGenerator {

    public static void main(String[] args) throws NoSuchAlgorithmException {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("HmacSHA512");
        keyGenerator.init(512);

        SecretKey secretKey = keyGenerator.generateKey();

        String encodedKey = Encoders.BASE64.encode(secretKey.getEncoded());

        System.out.println(encodedKey);
    }
}
