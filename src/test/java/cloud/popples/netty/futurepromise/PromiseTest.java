package cloud.popples.netty.futurepromise;

import io.netty.channel.EventLoop;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.IoEventLoop;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.util.concurrent.DefaultPromise;
import io.netty.util.concurrent.Promise;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-18 13:53
 */
@Slf4j
public class PromiseTest {

    @Test
    public void testSuccess() throws ExecutionException, InterruptedException {
        EventLoopGroup group = new NioEventLoopGroup();
        EventLoop eventLoop = group.next();
        DefaultPromise<Integer> promise = new DefaultPromise(eventLoop);

        new Thread(() -> {
            try {
                TimeUnit.SECONDS.sleep(1);
                log.info("execute in thread");
                promise.setSuccess(1);
                TimeUnit.SECONDS.sleep(5);
            } catch (Exception e) {
                e.printStackTrace();
                promise.setFailure(e);
            }
        }).start();
        log.info("execute in main");
        log.info("promise is {}", promise.get());
        Assert.assertEquals(1, promise.get().intValue());
//        group.shutdownGracefully();
    }

    @Test
    public void testFailure() throws ExecutionException, InterruptedException {
        EventLoopGroup group = new NioEventLoopGroup();
        EventLoop eventLoop = group.next();
        DefaultPromise<Integer> promise = new DefaultPromise(eventLoop);

        new Thread(() -> {
            try {
                TimeUnit.SECONDS.sleep(1);
                log.info("execute in thread");
                int i = 1/ 0;
                promise.setSuccess(1);
            } catch (Exception e) {
                e.printStackTrace();
                promise.setFailure(e);
            }
        }).start();
        log.info("execute in main");
//        log.info("promise is {}", promise.get());
        Assert.assertThrows(ExecutionException.class, promise::get);
//        group.shutdownGracefully();
    }

}
