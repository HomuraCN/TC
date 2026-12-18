package algorithm;

import utils.Context;
import utils.concept.Concept;

import java.util.*;

import static utils.util.*;


/**
 * @author icecream
 * @create 2024/6/1 11:22
 * 主要时间在属性
 */
    public class Main1 {
        public static long count=1;
    public static void main(String[] args) throws Exception {
        long start = System.currentTimeMillis();
        Tradic tradic = File1.readFileToTradic("D:\\code\\TC\\src\\main\\java\\datasets\\random\\update\\randomContextUpdateAlgo2.txt");
        Context context=new Context();
        context.setObjs(tradic.getObjsAndAttrs_Obj());
        context.setObjs_size(tradic.getZ());
        context.setAttrs(tradic.getObjsAndAttrs_Attr());
        context.setAttrs_size(tradic.getObjsAndAttrs_AttrSize());

        Concept concept=new Concept();
        concept.setExtent(makeSet(context.getObjs_size()));
        concept.setIntent(makeSet(0));
        Map<Integer, BitSet> nj=new HashMap<>();
        Queue<Concept> res=new LinkedList<>();
        InClose3.inClose3_exe(context,concept,1,nj,res);

        Map<BitSet, Set<BitSet>> bitSetSetMap = extendCandidate1.extendCandidateExe(tradic, res);
        for(Map.Entry<BitSet, Set<BitSet>> entry : bitSetSetMap.entrySet()){
            Set<BitSet> set=entry.getValue();
            for(BitSet value : set){
                BitSet setTemp=new BitSet();
                BitSet key=entry.getKey();
                for(int j=value.nextSetBit(0);j>=0;j=value.nextSetBit(j+1)){
                    for(int i=key.nextSetBit(0);i>=0;i=key.nextSetBit(i+1)){
                        int num=(j-1)*tradic.getZ()+i;
                        if(setTemp.cardinality()==0){
                            setTemp=tradic.getObjsAndCondi_Attr().get(num);
                        }else {
                            BitSet temp = tradic.getObjsAndCondi_Attr().get(num);
                            setTemp=intersection(temp,setTemp);
                        }
                    }
                }
                BitSet setTemp1=new BitSet();
                for(int i=value.nextSetBit(0);i>=0;i=value.nextSetBit(i+1)){
                    for(int j=setTemp.nextSetBit(0);j>=0;j=setTemp.nextSetBit(j+1)){
                        int num=(i-1)*tradic.getY()+j;
                        if(setTemp1.cardinality()==0){
                            setTemp1=tradic.getObjsAndAttrs_Attr().get(num);
                        }else{
                            BitSet temp=tradic.getObjsAndAttrs_Attr().get(num);
                            setTemp1=intersection(temp,setTemp1);
                        }
                    }
                }
                if(isEqual(setTemp1,key)){
                    System.out.println(value+" "+setTemp+" "+key + " id:" +(count++));
                }
            }
        }
        System.out.println("消耗时间"+(System.currentTimeMillis()-start));
    }
}
