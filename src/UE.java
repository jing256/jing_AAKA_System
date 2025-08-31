// UE.java
// 模块：用户盲化与 press 构造
// 功能：用户（UE/SIM）收到凭证后，进行盲化处理，生成并返回 Presentation 对象

import it.unisa.dia.gas.jpbc.*;
import it.unisa.dia.gas.jpbc.Pairing;
import java.math.BigInteger;
import java.util.Random;

public class UE {

    private final Element sigma;           // 主签名 σ (G1 Element)
    private final Element[] sigma_i;       // 辅助签名 σ_i (i=0~4) (G1 Elements)
    private final Element g1;              // G1 生成元 或 固定元素（G1 Element）
    private final BigInteger[] m;          // 用户属性 [m1, m2, m3, m4]
    private final Element h;               // LEA 公钥 h = g1^r_lea （G1 Element）
    private final Pairing pairing;         // JPBC Pairing 对象

    // 构造函数：传入所有必要参数，包括 Pairing
    public UE(
            Element sigma,
            Element[] sigma_i,
            Element g1,
            BigInteger[] m,
            Element h,
            Pairing pairing
    ) {
        if (sigma_i == null || sigma_i.length != 5) {
            throw new IllegalArgumentException("sigma_i 必须为长度为 5 的数组");
        }
        if (m == null || m.length != 4) {
            throw new IllegalArgumentException("属性 m 必须为长度为 4 的数组");
        }

        this.sigma = sigma;
        this.sigma_i = sigma_i;
        this.g1 = g1;
        this.m = m;
        this.h = h;
        this.pairing = pairing;
    }

    /**
     * 生成用户盲化后的 Presentation 数据并返回
     */
    public Presentation generateBlindedPress() {
        // ===== 1. 生成盲化因子 r（Zr 上的随机元素，用作指数） =====
        Element r = pairing.getZr().newRandomElement().getImmutable();

        // ===== 2. 盲化主签名：σ′ = σ^r =====
        Element sigma_prime = sigma.powZn(r).getImmutable();

        // ===== 3. 盲化辅助签名：σ̂ᵢ = σᵢ^r, i = 0~4 =====
        Element[] sigma_hat = new Element[5];
        for (int i = 0; i < 5; i++) {
            sigma_hat[i] = sigma_i[i].powZn(r).getImmutable();
        }

        // ===== 4. 构造 σ̄ = (∏_{i=1}^4 σ̂ᵢ^{-m_i}) * g1^r =====
        Element sigma_bar = pairing.getG1().newElement().getImmutable(); // 初始为 1（单位元）

        for (int i = 1; i <= 4; i++) {
            BigInteger mi = m[i - 1]; // m1, m2, m3, m4

            // 将 mi 转为 Zr 上的 Element
            Element miElement = pairing.getZr().newElement(mi);
            Element negMiElement = miElement.negate(); // -mi (Zr Element)

            // 计算 σ̂ᵢ^{-m_i}
            Element inv = sigma_hat[i].powZn(negMiElement).getImmutable();

            // 累乘到 sigma_bar
            sigma_bar = sigma_bar.mul(inv).getImmutable();
        }

        // 计算 g1^r （g1 必须是 G1 Element）
        Element g1_r = g1.powZn(r).getImmutable();
        sigma_bar = sigma_bar.mul(g1_r).getImmutable();

        // ===== 5. 身份托管密文 =====
        // c1 = g1^r
        Element c1 = g1.powZn(r).getImmutable();

        // c2 = h^r
        Element h_r = h.powZn(r).getImmutable();

        // 不要使用：newElement(m4) 或 m4 * h^r，因为不支持
        Element c2 = h_r; // 目前仅用 h^r

        // ===== 6. 构造 A = σ̂₀ ∏_{i=1}^3 σ̂ᵢ^{-m_i} =====
        Element A = sigma_hat[0]; // σ̂₀

        for (int i = 1; i <= 3; i++) {
            BigInteger mi = m[i - 1];
            Element miElement = pairing.getZr().newElement(mi);
            Element negMiElement = miElement.negate();
            Element inv = sigma_hat[i].powZn(negMiElement).getImmutable();
            A = A.mul(inv).getImmutable();
        }

        // ===== 7. 构造 B = - (c2 * h^{-r}) =====
        Element h_r_inv = h_r.pow(BigInteger.valueOf(-1));
        Element term = c1.mul(h_r_inv).getImmutable(); // c1 == h_r == g1^r == h^r，视情况
        Element B = term.mul(BigInteger.valueOf(-1)).getImmutable();

        // ===== 8. 构造 π (ZKP 模拟，用随机 Element 占位) =====
        Object pi = pairing.getG1().newRandomElement();

        // ===== 9. 构造并返回 Presentation 对象 =====
        Presentation presentation = new Presentation(
                m[0], m[1], m[2],             // m1, m2, m3
                sigma_prime,                  // σ′
                sigma_bar,                    // σ̄
                sigma_hat,                    // σ̂ᵢ (i=0~4)
                c1,                           // c1
                c2,                           // c2 (目前是 h^r)
                A, B, pi                      // A, B, π
        );

        return presentation;
    }
}