package org.owasp.mastestapp.mastgdemo0071;

import android.content.Context;
import android.icu.util.GregorianCalendar;
import android.security.keystore.KeyGenParameterSpec;
import java.io.IOException;
import java.math.BigInteger;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import javax.crypto.Cipher;
import javax.security.auth.x500.X500Principal;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: MastgTest.kt */
/* JADX INFO: loaded from: classes3.dex */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\u0006\u0010\r\u001a\u00020\u0007J\u0006\u0010\u000e\u001a\u00020\u000fJ\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u00112\u0006\u0010\u0012\u001a\u00020\u0011J\u0012\u0010\u0013\u001a\u0004\u0018\u00010\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u0011J\u000e\u0010\u0014\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0011J\u0016\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0012\u001a\u00020\u00112\u0006\u0010\u0017\u001a\u00020\u0011J\n\u0010\u0018\u001a\u0004\u0018\u00010\u0019H\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0007X\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0007X\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0007X\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000Ê\u0001\f\b\u001b\u0012\b\b\u001c\u0012\u0004\b\u0003\u0010\u0000¨\u0006\u001a"}, d2 = {"Lorg/owasp/mastestapp/mastgdemo0071/MastgTest;", "", "context", "Landroid/content/Context;", "<init>", "(Landroid/content/Context;)V", "ANDROID_KEYSTORE", "", "KEY_ALIAS", "ALGORITHM", "BLOCK_MODE", "PADDING", "TRANSFORMATION", "mastgTest", "generateKey", "Ljava/security/KeyPair;", "encrypt", "", "data", "decrypt", "sign", "verify", "", "signature", "getCertificate", "Ljava/security/cert/X509Certificate;", "app", "Landroidx/compose/runtime/internal/StabilityInferred;", "parameters"}, k = 1, mv = {2, 4, 0}, xi = 48)
public final class MastgTest {
    public static final int $stable = 8;
    private final String ALGORITHM;
    private final String ANDROID_KEYSTORE;
    private final String BLOCK_MODE;
    private final String KEY_ALIAS;
    private final String PADDING;
    private final String TRANSFORMATION;
    private final Context context;

    public MastgTest(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.ANDROID_KEYSTORE = "AndroidKeyStore";
        this.KEY_ALIAS = "MultiPurposeKey";
        this.ALGORITHM = "RSA";
        this.BLOCK_MODE = "ECB";
        this.PADDING = "PKCS1Padding";
        this.TRANSFORMATION = this.ALGORITHM + "/" + this.BLOCK_MODE + "/" + this.PADDING;
    }

    public final String mastgTest() throws NoSuchAlgorithmException, UnrecoverableKeyException, SignatureException, IOException, InvalidKeyException, KeyStoreException, CertificateException, NoSuchProviderException, InvalidAlgorithmParameterException {
        String str;
        generateKey();
        byte[] data = "secret".getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(data, "getBytes(...)");
        String logs = "Original Data: '" + new String(data, Charsets.UTF_8) + "'\n\n";
        byte[] encryptedData = encrypt(data);
        String encryptedDataPreview = encryptedData != null ? StringsKt.take(new String(encryptedData, Charsets.UTF_8), 7) : null;
        if (encryptedData == null || encryptedDataPreview == null) {
            return "FAILURE - Encryption failed.";
        }
        String logs2 = logs + "Encrypted data preview: " + encryptedDataPreview + "...\n";
        byte[] decryptedData = decrypt(encryptedData);
        String logs3 = logs2 + "Decrypted data: " + (decryptedData != null ? new String(decryptedData, Charsets.UTF_8) : null) + "\n\n";
        byte[] signature = sign(data);
        String signaturePreview = StringsKt.take(new String(signature, Charsets.UTF_8), 10);
        String logs4 = ((logs3 + "Signing data...\n") + "Signature preview: " + signaturePreview + "...\n") + "Verifying signature...\n";
        if (verify(data, signature)) {
            str = "Verification result: Signature is correct\n\n";
        } else {
            str = "Verification result: Signature is invalid\n\n";
        }
        return (logs4 + str) + "SUCCESS!!";
    }

    public final KeyPair generateKey() throws NoSuchAlgorithmException, IOException, KeyStoreException, CertificateException, NoSuchProviderException, InvalidAlgorithmParameterException {
        KeyStore ks = KeyStore.getInstance(this.ANDROID_KEYSTORE);
        ks.load(null);
        if (ks.containsAlias(this.KEY_ALIAS)) {
            ks.deleteEntry(this.KEY_ALIAS);
        }
        GregorianCalendar startDate = new GregorianCalendar();
        GregorianCalendar endDate = new GregorianCalendar();
        endDate.add(1, 1);
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA", this.ANDROID_KEYSTORE);
        Intrinsics.checkNotNullExpressionValue(keyPairGenerator, "getInstance(...)");
        KeyGenParameterSpec.Builder builder = new KeyGenParameterSpec.Builder(this.KEY_ALIAS, 15);
        builder.setCertificateSerialNumber(BigInteger.valueOf(777L));
        builder.setCertificateSubject(new X500Principal("CN=" + this.KEY_ALIAS));
        builder.setDigests("SHA-256");
        builder.setSignaturePaddings("PKCS1");
        builder.setEncryptionPaddings("PKCS1Padding");
        builder.setCertificateNotBefore(startDate.getTime());
        builder.setCertificateNotAfter(endDate.getTime());
        KeyGenParameterSpec parameterSpec = builder.build();
        Intrinsics.checkNotNullExpressionValue(parameterSpec, "run(...)");
        keyPairGenerator.initialize(parameterSpec);
        KeyPair keyPairGenKeyPair = keyPairGenerator.genKeyPair();
        Intrinsics.checkNotNullExpressionValue(keyPairGenKeyPair, "genKeyPair(...)");
        return keyPairGenKeyPair;
    }

    public final byte[] encrypt(byte[] data) {
        Intrinsics.checkNotNullParameter(data, "data");
        try {
            X509Certificate cert = getCertificate();
            Intrinsics.checkNotNull(cert);
            Cipher cipher = Cipher.getInstance(this.TRANSFORMATION);
            cipher.init(1, cert.getPublicKey());
            return cipher.doFinal(data);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public final byte[] decrypt(byte[] data) {
        try {
            KeyStore ks = KeyStore.getInstance(this.ANDROID_KEYSTORE);
            ks.load(null);
            Key key = ks.getKey(this.KEY_ALIAS, null);
            Intrinsics.checkNotNull(key, "null cannot be cast to non-null type java.security.PrivateKey");
            PrivateKey privateKey = (PrivateKey) key;
            Cipher cipher = Cipher.getInstance(this.TRANSFORMATION);
            cipher.init(2, privateKey);
            return cipher.doFinal(data);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public final byte[] sign(byte[] data) throws NoSuchAlgorithmException, UnrecoverableKeyException, SignatureException, IOException, InvalidKeyException, KeyStoreException, CertificateException {
        Intrinsics.checkNotNullParameter(data, "data");
        KeyStore ks = KeyStore.getInstance(this.ANDROID_KEYSTORE);
        ks.load(null);
        Key key = ks.getKey(this.KEY_ALIAS, null);
        Intrinsics.checkNotNull(key, "null cannot be cast to non-null type java.security.PrivateKey");
        PrivateKey privateKey = (PrivateKey) key;
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initSign(privateKey);
        sig.update(data);
        byte[] bArrSign = sig.sign();
        Intrinsics.checkNotNullExpressionValue(bArrSign, "sign(...)");
        return bArrSign;
    }

    public final boolean verify(byte[] data, byte[] signature) throws NoSuchAlgorithmException, SignatureException, IOException, InvalidKeyException, KeyStoreException, CertificateException {
        Intrinsics.checkNotNullParameter(data, "data");
        Intrinsics.checkNotNullParameter(signature, "signature");
        Signature sig = Signature.getInstance("SHA256withRSA");
        X509Certificate certificate = getCertificate();
        sig.initVerify(certificate != null ? certificate.getPublicKey() : null);
        sig.update(data);
        return sig.verify(signature);
    }

    private final X509Certificate getCertificate() throws NoSuchAlgorithmException, IOException, KeyStoreException, CertificateException {
        KeyStore ks = KeyStore.getInstance(this.ANDROID_KEYSTORE);
        ks.load(null);
        Certificate certificate = ks.getCertificate(this.KEY_ALIAS);
        if (certificate instanceof X509Certificate) {
            return (X509Certificate) certificate;
        }
        return null;
    }
}
