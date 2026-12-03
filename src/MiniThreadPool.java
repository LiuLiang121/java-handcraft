import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 手写线程池（教学版，只保留 3 个参数：核心线程数、队列容量、拒绝策略）
 *
 * 真实 JDK 版 ThreadPoolExecutor 有 7 个参数，这里先砍到 3 个把骨架跑通。
 */
public class MiniThreadPool implements Executor {

    private final int coreSize;                        // 核心线程数 = 常驻工人数
    private final int queueCapacity;                   // 队列能排队多少个任务
    private final BlockingQueue<Runnable> queue;       // 任务队列（阻塞队列）
    private final RejectedExecutionHandler handler;    // 队列满了怎么办

    private final AtomicInteger alive = new AtomicInteger(0);     // 已招了几个工人
    private final AtomicInteger finished = new AtomicInteger(0);  // 干完了几个任务
    private volatile boolean running = true;                       // 池子还开着吗

    public MiniThreadPool(int coreSize, int queueCapacity, RejectedExecutionHandler handler) {
        this.coreSize = coreSize;
        this.queueCapacity = queueCapacity;
        this.queue = new ArrayBlockingQueue<>(queueCapacity);  // 有界队列
        this.handler = handler;
    }

    /** 提交一个任务 */
    @Override
    public void execute(Runnable task) {
        if (!running) {
            handler.rejectedExecution(task, null);
            return;
        }

        // 第 1 步：工人还没招满？招一个，任务直接交给他干
        synchronized (this) {
            if (alive.get() < coreSize) {
                int id = alive.incrementAndGet();
                Thread worker = new Thread(() -> work(task), "worker-" + id);
                worker.start();
                return;
            }
        }

        // 第 2 步：招满了，任务进队列排队
        // 第 3 步：队列也满了（offer 返回 false）→ 触发拒绝策略
        if (!queue.offer(task)) {
            handler.rejectedExecution(task, null);
        }
    }

    /** 工人的一生：先干手里这一单，然后不停从队列取新任务 */
    private void work(Runnable first) {
        Runnable t = first;
        while (running) {
            if (t != null) {
                try {
                    t.run();
                } catch (RuntimeException e) {
                    System.out.println("  [任务异常] " + e);
                }
                finished.incrementAndGet();
            }
            try {
                // poll 最多等 200 毫秒，没有任务就返回 null，循环再来一次
                t = queue.poll(200, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public void shutdown() {
        running = false;
    }

    public int queueSize() {
        return queue.size();
    }

    public int getFinished() {
        return finished.get();
    }

    public int getAlive() {
        return alive.get();
    }
}
