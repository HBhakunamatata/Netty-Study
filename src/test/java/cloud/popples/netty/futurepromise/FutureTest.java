package cloud.popples.netty.futurepromise;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-18 13:05
 */
@Slf4j
public class FutureTest {

    private String CONTENT = "content";

    @Test
    public void testFutureResult() throws ExecutionException, InterruptedException {
        ExecutorService threadPool = Executors.newFixedThreadPool(2);
        Future<String> futureResult = threadPool.submit(() -> {
            TimeUnit.SECONDS.sleep(1);
            log.info("execute in thread pool");
            return CONTENT;
        });
        log.info("execute in main thread");
        log.info("future result {}", futureResult.get());
        Assert.assertEquals(CONTENT, futureResult.get());
    }

}
