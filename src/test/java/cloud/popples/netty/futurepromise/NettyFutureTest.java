package cloud.popples.netty.futurepromise;

import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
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
public class NettyFutureTest {

    private String CONTENT = "content";
    private final CountDownLatch latch = new CountDownLatch(1);

    @Test
    public void testFuture() throws IOException, InterruptedException {
        EventLoopGroup group = new NioEventLoopGroup(2);
        Future<String> future = group.next().submit(() -> {
            TimeUnit.SECONDS.sleep(1);
            log.debug("execute in thread");
            return CONTENT;
        });
//        log.debug("result : {}", future.sync().getNow());
        future.addListener(new GenericFutureListener<Future<? super String>>() {
            @Override
            public void operationComplete(Future<? super String> future) throws Exception {
                Object now = future.getNow();
                log.debug("result : {}", now);
                Assert.assertEquals(CONTENT, now);
                latch.countDown();
            }
        });
        log.debug("execute in main");
        latch.await();

    }

}
