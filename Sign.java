import com.android.apksig.ApkSigner;

import java.io.File;
import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;

public class Sign {
    public static void main(String[] args) throws Exception {
        char[] pass = "android".toCharArray();
        KeyStore ks = KeyStore.getInstance("JKS");
        try (FileInputStream in = new FileInputStream(args[0])) {
            ks.load(in, pass);
        }
        PrivateKey key = (PrivateKey) ks.getKey("androiddebugkey", pass);
        Certificate cert = ks.getCertificate("androiddebugkey");
        List<X509Certificate> certs = new ArrayList<X509Certificate>();
        certs.add((X509Certificate) cert);
        ApkSigner.SignerConfig cfg = new ApkSigner.SignerConfig.Builder("CERT", key, certs).build();
        List<ApkSigner.SignerConfig> cfgs = new ArrayList<ApkSigner.SignerConfig>();
        cfgs.add(cfg);
        new ApkSigner.Builder(cfgs)
                .setInputApk(new File(args[1]))
                .setOutputApk(new File(args[2]))
                .setV1SigningEnabled(true)
                .setV2SigningEnabled(true)
                .setV3SigningEnabled(true)
                .build()
                .sign();
        System.out.println("signed " + args[2]);
    }
}
