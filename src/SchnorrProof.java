// SchnorrProof.java
import it.unisa.dia.gas.jpbc.Element;
import it.unisa.dia.gas.jpbc.Pairing;

import java.math.BigInteger;

/**
 * SchnorrProof - 用于创建和验证 Schnorr 知识证明。
 * 证明者生成 (t, c, s)，验证者验证：g^s == t * y^c
 */
public class SchnorrProof {

    public final Element t;     // 承诺：t = g^r
    public final BigInteger c;  // 挑战：随机数
    public final Element s;     // 响应：s = r + c * x

    public SchnorrProof(Element t, BigInteger c, Element s) {
        this.t = t;
        this.c = c;
        this.s = s;
    }

    /**
     * 验证 Schnorr 证明：g^s == t * y^c
     *
     * @param g     生成元，例如 G1 的 g1
     * @param y     公开值，例如 y = g^x 或 σ_i
     * @param pairing 双线性配对对象，用于构造 Zr 元素
     * @return 验证是否通过
     */
    public boolean verify(Element g, Element y, Pairing pairing) {
        // 左边：g^s
        Element left = g.powZn(this.s);

        // 右边：t * y^c
        Element cElement = pairing.getZr().newElement(this.c);
        Element y_c = y.powZn(cElement); // y^c
        Element right = this.t.mul(y_c); // t * y^c

        return left.equals(right);
    }
}