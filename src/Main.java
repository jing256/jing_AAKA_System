// Main.java
import it.unisa.dia.gas.jpbc.Element;
import it.unisa.dia.gas.jpbc.Pairing;
import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        // ===== 1. 初始化双线性群 =====
        // 用于记录四个关键步骤的处理时间（单位：毫秒）
        Map<String, Long> stepTimes = new HashMap<>();
        System.out.println("【1. 初始化双线性群】");
        PairingInitializer initializer = new PairingInitializer();
        initializer.init();
        Pairing pairing = initializer.getPairing();
        Element g1 = initializer.getG1();
        Element g2 = initializer.getG2();
        System.out.println("√ 双线性群初始化完成：");
        System.out.println("   - G1 生成元 g1: " + g1);
        System.out.println("   - G2 生成元 g2: " + g2);
        System.out.println();

        // ===== 2. HN 生成密钥对 =====
        System.out.println("【2. HN 生成密钥对】");
        BigInteger[] xArray = {
                BigInteger.valueOf(123),
                BigInteger.valueOf(456),
                BigInteger.valueOf(789),
                BigInteger.valueOf(101112),
                BigInteger.valueOf(131415)
        };

        Element[] XArray = new Element[xArray.length];
        for (int i = 0; i < xArray.length; i++) {
            Element exponent = pairing.getZr().newElement(xArray[i]);
            XArray[i] = g2.powZn(exponent);
        }
        System.out.println("√ HN 私钥 x: " + Arrays.toString(xArray));
        System.out.println("√ HN 公钥 X: " + Arrays.toString(XArray));
        System.out.println();

        // ===== 3. HN 签发用户凭证 =====
        System.out.println("【3. HN 签发用户凭证】");
        BigInteger[] mArray = {
                BigInteger.valueOf(1),            // m1
                BigInteger.valueOf(new Date().getTime() + 30L * 24 * 3600 * 1000), // m2（时间戳）
                BigInteger.valueOf(46000),        // m3
                BigInteger.valueOf(12345678911L)        // m4（MSIN）
        };
        long step3Start = System.currentTimeMillis();

        BBSPlus bbsPlus = new BBSPlus(pairing, g1, g2, xArray, mArray);

        Element sigma = bbsPlus.getSigma();
        Element[] sigmaI = bbsPlus.getSigma_i();
        long step3End = System.currentTimeMillis();

        System.out.println("√ 签名主组件 σ: " + sigma);
        System.out.println("√ 签名辅助组件 σᵢ: " + Arrays.toString(sigmaI));
        System.out.println();

        // ===== 4. HN 生成 Schnorr 知识证明（替代原 ZKP 模拟）=====
        System.out.println("【4. HN 生成 Schnorr 知识证明（验证每个 σ_i）】");

        SchnorrProof[] schnorrProofs = bbsPlus.getSchnorrProofs();
        Element[] sigmaIArray = bbsPlus.getSigma_i(); // σ_i = σ^{x_i}

        boolean allValid = true;
        long step4Start = System.currentTimeMillis();
        Element[] X = bbsPlus.getX();
        for (int i = 0; i < schnorrProofs.length; i++) {
            SchnorrProof proof = schnorrProofs[i];
            Element y = X[i]; // y = g1^{x[i]}
            boolean valid = proof.verify(g1, y, pairing);

            System.out.println("√ Schnorr 证明验证 σ_" + i + ": " + valid);

            if (!valid) {
                allValid = false;
            }
        }
        long step4End = System.currentTimeMillis();

        System.out.println(" 所有 Schnorr 证明验证结果: " + (allValid ? "√ 全部 true" : "X 存在 false"));

        // ===== 5. 模拟 LEA 公钥 h = g1^r_lea =====
        System.out.println("【5. 模拟 LEA 公钥 h】");
        Element r_lea = pairing.getZr().newRandomElement().getImmutable();
        Element h = g1.powZn(r_lea);
        System.out.println("√ LEA 公钥 h (g1^r_lea): " + h);
        System.out.println();

        // ===== 6. 用户 UE：盲化处理，生成 Presentation =====
        System.out.println("【6. 用户盲化与生成 Presentation】");
        UE user = new UE(
                sigma,          // 主签名 σ
                sigmaI,         // 辅助签名 σ_i[]
                g1,             // G1 生成元（传入但不直接使用）
                mArray,         // 用户属性 [m1,m2,m3,m4]
                h,              // LEA 公钥 h
                pairing         //  传入 Pairing 对象，用于生成 r
        );

        // 调用生成 Presentation 对象
        long step6Start = System.currentTimeMillis();
        Presentation presentation = user.generateBlindedPress();
        long step6End = System.currentTimeMillis();

        // 打印 Presentation 内容
        System.out.println("√ 最终 Presentation 对象（用户提交的数据结构）:");
        System.out.println("   - m1 (订阅状态): " + presentation.getM1());
        System.out.println("   - m2 (到期时间戳): " + presentation.getM2());
        System.out.println("   - m3 (HN编号): " + presentation.getM3());
        System.out.println("   - σ′ (盲化主签名): " + presentation.getSigmaPrime());
        System.out.println("   - σ̄ (盲化组合签名): " + presentation.getSigmaBar());
        System.out.println("   - σ̂ᵢ (盲化辅助签名数组): " + Arrays.toString(presentation.getSigmaHat()));
        System.out.println("   - c1 (身份托管密文1): " + presentation.getC1());
        System.out.println("   - c2 (身份托管密文2): " + presentation.getC2());
        System.out.println("   - A (ZKP相关): " + presentation.getA());
        System.out.println("   - B (ZKP相关): " + presentation.getB());
        System.out.println("   - π (ZKP证明): " + presentation.getPi());
        System.out.println();

        // ===== 7. SN 验证 Presentation 并分配 GUTI =====
        System.out.println("【7. SN 验证 Presentation 并分配 GUTI】");
        long step7Start = System.currentTimeMillis();

        // 初始化服务网络 SN（传入已有的 pairing, g1, g2）
        SN serviceNetwork = new SN(initializer.getPairing(), initializer.getG1(), initializer.getG2());

        // 调用验证方法，传入用户生成的 Presentation 对象
        String guti = serviceNetwork.verifyPresentationAndAssignGUTI(presentation);

        if (guti != null) {
            System.out.println("√ 用户认证成功，网络分配的 GUTI 为: " + guti);
        } else {
            System.out.println("X 用户认证失败，未分配 GUTI");
        }
        long step7End = System.currentTimeMillis();

        System.out.println("√ 【流程结束】所有调试信息打印完成，无类型错误！");
        System.out.println();
        stepTimes.put("HN签发用户凭证时间", step3End - step3Start);
        stepTimes.put("UE对HN凭证知识证明时间", step4End - step4Start);
        stepTimes.put("用户盲化与生成Presentation时间", step6End - step6Start);
        stepTimes.put("SN验证Presentation并分配GUTI时间", step7End - step7Start);
        System.out.println("\n=== 各阶段处理时间统计（单位：毫秒 ms） ===");
        for (Map.Entry<String, Long> entry : stepTimes.entrySet()) {
            System.out.printf("%s: %d ms\n", entry.getKey(), entry.getValue());
        }
    }
}