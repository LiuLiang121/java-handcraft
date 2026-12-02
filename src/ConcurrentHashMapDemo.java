import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

public class ConcurrentHashMapDemo {

    static final int THREADS = 100;    // 100 个线程
    static final int PER_THREAD = 1000; // 每个线程放 1000 个

    public static void main(String[] args) throws Exception {
        ConcurrentHashMap<Integer, Integer> map = new ConcurrentHashMap<>();

        // 发令枪：让 100 个线程同时起跑，这样冲突才真实
        CountDownLatch start = new CountDownLatch(1);
        // 终点线：线程全部干完才继续往下走
        CountDownLatch done = new CountDownLatch(THREADS);

        for (int t = 0; t < THREADS; t++) {
            final int tid = t;   // 必须复制一份！lambda 只能捕获"不会变"的变量
            new Thread(() -> {
                try {
                    start.await();          // 等发令枪
                    for (int i = 0; i < PER_THREAD; i++) {
                        int key = tid * PER_THREAD + i;   // 每个线程的 key 区间不重叠
                        map.put(key, key);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();  // 恢复中断标记，规范写法
                } finally {
                    done.countDown();       // 不管成功失败都要报到
                }
            }).start();
        }

        long begin = System.currentTimeMillis();
        start.countDown();      // 发令！
        done.await();           // 等所有人跑完
        long cost = System.currentTimeMillis() - begin;

        System.out.println("期望条数: " + (THREADS * PER_THREAD));
        System.out.println("实际条数: " + map.size());
        System.out.println("一致: " + (map.size() == THREADS * PER_THREAD));
        System.out.println("耗时: " + cost + " ms");
    }
}