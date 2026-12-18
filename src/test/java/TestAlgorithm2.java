import algorithm.*;
import org.junit.jupiter.api.Test;
import utils.Context;
import utils.TriadicConceptGenerator;
import utils.TriadicConceptGenerator1;
import utils.TriadicConceptGenerator2;

import java.util.*;

public class TestAlgorithm2 {
    @Test
    void test(){
        // 1. 初始化原三元背景
        String filePath = "D:\\code\\TC\\src\\main\\java\\datasets\\random\\origin\\randomContext.txt";

        Tradic tradic = null;
        try {
            tradic = File.readFileToTradic(filePath);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 构建 Context
        Context context = new Context();
        context.setObjs_size(tradic.getX());
        context.setAttrs_size(tradic.getAttrsAndCondi_AttrSize());
        context.setAttrs(tradic.getAttrsAndCondi_Attr());
        context.setObjs(tradic.getAttrsAndCondi_Obj());

        // 2. 获取旧概念集合
        System.out.println("Calculate original triadic concepts");
        List<TriadicConcept> oldConcepts = TriadicConceptGenerator.getAllTriadicConcepts(tradic, context);
        System.out.println("Total original triadic concepts: " + oldConcepts.size());

        // 3. 设定新增的三元组 (论文 例3 增加属性5 (1, 5, 1) )
        int newX = 56;
        int newZ = 3;
        System.out.println("\nAdd new Three tuple: include new intend, extend " + newX + ", modus " + newZ);

        long startTime = System.currentTimeMillis();

        // 4. 扩容底层矩阵数据结构 (生成 K+)
        Tradic newTradic = DynamicTriadicUpdater.expandTradicContext(tradic, newX, newZ);

        // 5. 定理4更新概念
        Set<TriadicConcept> finalConcepts = DynamicTriadicUpdater.generateByTheorem4(oldConcepts, tradic, newX, newZ);

        long endTime = System.currentTimeMillis();

        System.out.println("\n--- Class 2.2 situation update completely ---");
        System.out.println("Total newest triadic concepts: " + finalConcepts.size());
        System.out.println("Total time: " + (endTime - startTime) + " ms");

        // 结果输出
//        for (TriadicConcept c : finalConcepts) {
//            System.out.println(c);
//        }
    }

    @Test
    void test1(){
        // 1. 初始化原三元背景
        String filePath = "D:\\code\\TC\\src\\main\\java\\datasets\\random\\origin\\randomContext.txt";

        Tradic tradic = null;
        try {
            tradic = File1.readFileToTradic(filePath);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 构建 Context
        Context context = new Context();
        context.setObjs_size(tradic.getX());
        context.setAttrs_size(tradic.getAttrsAndCondi_AttrSize());
        context.setAttrs(tradic.getAttrsAndCondi_Attr());
        context.setObjs(tradic.getAttrsAndCondi_Obj());

        // 2. 获取旧概念集合
        System.out.println("Calculate original triadic concepts");
        List<TriadicConcept> oldConcepts = TriadicConceptGenerator1.getAllTriadicConcepts(tradic, context);
        System.out.println("Total original triadic concepts: " + oldConcepts.size());

        // 3. 设定新增的三元组 (论文 例3 增加属性5 (1, 5, 1) )
        int newX = 3;
        int newZ = 5;
        System.out.println("\nAdd new Three tuple: include new intend, extend " + newX + ", modus " + newZ);

        long startTime = System.currentTimeMillis();

        // 4. 扩容底层矩阵数据结构 (生成 K+)
        Tradic newTradic = DynamicTriadicUpdater.expandTradicContext(tradic, newX, newZ);

        // 5. 定理4更新概念
        Set<TriadicConcept> finalConcepts = DynamicTriadicUpdater.generateByTheorem4(oldConcepts, tradic, newX, newZ);

        long endTime = System.currentTimeMillis();

        System.out.println("\n--- Class 2.2 situation update completely ---");
        System.out.println("Total newest triadic concepts: " + finalConcepts.size());
        System.out.println("Total time: " + (endTime - startTime) + " ms");

        // 结果输出
//        for (TriadicConcept c : finalConcepts) {
//            System.out.println(c);
//        }
    }

    @Test
    void test2(){
        // 1. 初始化原三元背景
        String filePath = "D:\\code\\TC\\src\\main\\java\\datasets\\random\\origin\\randomContext.txt";

        Tradic tradic = null;
        try {
            tradic = File2.readFileToTradic(filePath);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 构建 Context
        Context context = new Context();
        context.setObjs_size(tradic.getX());
        context.setAttrs_size(tradic.getAttrsAndCondi_AttrSize());
        context.setAttrs(tradic.getAttrsAndCondi_Attr());
        context.setObjs(tradic.getAttrsAndCondi_Obj());

        // 2. 获取旧概念集合
        System.out.println("Calculate original triadic concepts");
        List<TriadicConcept> oldConcepts = TriadicConceptGenerator2.getAllTriadicConcepts(tradic, context);
        System.out.println("Total original triadic concepts: " + oldConcepts.size());

        // 3. 设定新增的三元组 (论文 例3 增加属性5 (1, 5, 1) )
        int newX = 21;
        int newZ = 5;
        System.out.println("\nAdd new Three tuple: include new intend, extend " + newX + ", modus " + newZ);

        long startTime = System.currentTimeMillis();

        // 4. 扩容底层矩阵数据结构 (生成 K+)
        Tradic newTradic = DynamicTriadicUpdater.expandTradicContext(tradic, newX, newZ);

        // 5. 定理4更新概念
        Set<TriadicConcept> finalConcepts = DynamicTriadicUpdater.generateByTheorem4(oldConcepts, tradic, newX, newZ);

        long endTime = System.currentTimeMillis();

        System.out.println("\n--- Class 2.2 situation update completely ---");
        System.out.println("Total newest triadic concepts: " + finalConcepts.size());
        System.out.println("Total time: " + (endTime - startTime) + " ms");

        // 结果输出
//        for (TriadicConcept c : finalConcepts) {
//            System.out.println(c);
//        }
    }
}