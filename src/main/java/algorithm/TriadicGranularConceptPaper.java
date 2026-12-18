package algorithm;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

/**
 * 论文《基于三元粒概念的三元概念获取》的 Java 复现版。
 *
 * 支持三种论文方法：
 *   H13：基于对象-条件三元粒概念的内涵集获取三元概念；
 *   H21：基于属性-对象三元粒概念的方式集获取三元概念；
 *   H32：基于条件-属性三元粒概念的外延集获取三元概念。
 *
 * 默认使用 H21，因为论文第4节以属性-对象三元粒概念为例给出了具体步骤。
 *
 * 输入文件格式：
 *   第一行：对象个数 属性个数 条件个数
 *   后面每一行对应一个对象；
 *   每行共有 属性个数 × 条件个数 个 0/1 数字。
 *
 * 读取顺序：
 *   对每个对象 xi：
 *      c1 下的 g1,g2,...,gm，
 *      c2 下的 g1,g2,...,gm，
 *      ...
 *      ck 下的 g1,g2,...,gm。
 *
 * 编译：
 *   javac -encoding UTF-8 TriadicGranularConceptPaper.java
 *
 * 运行：
 *   java TriadicGranularConceptPaper
 */
public class TriadicGranularConceptPaper {

    // =========================================================
    // 只改这里：输入文件、方法、输出方式
    // =========================================================

    // 如果 txt 和 java 文件在同一个目录，直接写文件名。
    static final String INPUT_FILE = "D:\\code\\TC\\src\\main\\java\\datasets\\random\\update\\randomContextUpdateAlgo2.txt";

    // 如果想写绝对路径，用双反斜杠：
    // static final String INPUT_FILE = "D:\\CDCCL2\\shiyan1-1-10.txt";

    // 可选："H13", "H21", "H32"
    static final String METHOD = "H21";

    // true：只输出数量；false：输出全部三元概念
    static final boolean COUNT_ONLY = true;

    // 留空 "" 表示输出到控制台；写 "result.txt" 表示保存到文件
    static final String OUTPUT_FILE = "";

    // =========================================================
    // 下面一般不用改
    // =========================================================

    static class Concept {
        BitSet X; // 外延：对象集合
        BitSet I; // 内涵：属性集合
        BitSet C; // 方式：条件集合

        Concept(BitSet x, BitSet i, BitSet c) {
            this.X = (BitSet) x.clone();
            this.I = (BitSet) i.clone();
            this.C = (BitSet) c.clone();
        }

        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof Concept)) return false;
            Concept other = (Concept) obj;
            return X.equals(other.X) && I.equals(other.I) && C.equals(other.C);
        }

        @Override
        public int hashCode() {
            return Objects.hash(X, I, C);
        }
    }

    static class PairConcept {
        BitSet A;
        BitSet B;

        PairConcept(BitSet a, BitSet b) {
            this.A = (BitSet) a.clone();
            this.B = (BitSet) b.clone();
        }

        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof PairConcept)) return false;
            PairConcept other = (PairConcept) obj;
            return A.equals(other.A) && B.equals(other.B);
        }

        @Override
        public int hashCode() {
            return Objects.hash(A, B);
        }
    }

    static class TriadicContext {
        int objectCount;
        int attributeCount;
        int conditionCount;

        // relation[x][a][c] = true 表示对象 x 在条件 c 下具有属性 a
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
                    if (sc.hasNextInt()) nums.add(sc.nextInt());
                    else sc.next();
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
                        "输入数据数量不匹配。第一行表示需要 " + (n * m * k)
                                + " 个 0/1 数据，但实际读取到 " + (nums.size() - 3) + " 个。"
                );
            }

            TriadicContext ctx = new TriadicContext(n, m, k);

            int idx = 3;
            for (int x = 0; x < n; x++) {
                for (int c = 0; c < k; c++) {
                    for (int a = 0; a < m; a++) {
                        int v = nums.get(idx++);
                        if (v != 0 && v != 1) {
                            throw new IllegalArgumentException("三元背景中只能出现 0 或 1。");
                        }
                        ctx.relation[x][a][c] = (v == 1);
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

        /** (X × C)^(2)：对象集合 X 与条件集合 C 共同确定的属性集合。 */
        BitSet attrFromXC(BitSet X, BitSet C) {
            BitSet result = new BitSet(attributeCount);
            for (int a = 0; a < attributeCount; a++) {
                boolean ok = true;
                for (int x = X.nextSetBit(0); x >= 0 && ok; x = X.nextSetBit(x + 1)) {
                    for (int c = C.nextSetBit(0); c >= 0; c = C.nextSetBit(c + 1)) {
                        if (!relation[x][a][c]) {
                            ok = false;
                            break;
                        }
                    }
                }
                if (ok) result.set(a);
            }
            return result;
        }

        /** (I × C)^(1)：属性集合 I 与条件集合 C 共同确定的对象集合。 */
        BitSet objFromIC(BitSet I, BitSet C) {
            BitSet result = new BitSet(objectCount);
            for (int x = 0; x < objectCount; x++) {
                boolean ok = true;
                for (int a = I.nextSetBit(0); a >= 0 && ok; a = I.nextSetBit(a + 1)) {
                    for (int c = C.nextSetBit(0); c >= 0; c = C.nextSetBit(c + 1)) {
                        if (!relation[x][a][c]) {
                            ok = false;
                            break;
                        }
                    }
                }
                if (ok) result.set(x);
            }
            return result;
        }

        /** (X × I)^(3)：对象集合 X 与属性集合 I 共同确定的条件集合。 */
        BitSet condFromXI(BitSet X, BitSet I) {
            BitSet result = new BitSet(conditionCount);
            for (int c = 0; c < conditionCount; c++) {
                boolean ok = true;
                for (int x = X.nextSetBit(0); x >= 0 && ok; x = X.nextSetBit(x + 1)) {
                    for (int a = I.nextSetBit(0); a >= 0; a = I.nextSetBit(a + 1)) {
                        if (!relation[x][a][c]) {
                            ok = false;
                            break;
                        }
                    }
                }
                if (ok) result.set(c);
            }
            return result;
        }

        boolean isTriadicConcept(Concept con) {
            return objFromIC(con.I, con.C).equals(con.X)
                    && attrFromXC(con.X, con.C).equals(con.I)
                    && condFromXI(con.X, con.I).equals(con.C);
        }

        /** h13(g,c)：对象-条件三元粒概念。 */
        Concept h13(int x, int c) {
            BitSet XSeed = singleObject(x);
            BitSet CSeed = singleCondition(c);
            BitSet I = attrFromXC(XSeed, CSeed);
            BitSet X = objFromIC(I, CSeed);
            BitSet C = condFromXI(X, I);
            return new Concept(X, I, C);
        }

        /** h21(a,x)：属性-对象三元粒概念。 */
        Concept h21(int a, int x) {
            BitSet C = new BitSet(conditionCount);
            for (int c = 0; c < conditionCount; c++) {
                if (relation[x][a][c]) C.set(c);
            }

            BitSet I = new BitSet(attributeCount);
            for (int aa = 0; aa < attributeCount; aa++) {
                boolean ok = true;
                for (int c = C.nextSetBit(0); c >= 0; c = C.nextSetBit(c + 1)) {
                    if (!relation[x][aa][c]) {
                        ok = false;
                        break;
                    }
                }
                if (ok) I.set(aa);
            }

            BitSet X = objFromIC(I, C);
            return new Concept(X, I, C);
        }

        /** h32(c,a)：条件-属性三元粒概念。 */
        Concept h32(int c, int a) {
            BitSet X = new BitSet(objectCount);
            for (int x = 0; x < objectCount; x++) {
                if (relation[x][a][c]) X.set(x);
            }

            BitSet C = new BitSet(conditionCount);
            for (int cc = 0; cc < conditionCount; cc++) {
                boolean ok = true;
                for (int x = X.nextSetBit(0); x >= 0; x = X.nextSetBit(x + 1)) {
                    if (!relation[x][a][cc]) {
                        ok = false;
                        break;
                    }
                }
                if (ok) C.set(cc);
            }

            BitSet I = attrFromXC(X, C);
            return new Concept(X, I, C);
        }

        LinkedHashSet<Concept> generateH13() {
            LinkedHashSet<Concept> result = new LinkedHashSet<>();
            for (int x = 0; x < objectCount; x++) {
                for (int c = 0; c < conditionCount; c++) {
                    Concept con = h13(x, c);
                    if (isTriadicConcept(con)) result.add(con);
                }
            }
            return result;
        }

        LinkedHashSet<Concept> generateH21() {
            LinkedHashSet<Concept> result = new LinkedHashSet<>();
            for (int x = 0; x < objectCount; x++) {
                for (int a = 0; a < attributeCount; a++) {
                    Concept con = h21(a, x);
                    if (isTriadicConcept(con)) result.add(con);
                }
            }
            return result;
        }

        LinkedHashSet<Concept> generateH32() {
            LinkedHashSet<Concept> result = new LinkedHashSet<>();
            for (int a = 0; a < attributeCount; a++) {
                for (int c = 0; c < conditionCount; c++) {
                    Concept con = h32(c, a);
                    if (isTriadicConcept(con)) result.add(con);
                }
            }
            return result;
        }

        /** H13 方法：先由 H13 的内涵集得到候选内涵集，再在 K13_A2 上生成三元概念。 */
        LinkedHashSet<Concept> conceptsByH13IntentSet() {
            LinkedHashSet<Concept> H13 = generateH13();
            LinkedHashSet<BitSet> intentSeeds = new LinkedHashSet<>();
            for (Concept con : H13) intentSeeds.add((BitSet) con.I.clone());

            LinkedHashSet<BitSet> intentCandidates = intersectionClosure(intentSeeds);
            LinkedHashSet<Concept> result = new LinkedHashSet<>(H13);

            for (BitSet A2 : intentCandidates) {
                LinkedHashSet<PairConcept> binaryConcepts = dyadicConceptsK13(A2);
                for (PairConcept pc : binaryConcepts) {
                    BitSet X = pc.A;
                    BitSet C = pc.B;
                    if (attrFromXC(X, C).equals(A2)) {
                        Concept tri = new Concept(X, A2, C);
                        if (isTriadicConcept(tri)) result.add(tri);
                    }
                }
            }

            addSpecialConcepts(result);
            return filterConcepts(result);
        }

        /** H21 方法：先由 H21 的方式集得到候选方式集，再在 K12_A3 上生成三元概念。 */
        LinkedHashSet<Concept> conceptsByH21ModeSet() {
            LinkedHashSet<Concept> H21 = generateH21();
            LinkedHashSet<BitSet> modeSeeds = new LinkedHashSet<>();
            for (Concept con : H21) modeSeeds.add((BitSet) con.C.clone());

            LinkedHashSet<BitSet> modeCandidates = intersectionClosure(modeSeeds);
            LinkedHashSet<Concept> result = new LinkedHashSet<>(H21);

            for (BitSet A3 : modeCandidates) {
                LinkedHashSet<PairConcept> binaryConcepts = dyadicConceptsK12(A3);
                for (PairConcept pc : binaryConcepts) {
                    BitSet X = pc.A;
                    BitSet I = pc.B;
                    if (condFromXI(X, I).equals(A3)) {
                        Concept tri = new Concept(X, I, A3);
                        if (isTriadicConcept(tri)) result.add(tri);
                    }
                }
            }

            addSpecialConcepts(result);
            return filterConcepts(result);
        }

        /** H32 方法：先由 H32 的外延集得到候选外延集，再在 K23_A1 上生成三元概念。 */
        LinkedHashSet<Concept> conceptsByH32ExtentSet() {
            LinkedHashSet<Concept> H32 = generateH32();
            LinkedHashSet<BitSet> extentSeeds = new LinkedHashSet<>();
            for (Concept con : H32) extentSeeds.add((BitSet) con.X.clone());

            LinkedHashSet<BitSet> extentCandidates = intersectionClosure(extentSeeds);
            LinkedHashSet<Concept> result = new LinkedHashSet<>(H32);

            for (BitSet A1 : extentCandidates) {
                LinkedHashSet<PairConcept> binaryConcepts = dyadicConceptsK23(A1);
                for (PairConcept pc : binaryConcepts) {
                    BitSet I = pc.A;
                    BitSet C = pc.B;
                    if (objFromIC(I, C).equals(A1)) {
                        Concept tri = new Concept(A1, I, C);
                        if (isTriadicConcept(tri)) result.add(tri);
                    }
                }
            }

            addSpecialConcepts(result);
            return filterConcepts(result);
        }

        LinkedHashSet<Concept> generateByMethod(String method) {
            if ("H13".equalsIgnoreCase(method)) return conceptsByH13IntentSet();
            if ("H32".equalsIgnoreCase(method)) return conceptsByH32ExtentSet();
            return conceptsByH21ModeSet();
        }

        LinkedHashSet<Concept> selectedGranularConcepts(String method) {
            if ("H13".equalsIgnoreCase(method)) return generateH13();
            if ("H32".equalsIgnoreCase(method)) return generateH32();
            return generateH21();
        }

        /** K12_A3 = (G,M,Y12_A3) 上的二元概念。枚举属性子集。 */
        LinkedHashSet<PairConcept> dyadicConceptsK12(BitSet A3) {
            LinkedHashSet<PairConcept> result = new LinkedHashSet<>();
            enumerateAttributeSeedForK12(0, new BitSet(attributeCount), A3, result);
            return result;
        }

        void enumerateAttributeSeedForK12(int pos, BitSet ISeed, BitSet A3, LinkedHashSet<PairConcept> result) {
            if (pos == attributeCount) {
                BitSet X = objFromIC(ISeed, A3);
                BitSet I = attrFromXC(X, A3);
                result.add(new PairConcept(X, I));
                return;
            }
            enumerateAttributeSeedForK12(pos + 1, ISeed, A3, result);
            ISeed.set(pos);
            enumerateAttributeSeedForK12(pos + 1, ISeed, A3, result);
            ISeed.clear(pos);
        }

        /** K13_A2 = (G,B,Y13_A2) 上的二元概念。枚举条件子集。 */
        LinkedHashSet<PairConcept> dyadicConceptsK13(BitSet A2) {
            LinkedHashSet<PairConcept> result = new LinkedHashSet<>();
            enumerateConditionSeedForK13(0, new BitSet(conditionCount), A2, result);
            return result;
        }

        void enumerateConditionSeedForK13(int pos, BitSet CSeed, BitSet A2, LinkedHashSet<PairConcept> result) {
            if (pos == conditionCount) {
                BitSet X = objFromIC(A2, CSeed);
                BitSet C = condFromXI(X, A2);
                result.add(new PairConcept(X, C));
                return;
            }
            enumerateConditionSeedForK13(pos + 1, CSeed, A2, result);
            CSeed.set(pos);
            enumerateConditionSeedForK13(pos + 1, CSeed, A2, result);
            CSeed.clear(pos);
        }

        /** K23_A1 = (M,B,Y23_A1) 上的二元概念。枚举条件子集。 */
        LinkedHashSet<PairConcept> dyadicConceptsK23(BitSet A1) {
            LinkedHashSet<PairConcept> result = new LinkedHashSet<>();
            enumerateConditionSeedForK23(0, new BitSet(conditionCount), A1, result);
            return result;
        }

        void enumerateConditionSeedForK23(int pos, BitSet CSeed, BitSet A1, LinkedHashSet<PairConcept> result) {
            if (pos == conditionCount) {
                BitSet I = attrFromXC(A1, CSeed);
                BitSet C = condFromXI(A1, I);
                result.add(new PairConcept(I, C));
                return;
            }
            enumerateConditionSeedForK23(pos + 1, CSeed, A1, result);
            CSeed.set(pos);
            enumerateConditionSeedForK23(pos + 1, CSeed, A1, result);
            CSeed.clear(pos);
        }

        /** 计算集合族在交运算下的闭包，对应 I∩(H13)、M∩(H21)、E∩(H32)。 */
        LinkedHashSet<BitSet> intersectionClosure(LinkedHashSet<BitSet> seeds) {
            LinkedHashSet<BitSet> closure = new LinkedHashSet<>();
            for (BitSet s : seeds) closure.add((BitSet) s.clone());

            boolean changed = true;
            while (changed) {
                changed = false;
                ArrayList<BitSet> list = new ArrayList<>(closure);
                for (int i = 0; i < list.size(); i++) {
                    for (int j = i; j < list.size(); j++) {
                        BitSet inter = (BitSet) list.get(i).clone();
                        inter.and(list.get(j));
                        if (!containsBitSet(closure, inter)) {
                            closure.add(inter);
                            changed = true;
                        }
                    }
                }
            }
            return closure;
        }

        boolean containsBitSet(Collection<BitSet> sets, BitSet target) {
            for (BitSet s : sets) if (s.equals(target)) return true;
            return false;
        }

        void addSpecialConcepts(LinkedHashSet<Concept> result) {
            Concept emptyExtent = new Concept(new BitSet(objectCount), allAttributes(), allConditions());
            if (isTriadicConcept(emptyExtent)) result.add(emptyExtent);

            Concept emptyIntent = new Concept(allObjects(), new BitSet(attributeCount), allConditions());
            if (isTriadicConcept(emptyIntent)) result.add(emptyIntent);

            Concept emptyMode = new Concept(allObjects(), allAttributes(), new BitSet(conditionCount));
            if (isTriadicConcept(emptyMode)) result.add(emptyMode);
        }

        LinkedHashSet<Concept> filterConcepts(LinkedHashSet<Concept> input) {
            LinkedHashSet<Concept> output = new LinkedHashSet<>();
            for (Concept con : input) if (isTriadicConcept(con)) output.add(con);
            return output;
        }

        String formatConcept(Concept con) {
            return "(" + formatSet(con.X, "x") + ", " + formatSet(con.I, "g") + ", " + formatSet(con.C, "c") + ")";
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
                cmp = Integer.compare(a.I.cardinality(), b.I.cardinality());
                if (cmp != 0) return cmp;
                return compareBitSet(a.I, b.I, attributeCount);
            });
            return list;
        }
    }

    static int compareBitSet(BitSet a, BitSet b, int size) {
        for (int i = 0; i < size; i++) {
            boolean av = a.get(i);
            boolean bv = b.get(i);
            if (av != bv) return av ? 1 : -1;
        }
        return 0;
    }

    public static void main(String[] args) throws Exception {
        TriadicContext ctx = TriadicContext.readFromFile(INPUT_FILE);

        long start = System.currentTimeMillis();
        LinkedHashSet<Concept> granular = ctx.selectedGranularConcepts(METHOD);
        LinkedHashSet<Concept> concepts = ctx.generateByMethod(METHOD);
        long end = System.currentTimeMillis();

        PrintWriter out;
        if (OUTPUT_FILE == null || OUTPUT_FILE.trim().isEmpty()) {
            out = new PrintWriter(System.out, true);
        } else {
            out = new PrintWriter(OUTPUT_FILE, "UTF-8");
        }

        out.println("输入文件：" + INPUT_FILE);
        out.println("复现方法：" + METHOD);
        out.println("对象个数：" + ctx.objectCount);
        out.println("属性个数：" + ctx.attributeCount);
        out.println("条件个数：" + ctx.conditionCount);
        out.println("三元粒概念数（去重后）：" + granular.size());
        out.println("三元概念总数：" + concepts.size());
        out.println("运行时间：" + (end - start) + " ms");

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
