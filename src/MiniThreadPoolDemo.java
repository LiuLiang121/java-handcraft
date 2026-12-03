import java.util.concurrent.RejectedExecutionHandler;

public class MiniThreadPoolDemo {

    public static void main(String[] args) throws Exception {

        // 拒绝策略：队列满了，就打印一句然后丢掉这个任务
        RejectedExecutionHandler myHandler =
                (r, executor) -> System.out.println("  [拒绝] 队列满了，这个任务被丢弃");

        // 2 个工人、队列最多排 3 个
        MiniThreadPool pool = new MiniThreadPool(2, 3, myHandler);

        System.out.println("提交 10 个任务（工人 2 个，队列 3 个）");
        for (int i = 1; i <= 10; i++) {
            final int no = i;
            pool.execute(() -> {
                System.out.println("  任务 " + no + " 开始 by " + Thread.currentThread().getName());
                sleep(300);   // 每个任务干 0.3 秒
                System.out.println("  任务 " + no + " 结束");
            });
        }

        // 等所有任务干完（2 个工人 × 0.3 秒 × 几轮）
        Thread.sleep(1000);

        System.out.println("---- 结果 ----");
        System.out.println("招到的工人数: " + pool.getAlive());
        System.out.println("执行完的任务: " + pool.getFinished());
        System.out.println("队列里还剩: " + pool.queueSize());
        pool.shutdown();
    }

    static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
