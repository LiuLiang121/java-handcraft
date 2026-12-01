public class MyArrayListDemo {
    public static void main(String[] args) {
        MyArrayList<Integer> list = new MyArrayList<>();
        for (int i = 0; i < 40; i++) {
            list.add(i);
        }
        System.out.println("size=" + list.size() + ", capacity=" + list.capacity());

        System.out.println("get(39) = " + list.get(39));
        try {
            list.get(100);
        } catch (IndexOutOfBoundsException e) {
            System.out.println("越界检查生效: " + e.getMessage());
        }
        System.out.println("测试 get(45)：");
        try {
            list.get(45);
            System.out.println("  ❌ 没抛异常，说明缺 size 检查");
        } catch (IndexOutOfBoundsException e) {
            System.out.println("  ✅ 正确拦截: " + e.getMessage());
        }

    }
}