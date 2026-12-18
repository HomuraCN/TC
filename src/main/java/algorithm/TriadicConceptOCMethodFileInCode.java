package algorithm;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

/**
 * 论文《三元概念的一种构造方法》的 Java 复现版。
 *
 * 本版特点：
 * 1. 数据集文件路径直接写在代码里；
 * 2. 你以后换数据集，只需要改 INPUT_FILE；
 * 3. 输入文件格式仍然是：
 *      第一行：对象个数 属性个数 条件个数
 *      后面每一行对应一个对象；
 *      每行共有 属性个数 × 条件个数 个 0/1 数字。
 *
 * 读取顺序：
 * 对每个对象 xi：
 *      c1 下的 g1,g2,...,gm，
 *      c2 下的 g1,g2,...,gm，
 *      ...
 *      ck 下的 g1,g2,...,gm。
 *
 * 编译：
 *      javac -encoding UTF-8 TriadicConceptOCMethodFileInCode.java
 *
 * 运行：
 *      java TriadicConceptOCMethodFileInCode
 */
public class TriadicConceptOCMethodFileInCode {

    // =========================================================
    // 只改这里：把你的输入文件名或完整路径写到这里
    // =========================================================

    // 如果 txt 和 java 文件在同一个目录，直接写文件名即可。
    static final String INPUT_FILE = "D:\\code\\TC\\src\\main\\java\\datasets\\random\\update\\randomContextUpdateAlgo2.txt";

    // 如果你想写绝对路径，用双反斜杠，例如：
    // static final String INPUT_FILE = "D:\\CDCCL2\\shiyan1-1-10.txt";

    // 是否只输出概念数量。true = 只输出数量；false = 输出全部三元概念。
    static final boolean COUNT_ONLY = true;

    // 结果输出文件。留空 "" 表示输出到控制台。
    static final String OUTPUT_FILE = "";

    // 例如输出到文件：
    // static final String OUTPUT_FILE = "result.txt";

    // =========================================================
    // 下面一般不用改
    // =========================================================

    static class Concept {
        BitSet X; // 外延，对象集合
        BitSet B; // 内涵，属性集合
        BitSet C; // 方式，条件集合

        Concept(BitSet x, BitSet b, BitSet c) {
            this.X = (BitSet) x.clone();
            this.B = (BitSet) b.clone();
            this.C = (BitSet) c.clone();
        }

        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof Concept)) {
                return false;
            }
            Concept other = (Concept) obj;
            return X.equals(other.X) && B.equals(other.B) && C.equals(other.C);
        }

        @Override
        public int hashCode() {
            return Objects.hash(X, B, C);
        }
    }

    static class TriadicContext {
        int objectCount;
        int attributeCount;
        int conditionCount;

        // relation[x][g][c] = true 表示 (x,g,c) 属于三元关系 Y
        boolean[][][] relation;

        TriadicContext(int objectCount, int attributeCount, int conditionCount) {
            this.objectCount = objectCount;
            this.attributeCount = attributeCount;
            this.conditionCount = conditionCount;
            this.relation = new boolean[objectCount][attributeCount][conditionCount];
        }

        static TriadicContext readFromFile(String filePath) throws IOException {
            ArrayList<Integer> nums = new ArrayList<>();

            try (Scanner sc = new Scanner(new java.io.File(filePath))) {
                while (sc.hasNext()) {
                    if (sc.hasNextInt()) {
                        nums.add(sc.nextInt());
                    } else {
                        sc.next();
                    }
                }
            }

            if (nums.size() < 3) {
                throw new IllegalArgumentException("输入文件至少需要三个数字：对象数 属性数 条件数。");
            }

            int n = nums.get(0);
            int m = nums.get(1);
            int k = nums.get(2);

            int expected = 3 + n * m * k;
            if (nums.size() != expected) {
                throw new IllegalArgumentException(
                        "输入数据数量不匹配。第一行表示需要 "
                                + (n * m * k)
                                + " 个 0/1 数据，但实际读取到 "
                                + (nums.size() - 3)
                                + " 个。"
                );
            }

            TriadicContext ctx = new TriadicContext(n, m, k);

            int idx = 3;
            for (int x = 0; x < n; x++) {
                for (int c = 0; c < k; c++) {
                    for (int g = 0; g < m; g++) {
                        int v = nums.get(idx++);
                        if (v != 0 && v != 1) {
                            throw new IllegalArgumentException("三元背景中只能出现 0 或 1。");
                        }
                        ctx.relation[x][g][c] = (v == 1);
                    }
                }
            }

            return ctx;
        }

        BitSet allObjects() {
            BitSet s = new BitSet(objectCount);
            s.set(0, objectCount);
            return s;
        }

        BitSet allAttributes() {
            BitSet s = new BitSet(attributeCount);
            s.set(0, attributeCount);
            return s;
        }

        BitSet allConditions() {
            BitSet s = new BitSet(conditionCount);
            s.set(0, conditionCount);
            return s;
        }

        BitSet singleObject(int x) {
            BitSet s = new BitSet(objectCount);
            s.set(x);
            return s;
        }

        BitSet singleCondition(int c) {
            BitSet s = new BitSet(conditionCount);
            s.set(c);
            return s;
        }

        /**
         * (X × C)^(2)
         * 给定对象集合 X 和条件集合 C，求 X 中所有对象在 C 中所有条件下共同具有的属性集合。
         */
        BitSet attrFromXC(BitSet X, BitSet C) {
            BitSet result = new BitSet(attributeCount);

            for (int g = 0; g < attributeCount; g++) {
                boolean ok = true;

                for (int x = X.nextSetBit(0); x >= 0 && ok; x = X.nextSetBit(x + 1)) {
                    for (int c = C.nextSetBit(0); c >= 0; c = C.nextSetBit(c + 1)) {
                        if (!relation[x][g][c]) {
                            ok = false;
                            break;
                        }
                    }
                }

                if (ok) {
                    result.set(g);
                }
            }

            return result;
        }

        /**
         * (B × C)^(1)
         * 给定属性集合 B 和条件集合 C，求在 C 中所有条件下共同具有 B 中属性的对象集合。
         */
        BitSet objFromBC(BitSet B, BitSet C) {
            BitSet result = new BitSet(objectCount);

            for (int x = 0; x < objectCount; x++) {
                boolean ok = true;

                for (int g = B.nextSetBit(0); g >= 0 && ok; g = B.nextSetBit(g + 1)) {
                    for (int c = C.nextSetBit(0); c >= 0; c = C.nextSetBit(c + 1)) {
                        if (!relation[x][g][c]) {
                            ok = false;
                            break;
                        }
                    }
                }

                if (ok) {
                    result.set(x);
                }
            }

            return result;
        }

        /**
         * (X × B)^(3)
         * 给定对象集合 X 和属性集合 B，求使 X 中对象都具有 B 中属性的条件集合。
         */
        BitSet condFromXB(BitSet X, BitSet B) {
            BitSet result = new BitSet(conditionCount);

            for (int c = 0; c < conditionCount; c++) {
                boolean ok = true;

                for (int x = X.nextSetBit(0); x >= 0 && ok; x = X.nextSetBit(x + 1)) {
                    for (int g = B.nextSetBit(0); g >= 0; g = B.nextSetBit(g + 1)) {
                        if (!relation[x][g][c]) {
                            ok = false;
                            break;
                        }
                    }
                }

                if (ok) {
                    result.set(c);
                }
            }

            return result;
        }

        /**
         * 对象-条件三元概念 b13(g,c)。
         */
        Concept objectConditionalConcept(int x, int c) {
            BitSet XSeed = singleObject(x);
            BitSet CSeed = singleCondition(c);

            BitSet B = attrFromXC(XSeed, CSeed);
            BitSet X = objFromBC(B, CSeed);
            BitSet C = condFromXB(X, B);

            return new Concept(X, B, C);
        }

        /**
         * 论文中的 ∨OC 运算。
         */
        Concept veeOC(BitSet A, BitSet CSeed) {
            BitSet B2 = attrFromXC(A, CSeed);
            BitSet B3 = condFromXB(A, B2);
            BitSet B1 = objFromBC(B2, B3);

            return new Concept(B1, B2, B3);
        }

        /**
         * 判断是否满足三元概念的三个闭包条件。
         */
        boolean isConcept(Concept con) {
            return objFromBC(con.B, con.C).equals(con.X)
                    && attrFromXC(con.X, con.C).equals(con.B)
                    && condFromXB(con.X, con.B).equals(con.C);
        }

        /**
         * 生成所有对象-条件三元概念 OC = {b13(g,c) | g∈K1, c∈K3}。
         */
        LinkedHashSet<Concept> generateObjectConditionalConcepts() {
            LinkedHashSet<Concept> oc = new LinkedHashSet<>();

            for (int x = 0; x < objectCount; x++) {
                for (int c = 0; c < conditionCount; c++) {
                    Concept con = objectConditionalConcept(x, c);
                    if (isConcept(con)) {
                        oc.add(con);
                    }
                }
            }

            return oc;
        }

        /**
         * 生成三元概念。
         *
         * 论文理论上可由 ∨OC{b13(g,c) | (g,c)∈A×C} 生成。
         * 直接枚举 A⊆K1 在对象数较大时不可行。
         *
         * 这里枚举属性种子 BSeed 和条件种子 CSeed 做闭包生成，
         * 与论文三元闭包结果等价，且适合对象数较大的背景。
         */
        LinkedHashSet<Concept> generateTriadicConcepts() {
            LinkedHashSet<Concept> result = new LinkedHashSet<>();

            // 先加入所有对象-条件三元概念。
            result.addAll(generateObjectConditionalConcepts());

            // 枚举非空条件子集和属性子集，生成其余三元概念。
            BitSet currentC = new BitSet(conditionCount);
            enumerateConditionSeeds(0, currentC, result);

            // 补充三类空集相关特殊概念。
            addSpecialConcepts(result);

            // 保险过滤：只保留真正满足三元闭包条件的概念。
            LinkedHashSet<Concept> filtered = new LinkedHashSet<>();
            for (Concept con : result) {
                if (isConcept(con)) {
                    filtered.add(con);
                }
            }

            return filtered;
        }

        void enumerateConditionSeeds(int pos, BitSet currentC, LinkedHashSet<Concept> result) {
            if (pos == conditionCount) {
                if (!currentC.isEmpty()) {
                    BitSet currentB = new BitSet(attributeCount);
                    enumerateAttributeSeeds(0, currentB, currentC, result);
                }
                return;
            }

            enumerateConditionSeeds(pos + 1, currentC, result);

            currentC.set(pos);
            enumerateConditionSeeds(pos + 1, currentC, result);
            currentC.clear(pos);
        }

        void enumerateAttributeSeeds(int pos, BitSet currentB, BitSet currentC, LinkedHashSet<Concept> result) {
            if (pos == attributeCount) {
                BitSet CSeed = (BitSet) currentC.clone();
                BitSet BSeed = (BitSet) currentB.clone();

                BitSet X = objFromBC(BSeed, CSeed);
                BitSet B = attrFromXC(X, CSeed);
                BitSet C = condFromXB(X, B);

                result.add(new Concept(X, B, C));
                return;
            }

            enumerateAttributeSeeds(pos + 1, currentB, currentC, result);

            currentB.set(pos);
            enumerateAttributeSeeds(pos + 1, currentB, currentC, result);
            currentB.clear(pos);
        }

        void addSpecialConcepts(LinkedHashSet<Concept> result) {
            Concept emptyExtent = new Concept(new BitSet(objectCount), allAttributes(), allConditions());
            if (isConcept(emptyExtent)) {
                result.add(emptyExtent);
            }

            Concept emptyIntent = new Concept(allObjects(), new BitSet(attributeCount), allConditions());
            if (isConcept(emptyIntent)) {
                result.add(emptyIntent);
            }

            Concept emptyModus = new Concept(allObjects(), allAttributes(), new BitSet(conditionCount));
            if (isConcept(emptyModus)) {
                result.add(emptyModus);
            }
        }

        String formatConcept(Concept con) {
            return "("
                    + formatSet(con.X, "x")
                    + ", "
                    + formatSet(con.B, "g")
                    + ", "
                    + formatSet(con.C, "c")
                    + ")";
        }

        String formatSet(BitSet set, String prefix) {
            ArrayList<String> list = new ArrayList<>();

            for (int i = set.nextSetBit(0); i >= 0; i = set.nextSetBit(i + 1)) {
                list.add(prefix + (i + 1));
            }

            return "{" + String.join(", ", list) + "}";
        }

        ArrayList<Concept> sortedConcepts(Collection<Concept> concepts) {
            ArrayList<Concept> list = new ArrayList<>(concepts);

            list.sort((a, b) -> {
                int cmp;

                cmp = Integer.compare(a.X.cardinality(), b.X.cardinality());
                if (cmp != 0) return cmp;

                cmp = compareBitSet(a.X, b.X, objectCount);
                if (cmp != 0) return cmp;

                cmp = Integer.compare(a.C.cardinality(), b.C.cardinality());
                if (cmp != 0) return cmp;

                cmp = compareBitSet(a.C, b.C, conditionCount);
                if (cmp != 0) return cmp;

                cmp = Integer.compare(a.B.cardinality(), b.B.cardinality());
                if (cmp != 0) return cmp;

                return compareBitSet(a.B, b.B, attributeCount);
            });

            return list;
        }
    }

    static int compareBitSet(BitSet a, BitSet b, int size) {
        for (int i = 0; i < size; i++) {
            boolean av = a.get(i);
            boolean bv = b.get(i);

            if (av != bv) {
                return av ? 1 : -1;
            }
        }

        return 0;
    }

    public static void main(String[] args) throws Exception {
        TriadicContext ctx = TriadicContext.readFromFile(INPUT_FILE);

        long start = System.currentTimeMillis();

        LinkedHashSet<Concept> oc = ctx.generateObjectConditionalConcepts();
        LinkedHashSet<Concept> concepts = ctx.generateTriadicConcepts();

        long end = System.currentTimeMillis();

        PrintWriter out;
        if (OUTPUT_FILE == null || OUTPUT_FILE.trim().isEmpty()) {
            out = new PrintWriter(System.out, true);
        } else {
            out = new PrintWriter(OUTPUT_FILE, "UTF-8");
        }

        out.println("输入文件：" + INPUT_FILE);
        out.println("objects number:" + ctx.objectCount);
        out.println("attribute number:" + ctx.attributeCount);
        out.println("condition number:" + ctx.conditionCount);
        out.println("对象-条件三元概念数（去重后）：" + oc.size());
        out.println("triadic concept number" + concepts.size());
        out.println("runtime:" + (end - start) + " ms");

        if (!COUNT_ONLY) {
            out.println();
            out.println("三元概念如下：");

            ArrayList<Concept> sorted = ctx.sortedConcepts(concepts);
            for (int i = 0; i < sorted.size(); i++) {
                out.printf("%05d. %s%n", i + 1, ctx.formatConcept(sorted.get(i)));
            }
        }

        if (OUTPUT_FILE != null && !OUTPUT_FILE.trim().isEmpty()) {
            out.close();
            System.out.println("结果已保存到：" + OUTPUT_FILE);
        }
    }
}
