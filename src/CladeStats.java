/**
 * CladeStats (S10 — Implementación propia):

     Rol: Asociar cardinalidades y contar patrones de columnas por conjunto de hojas (countMembers).

     Qué necesita: Estructuras Map y Set propias (por ejemplo, tabla hash con encadenamiento o set ordenado sobre AVL propio) que distingan taxones por su id único aunque tengan la misma secuencia de ADN.
 */
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;

public class CladeStats {
    public  int countMenbers(Set<Integer> clade){
        return clade==null ? 0:clade.size();
    }

    public int countColumnPatterns(String[] sequences, Set<Integer> menbers){
        if (sequences==null || menbers==null) return 0;

        Set<String> patterns=new HashSet<>();
        for (int m : menbers) {
            if (m>=0 && m<sequences.length) {
                patterns.add(sequences[m]);
            }
        }
        return patterns.size();
    }

    static Map<String, Integer> frequencies(String[] words) {
        Map<String,Integer> freq=new LinkedHashMap<>();
        for (String w : words) {
            freq.merge(w, 1, Integer::sum);
        }
        return freq;
    }

    static String mostFrequent(Map<String, Integer> frequencies) {
        String best = null;
        int bestCount = -1;
        for (Map.Entry<String, Integer> entry : frequencies.entrySet()) {
            if (entry.getValue() > bestCount) {
                best = entry.getKey();
                bestCount = entry.getValue();
            }
        }
        return best;
    }

    static Integer firstDuplicate(int[] values) {
        Set<Integer> seen=new HashSet<>();
        for (int value : values) {
            if (!seen.add(value)) return value;
        }
        return null;
    }

    static Set<Integer> uniqueSorted(int[] values) {
        Set<Integer> result = new TreeSet<>();
        for (int value : values) result.add(value);
        return result;
    }

    static String chooseImplementation(boolean needsOrder, boolean needsMinimum) {
        if (needsOrder || needsMinimum) return "TreeSet, árbol balanceado";
        return "HashSet, tabla hash";
    }
}
