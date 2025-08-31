// Presentation.java
// 模块：用户最终提交的 press 数据结构
// 功能：封装用户匿名凭证提交的完整数据，包括：
//       - 原始属性：m1, m2, m3
//       - 盲化后的主签名：σ′
//       - 盲化辅助参数：σ̄
//       - 盲化辅助签名：σ̂ᵢ (i=0~4)
//       - 身份托管密文：c1, c2
//       - （预留）证明相关字段：A, B, π （可后续扩展）

import it.unisa.dia.gas.jpbc.Element;

import java.math.BigInteger;

public class Presentation {

    // ==== 原始属性 ====
    public final BigInteger m1;  // 订阅状态，如 1=有效
    public final BigInteger m2;  // 到期时间戳
    public final BigInteger m3;  // HN 编号（如 MCC+MNC）

    // ==== 盲化签名相关 ====
    public final Element sigma_prime;     // σ′ = σ^r （主签名盲化）
    public final Element sigma_bar;       // σ̄ = (∏ σ̂_i^{-m_i}) * g₁^r
    public final Element[] sigma_hat;     // σ̂ᵢ = σᵢ^r (i=0~4) （辅助签名盲化）

    // ==== 身份托管密文 ====
    public final Element c1;              // c1 = g₁^r
    public final Element c2;              // c2 = m4 * h^r （m4 = MSIN）

    // ==== 预留：ZKP 相关字段（可后续扩展）====
    // 比如：A, B, π 为证明结构，或哈希挑战等
    public final Object A;                // 可为 Element 或自定义结构
    public final Object B;                // 可为 Element 或自定义结构
    public final Object pi;               // 可为 ZKP 证明对象，如 ZKP.java 中的实例

    // ==== 构造函数 ====
    public Presentation(
            BigInteger m1,
            BigInteger m2,
            BigInteger m3,
            Element sigma_prime,
            Element sigma_bar,
            Element[] sigma_hat,
            Element c1,
            Element c2,
            Object A,
            Object B,
            Object pi
    ) {
        this.m1 = m1;
        this.m2 = m2;
        this.m3 = m3;
        this.sigma_prime = sigma_prime;
        this.sigma_bar = sigma_bar;
        this.sigma_hat = sigma_hat;
        this.c1 = c1;
        this.c2 = c2;
        this.A = A;
        this.B = B;
        this.pi = pi;
    }

    // ==== 可选：Getter 方法 ====
    public BigInteger getM1() { return m1; }
    public BigInteger getM2() { return m2; }
    public BigInteger getM3() { return m3; }
    public Element getSigmaPrime() { return sigma_prime; }
    public Element getSigmaBar() { return sigma_bar; }
    public Element[] getSigmaHat() { return sigma_hat; }
    public Element getC1() { return c1; }
    public Element getC2() { return c2; }
    public Object getA() { return A; }
    public Object getB() { return B; }
    public Object getPi() { return pi; }

    // ==== 可选：打印方法（调试用）====
    @Override
    public String toString() {
        return "Presentation{" +
                "m1=" + m1 +
                ", m2=" + m2 +
                ", m3=" + m3 +
                ", sigma_prime=" + sigma_prime +
                ", sigma_bar=" + sigma_bar +
                ", sigma_hat.length=" + (sigma_hat != null ? sigma_hat.length : 0) +
                ", c1=" + c1 +
                ", c2=" + c2 +
                ", A=" + A +
                ", B=" + B +
                ", pi=" + pi +
                '}';
    }
}