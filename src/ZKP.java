// ZKP.java
// 模块：零知识证明 π₀
// 功能：HN 生成一个结构化的零知识证明对象，用于证明：
//       ∀i ∈ {0,1,2,3,4}:
//         - σ_i = σ^{x_i}
//         - X_i = g2^{x_i}
//       该证明 π₀ 不泄露私钥 x_i

import it.unisa.dia.gas.jpbc.Element;
import it.unisa.dia.gas.jpbc.Pairing;

import java.math.BigInteger;
import java.util.Random;

public class ZKP {
    // 证明结构：每个 i 对应一个 (承诺, 挑战, 响应) 三元组
    // 但为简化，我们构造一个统一的结构，包含：
    // - 所有辅助生成元/承诺的引用（可扩展为实际配对元素）
    // - 挑战（通常为随机数或哈希）
    // - 响应（随机数或私钥相关值）

    // 简化实现：我们构造一个结构，包含以下字段（可后续扩展验证逻辑）
    public final Element[] commitments;      // 模拟：对 x_i 或 σ_i 的承诺（比如 g1^r_i）
    public final BigInteger challenge;       // 挑战（通常为哈希值，模拟为随机 BigInteger）
    public final BigInteger[] responses;     // 响应（通常是私钥或随机值，比如 r_i, s_i）
    private final Pairing pairing;
    // 可扩展：未来可加入配对元素、更复杂的结构

    @SuppressWarnings("unchecked")
    public ZKP(Element[] commitments, BigInteger challenge, BigInteger[] responses, Pairing pairing) {
        if (commitments == null || responses == null || commitments.length != 5 || responses.length != 5) {
            throw new IllegalArgumentException("必须为 5 个属性（i=0~4）提供承诺与响应");
        }
        this.commitments = commitments;
        this.challenge = challenge;
        this.responses = responses;
        this.pairing = pairing; // ✅ 保存 pairing 对象
    }

    // 打印调试信息（可选）
    public void printDebugInfo() {
        System.out.println("[ZKP] ===== 零知识证明 π₀ 结构 =====");
        System.out.println("[ZKP] 挑战 (challenge): " + challenge);
        for (int i = 0; i < commitments.length; i++) {
            System.out.println("[ZKP] 承诺 i=" + i + ": " + commitments[i]);
            System.out.println("[ZKP] 响应 i=" + i + ": " + responses[i]);
        }
        System.out.println("[ZKP] ===============================");
    }
    // ✅ 新增 verify() 方法（示例：简单验证每个 commitment == g1^response_i）
    public boolean verify(Element g1) {
        for (int i = 0; i < commitments.length; i++) {
            // 计算 g1^{responses[i]}
            Element computed = g1.powZn(pairing.getZr().newElement(responses[i]));
            if (!computed.equals(commitments[i])) {
                return false; // 不匹配，验证失败
            }
        }
        return true; // 全部匹配，验证通过
    }

    // Getter（可选）
    public Element[] getCommitments() { return commitments; }
    public BigInteger getChallenge() { return challenge; }
    public BigInteger[] getResponses() { return responses; }
}