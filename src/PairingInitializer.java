// PairingInitializer.java
// 模块：JPBC 双线性群初始化
// 功能：初始化 G₁, G₂, G_T 与配对 e，并提供 g1, g2, pairing 的访问方法

import it.unisa.dia.gas.jpbc.*;
import it.unisa.dia.gas.plaf.jpbc.pairing.PairingFactory;
import it.unisa.dia.gas.plaf.jpbc.pairing.a.TypeACurveGenerator;

import java.security.SecureRandom;

public class PairingInitializer {

    private Pairing pairing;  // 双线性映射对象（e: G₁ × G₂ → G_T）
    private Element g1;       // G₁ 群的生成元
    private Element g2;       // G₂ 群的生成元

    // 初始化方法（调用一次即可）
    public void init() {
        try {
            // 方式 1：使用 JPBC 内置的 Type A 曲线参数（推荐，简单可靠）
            // 生成 Type A 曲线（安全参数：160-bit 素数阶，512-bit q）
            TypeACurveGenerator pg = new TypeACurveGenerator(160, 512);
            PairingParameters params = pg.generate();

            // 通过 PairingFactory 加载参数，初始化 Pairing 对象
            this.pairing = PairingFactory.getPairing(params);

            // 获取 G₁ 和 G₂ 的生成元
            this.g1 = pairing.getG1().newRandomElement().getImmutable(); // 或使用 pairing.getG1().newElement().setToRandom()
            this.g2 = pairing.getG2().newRandomElement().getImmutable();

            // （可选）打印初始化信息（调试用）
            System.out.println("[PairingInitializer] 双线性群初始化成功！");
            System.out.println("[PairingInitializer] G₁ 生成元 g1: " + g1);
            System.out.println("[PairingInitializer] G₂ 生成元 g2: " + g2);

        } catch (Exception e) {
            throw new RuntimeException("JPBC 双线性群初始化失败: " + e.getMessage(), e);
        }
    }

    // 提供公共访问方法
    public Pairing getPairing() {
        if (pairing == null) {
            throw new IllegalStateException("Pairing 未初始化！请先调用 init() 方法。");
        }
        return pairing;
    }

    public Element getG1() {
        if (g1 == null) {
            throw new IllegalStateException("G1 生成元未初始化！请先调用 init() 方法。");
        }
        return g1;
    }

    public Element getG2() {
        if (g2 == null) {
            throw new IllegalStateException("G2 生成元未初始化！请先调用 init() 方法。");
        }
        return g2;
    }
}