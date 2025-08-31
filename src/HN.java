// HN.java
import it.unisa.dia.gas.jpbc.*;
import it.unisa.dia.gas.plaf.jpbc.pairing.PairingFactory;

import java.math.BigInteger;
import java.util.Random;

public class HN {
    private Element[] X; // X[i] = g2^{x_i}，公钥参数
    private BigInteger[] x; // 私钥 x_i
    private Pairing pairing;
    private Element g2;

    public HN(Pairing pairing, Element g2) {
        this.pairing = pairing;
        this.g2 = g2;
        this.x = new BigInteger[1]; // 简化为 1 个属性，你可以扩展为 4~5 个
        this.X = new Element[1];
        generateKeys();
    }

    private void generateKeys() {
        Random rand = new Random();
        x[0] = new BigInteger(pairing.getG1().getOrder().bitLength(), rand); // x0 ∈ Z_p*
        X[0] = g2.pow(x[0]).getImmutable(); // X0 = g2^x0
        System.out.println("[HN] HN 私钥 x0: " + x[0]);
        System.out.println("[HN] HN 公钥 X0: " + X[0]);
    }

    // 模拟签发一个匿名凭证（简化签名：e(g1, X0)^m）
    public Element issueCredential(BigInteger m) {
        // 凭证签名：σ = e(g1, X0)^m
        Element sigma = pairing.pairing(pairing.getG1().newRandomElement().getImmutable(), X[0]).pow(m);
        System.out.println("[HN] 签发凭证签名 σ = e(g1, X0)^" + m + " = " + sigma);
        return sigma;
    }
}