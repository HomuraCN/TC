/**
 * ClassName: RandomZeroToOne
 * Package: PACKAGE_NAME
 * Description:
 *
 * @Author 达尔文的空白格
 * @Create 2026/5/13 14:16
 * @Version 1.0
 */
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class RandomZeroToOne {

    // ============================
    // 只改这里
    // ============================

    // 原始三元背景文件
    static final String INPUT_FILE = "D:\\code\\TC\\src\\main\\java\\datasets\\real\\5.concrete.txt";

    // 修改后保存的新文件
    static final String OUTPUT_FILE = "D:\\code\\TC\\src\\main\\java\\datasets\\random\\update\\realContextUpdateAlgo1.txt";

    // 随机种子。想每次结果不一样，可以改成 System.currentTimeMillis()
    static final long RANDOM_SEED = System.currentTimeMillis();

    // ============================
    // 下面不用改
    // ============================

    public static void main(String[] args) throws IOException {

        ArrayList<Integer> nums = new ArrayList<>();

        try (Scanner sc = new Scanner(new java.io.File(INPUT_FILE))) {
            while (sc.hasNext()) {
                if (sc.hasNextInt()) {
                    nums.add(sc.nextInt());
                } else {
                    sc.next();
                }
            }
        }

        if (nums.size() < 3) {
            throw new IllegalArgumentException("输入文件格式错误：第一行应为 对象数 属性数 条件数。");
        }

        int objectCount = nums.get(0);
        int attributeCount = nums.get(1);
        int conditionCount = nums.get(2);

        int expected = 3 + objectCount * attributeCount * conditionCount;
        if (nums.size() != expected) {
            throw new IllegalArgumentException(
                    "数据数量不匹配。应有 "
                            + (objectCount * attributeCount * conditionCount)
                            + " 个 0/1 数据，但实际读取到 "
                            + (nums.size() - 3)
                            + " 个。"
            );
        }

        int rowLength = attributeCount * conditionCount;
        int[][] data = new int[objectCount][rowLength];

        int idx = 3;
        for (int x = 0; x < objectCount; x++) {
            for (int j = 0; j < rowLength; j++) {
                int v = nums.get(idx++);
                if (v != 0 && v != 1) {
                    throw new IllegalArgumentException("三元背景中只能出现 0 或 1。");
                }
                data[x][j] = v;
            }
        }

        Random random = new Random(RANDOM_SEED);

        int selectedObject = -1;
        int selectedCondition = -1;
        int selectedAttribute = -1;

        int zeroCount = 0;

        // 随机选一个 0，不需要提前保存所有 0 的位置
        for (int x = 0; x < objectCount; x++) {
            for (int c = 0; c < conditionCount; c++) {
                for (int g = 0; g < attributeCount; g++) {

                    int position = c * attributeCount + g;

                    if (data[x][position] == 0) {
                        zeroCount++;

                        // 蓄水池抽样：保证每个 0 被选中的概率相同
                        if (random.nextInt(zeroCount) == 0) {
                            selectedObject = x;
                            selectedCondition = c;
                            selectedAttribute = g;
                        }
                    }
                }
            }
        }

        if (zeroCount == 0) {
            System.out.println("三元背景中没有 0，无法修改。");
            return;
        }

        int changedPosition = selectedCondition * attributeCount + selectedAttribute;
        data[selectedObject][changedPosition] = 1;

        try (PrintWriter out = new PrintWriter(OUTPUT_FILE, "UTF-8")) {
            out.println(objectCount + " " + attributeCount + " " + conditionCount);

            for (int x = 0; x < objectCount; x++) {
                for (int j = 0; j < rowLength; j++) {
                    if (j > 0) {
                        out.print(" ");
                    }
                    out.print(data[x][j]);
                }
                out.println();
            }
        }

        System.out.println("修改完成！");
        System.out.println("原始文件：" + INPUT_FILE);
        System.out.println("新文件：" + OUTPUT_FILE);
        System.out.println();

        System.out.println("被修改的三元关系为：");
        System.out.println(
                "(x" + (selectedObject + 1)
                        + ", g" + (selectedAttribute + 1)
                        + ", c" + (selectedCondition + 1)
                        + ")"
        );

        System.out.println();
        System.out.println(
                "含义：对象 x" + (selectedObject + 1)
                        + " 在条件 c" + (selectedCondition + 1)
                        + " 下的属性 g" + (selectedAttribute + 1)
                        + " 从 0 变成了 1。"
        );
    }
}