package cloud.popples.netty.channelfuture;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.string.StringEncoder;
import lombok.extern.slf4j.Slf4j;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-17 13:34
 */
@Slf4j
public class ConnectProblemClient {

    public static void main(String[] args) throws InterruptedException {
        new Bootstrap()
            .group(new NioEventLoopGroup())
            .channel(NioSocketChannel.class)
            .handler(new ChannelInitializer<SocketChannel>() {

                @Override
                protected void initChannel(SocketChannel ch) throws Exception {
                    ch.pipeline().addLast(new StringEncoder());
//                    ch.pipeline().addLast(new LoggingHandler());
                }
            })
            .connect("localhost", 8080)

            // connect是异步非阻塞方法，需要在建立连接时阻塞住才能防止代码提前执行
//            .sync()
//            .channel()
//            .writeAndFlush("resolve problem when channel connecting");

            // 注册监听器，由NioEventLoopGroup的线程异步执行监听器代码
            .addListener(new ChannelFutureListener() {
                @Override
                public void operationComplete(ChannelFuture channelFuture) throws Exception {
                    log.info("before sending message");
                    Channel channel = channelFuture.channel();
                    channel.writeAndFlush("resolve problem when channel connecting");
                }
            });
    }

}
