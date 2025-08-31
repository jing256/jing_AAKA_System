// ServiceNetwork.java
// 模块：服务网络（SN），负责验证用户 Presentation 并分配 GUTI
import it.unisa.dia.gas.jpbc.*;
import it.unisa.dia.gas.jpbc.Pairing;
import java.math.BigInteger;
import java.util.UUID;

public class SN {
    private Element g1;
    private Element g2;
    private Pairing pairing;

    public SN(Pairing pairing, Element g1, Element g2) {
        this.pairing = pairing;
        this.g1 = g1;
        this.g2 = g2;
    }

    /**
     * 验证用户提交的 Presentation，并分配 GUTI
     *
     * @param pres 用户提交的盲化 Presentation 对象
     * @return 分配的 GUTI（这里用 UUID 模拟，实际可以是网络唯一标识）
     */
    /**
     * 验证用户提交的 Presentation，并分配 GUTI
     *
     * @param pres 用户提交的盲化 Presentation 对象
     * @return 分配的 GUTI（这里用 UUID 模拟，实际可以是网络唯一标识）
     */
    public String verifyPresentationAndAssignGUTI(Presentation pres) {
        System.out.println("\n [SN] 开始验证用户提交的 Presentation...");

        // ========== 1. 模拟基础属性检查 ==========
        BigInteger m1 = pres.getM1(); // 订阅状态，如 1=有效
        BigInteger m2 = pres.getM2(); // 到期时间戳
        BigInteger m3 = pres.getM3(); // HN编号/MCC+MNC

        long currentTimeMillis = System.currentTimeMillis();
        long expiryTimestamp = m2.longValue();

        if (m1.intValue() != 1) {
            System.out.println("X 验证失败：订阅状态无效 (m1 != 1)");
            return null;
        }

        if (expiryTimestamp < currentTimeMillis) {
            System.out.println("X 验证失败：凭证已过期 (m2 < 当前时间)");
            return null;
        }

        System.out.println("√ 基础属性检查通过: m1=" + m1 + ", m2=" + m2 + ", m3=" + m3);

        // ========== 2. 模拟验证盲化签名结构（简化版，真实方案需解盲并与原签名比对） ==========
        Element sigma_prime = pres.getSigmaPrime();     // σ′ = σ^r
        Element sigma_bar = pres.getSigmaBar();         // σ̄ = (∏ σ̂_i^{-m_i}) * g1^r
        Element[] sigma_hat = pres.getSigmaHat();       // σ̂ᵢ = σᵢ^r

        // √ 只定义一次 identityG1，后续复用，避免重复定义
        Element identityG1 = pairing.getG1().newElement().setToOne();

        // 判断 sigma_prime 或 sigma_bar 是否是单位元（无效签名结构）
        if (sigma_prime.isEqual(identityG1) || sigma_bar.isEqual(identityG1)) {
            System.out.println("X 验证失败：盲化签名结构异常（单位元或接近单位元）");
            return null;
        }

        System.out.println("√ 盲化签名结构检查通过");

        // ========== 3. 验证 ZKP（π）- 此处为模拟，真实应调用 ZKP.verify() ==========
        Object pi = pres.getPi();

        if (pi instanceof Element) {
            // 假设该 ZKP Element 属于 G1 群
            Element zkpElement = (Element) pi;

            // √ 直接使用之前定义的 identityG1，不再重新定义！！
            if (zkpElement.isEqual(identityG1)) {
                System.out.println("X 验证失败：ZKP 为零元（可能是未正确生成的证明）");
                return null;
            } else {
                System.out.println("√ ZKP（π）模拟验证通过（非单位元）");
            }
        } else {
            System.out.println("警告：  ZKP 当前为非 Element 类型，格式暂未完全实现，模拟通过");
        }

        // ========== 4. 验证身份托管密文 c1, c2 ==========
        Element c1 = pres.getC1(); // g1^r
        Element c2 = pres.getC2(); // 目前为 h^r



// ✅ 判断 c1 或 c2 是否等于单位元（可能是未正确生成的密文）
        if (c1.isEqual(identityG1) || c2.isEqual(identityG1)) {
            System.out.println("X 验证失败：身份托管密文异常（可能是单位元）");
            return null;
        } else {
            System.out.println("√ 身份托管密文 c1, c2 检查通过");
        }

        // ========== 5. 所有验证通过，分配 GUTI ==========
        String guti = assignGUTI(m3); // 可根据 m3（如运营商 ID）生成唯一 GUTI

        System.out.println("🎉 [SN] 验证成功！已为用户分配 GUTI: " + guti);
        return guti;
    }


    /**
     * 模拟分配 GUTI（全球唯一临时标识）
     * 实际中 GUTI 由 MME/AMF 分配，包含 PLMN ID + M-TMSI 等
     * 此处用 UUID 模拟唯一性
     */
    private String assignGUTI(BigInteger m3) {
        // 可使用 m3（如运营商标识）作为 GUTI 的一部分
        String plmnPart = "MCC" + m3.toString(); // 模拟 PLMN
        String uniquePart = UUID.randomUUID().toString().replace("-", "").substring(0, 16); // 模拟 M-TMSI
        return plmnPart + "-" + uniquePart;
    }
}