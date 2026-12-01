import java.util.HashMap;

class BadKey {
    int id;
    BadKey(int id) { this.id = id; }
    @Override public int hashCode() { return 1; }      // 全部冲突
    @Override public boolean equals(Object o) {
        return o instanceof BadKey && ((BadKey) o).id == id;
    }
}

public class HashMapDemo {
    public static void main(String[] args) throws Exception {
        HashMap<BadKey, Integer> map = new HashMap<>();
        for (int i = 0; i < 20; i++) {
            map.put(new BadKey(i), i);
            System.out.println("put " + (i + 1) + " 次，table.length=" + tableLength(map));
            // 看 1 号桶里现在挂的是什么类型的节点
            java.lang.reflect.Field f = HashMap.class.getDeclaredField("table");
            f.setAccessible(true);
            Object[] table = (Object[]) f.get(map);
            Object bucket = table[1];                              // 所有 key 的 hash 都是 1，桶下标 = 1
            System.out.println("桶类型: " + bucket.getClass().getName());
        }
    }

    // 反射偷看 table 长度（实验用，理解原理为主）
    static int tableLength(HashMap<?, ?> map) throws Exception {
        var f = HashMap.class.getDeclaredField("table");
        f.setAccessible(true);
        Object[] t = (Object[]) f.get(map);
        return t == null ? 0 : t.length;
    }
}



