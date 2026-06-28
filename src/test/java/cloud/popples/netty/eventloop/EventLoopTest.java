package cloud.popples.netty.eventloop;

import io.netty.channel.EventLoop;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-16 15:10
 */
@Slf4j
public class EventLoopTest {

    @Test
    public void testNext() {
        int size = 2;
        EventLoopGroup eventLoopGroup = new NioEventLoopGroup(2);
        EventLoop former = eventLoopGroup.next();
        for (int i = 0; i < size - 1; i++) {
            eventLoopGroup.next();
        }
        EventLoop later = eventLoopGroup.next();
        Assert.assertEquals(former, later);
    }

    @Test
    public void testCommit() throws IOException {
        EventLoopGroup eventLoopGroup = new NioEventLoopGroup(2);
        eventLoopGroup.next().submit(() -> {
            try {
                TimeUnit.SECONDS.sleep(1);
                log.debug("child task exec ...");
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        log.debug("main task exec ...");
        System.in.read();
    }

    @Test
    public void testScheduleTask() throws IOException {
        EventLoopGroup eventLoopGroup = new NioEventLoopGroup(2);
        eventLoopGroup.next().scheduleAtFixedRate(() -> log.info("worker 1 working ..."), 0,1, TimeUnit.SECONDS);
        eventLoopGroup.next().scheduleAtFixedRate(() -> log.info("worker 2 working ..."), 1,1, TimeUnit.SECONDS);
        log.debug("main task exec ...");
        System.in.read();
    }

}
