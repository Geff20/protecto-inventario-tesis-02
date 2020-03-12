package com.cbx.inventario.Encryptions;

import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.util.Log;
import com.cbx.inventario.Config.app;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public class AESEncyption {

    private static final int pswdIterations = 10;
    private static final int keySize = 256;
    private static final String cypherInstance = "AES/CBC/PKCS5Padding";
    private static final String secretKeyInstance = "PBKDF2WithHmacSHA1";
    private static final String AESSalt = "TecflexSAC";
    private static final String initializationVector = "8119745113154120";

    public static String encrypt(String textToEncrypt) {
        try {
            SecretKeySpec skeySpec = new SecretKeySpec(getRaw(app.APP_KEY_ENCRYPTION, AESSalt), KeyProperties.KEY_ALGORITHM_HMAC_SHA256);
            Cipher cipher = Cipher.getInstance(cypherInstance);
            cipher.init(Cipher.ENCRYPT_MODE, skeySpec, new IvParameterSpec(initializationVector.getBytes()));
            byte[] encrypted = cipher.doFinal(textToEncrypt.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(encrypted, Base64.DEFAULT);
        } catch (Exception e) {
            Log.e("Error al cifrar: ", "" + e.toString());
        }
        return null;
    }

    public static String decrypt(String textToDecrypt) {
        try {
            byte[] encryted_bytes = Base64.decode(textToDecrypt, Base64.DEFAULT);
            SecretKeySpec skeySpec = new SecretKeySpec(getRaw(app.APP_KEY_ENCRYPTION, AESSalt), KeyProperties.KEY_ALGORITHM_HMAC_SHA256);
            Cipher cipher = Cipher.getInstance(cypherInstance);
            cipher.init(Cipher.DECRYPT_MODE, skeySpec, new IvParameterSpec(initializationVector.getBytes()));
            byte[] decrypted = cipher.doFinal(encryted_bytes);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            Log.e("Error al descifrar: ", "" + e.toString());
        }
        return null;
    }

    private static byte[] getRaw(String secretKey, String salt) {
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(secretKeyInstance);
            KeySpec spec = new PBEKeySpec(secretKey.toCharArray(), salt.getBytes(), pswdIterations, keySize);
            return factory.generateSecret(spec).getEncoded();
        } catch (InvalidKeySpecException | NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return new byte[0];
    }

}
