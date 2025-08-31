// BBSPlus.java
import it.unisa.dia.gas.jpbc.*;
import it.unisa.dia.gas.jpbc.Pairing;
import java.math.BigInteger;
import java.util.Random;

public class BBSPlus {
    private Element[] X; // X[i] = g2^{x_i}
    private Element sigma; // 主签名 σ
    private Element[] sigma_i; // 辅助签名 σ_i = σ^{x_i}
    private SchnorrProof[] schnorrProofs; // 每个 σ_i 对应一个 Schnorr 证明
    private BigInteger[] x; // 私钥 x = [x0, x1, x2, x3, x4]
    private BigInteger[] m; // 用户属性 m = [m1, m2, m3, m4]
    private Pairing pairing;
    private Element g1, g2;

    public BBSPlus(Pairing pairing, Element g1, Element g2, BigInteger[] x, BigInteger[] m) {
        if (x.length != 5 || m.length != 4) {
            throw new IllegalArgumentException("x 必须为 5 个元素，m 必须为 4 个元素");
        }
        this.pairing = pairing;
        this.g1 = g1;
        this.g2 = g2;
        this.x = x;
        this.m = m;

        this.X = new Element[5];
        this.sigma_i = new Element[5];
        this.schnorrProofs = new SchnorrProof[5]; // Schnorr 证明数组

        generateKeysAndSignatures();
    }

    private void generateKeysAndSignatures() {
        Random rand = new Random();

        // === 1. 计算公钥 X[i] = g2^{x_i} ===
        for (int i = 0; i < 5; i++) {
            X[i] = g1.powZn(pairing.getZr().newElement(x[i]));
        }

        // === 2. 计算主签名 sigma = 1 / (g1^{x0 + m1*x1 + m2*x2 + m3*x3 + m4*x4}) ===
        Element exponent = pairing.getZr().newElement();
        exponent = exponent.add(pairing.getZr().newElement(x[0])); // x0
        exponent = exponent.add(pairing.getZr().newElement(m[0]).mul(pairing.getZr().newElement(x[1]))); // m1*x1
        exponent = exponent.add(pairing.getZr().newElement(m[1]).mul(pairing.getZr().newElement(x[2]))); // m2*x2
        exponent = exponent.add(pairing.getZr().newElement(m[2]).mul(pairing.getZr().newElement(x[3]))); // m3*x3
        exponent = exponent.add(pairing.getZr().newElement(m[3]).mul(pairing.getZr().newElement(x[4]))); // m4*x4

        Element g1Exp = g1.powZn(exponent);
        this.sigma = g1Exp.invert(); // sigma = (g1^exponent)^{-1}

        // === 3. 计算辅助签名 sigma_i = sigma^{x_i}, i = 0~4 ===
        for (int i = 0; i < 5; i++) {
            sigma_i[i] = sigma.powZn(pairing.getZr().newElement(x[i]));
        }

        // === 4. 为每个 sigma_i 生成 Schnorr 证明 ===
        for (int i = 0; i < 5; i++) {
            Element privateKey = pairing.getZr().newElement(x[i]); // 私钥 x_i

            // 1. 随机 r
            Element r = pairing.getZr().newRandomElement();

            // 2. 承诺 t = g1^r
            Element t = g1.powZn(r);

            // 3. 挑战 c（模拟随机挑战，实际中应该用哈希）
            BigInteger c = new BigInteger(160, new java.security.SecureRandom());

            // 4. 响应 s = r + c * x_i
            Element s = r.add(pairing.getZr().newElement(c).mul(privateKey));

            // 5. 构造 Schnorr 证明对象
            SchnorrProof proof = new SchnorrProof(t, c, s);
            schnorrProofs[i] = proof; // 保存证明
        }

        // 打印调试信息（可选）
        System.out.println("[BBS+] 主签名 σ: " + sigma);
        for (int i = 0; i < 5; i++) {
            System.out.println("[BBS+] 辅助签名 σ_" + i + ": " + sigma_i[i]);
            System.out.println("[BBS+] 公钥参数 X_" + i + ": " + X[i]);
        }
    }

    // Getter 方法
    public Element getSigma() { return sigma; }
    public Element[] getSigma_i() { return sigma_i; }
    public SchnorrProof[] getSchnorrProofs() { return schnorrProofs; }
    public Element[] getX() {
        return X;
    }
    public BigInteger[] getAttributes() { return m; }
}