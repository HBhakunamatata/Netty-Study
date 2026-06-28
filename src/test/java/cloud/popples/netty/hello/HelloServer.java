package cloud.popples.netty.hello;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.util.NettyRuntime;
import lombok.extern.slf4j.Slf4j;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-16 12:52
 */
@Slf4j
public class HelloServer {

    public static void main(String[] args) {
        System.out.println(NettyRuntime.availableProcessors());
        new ServerBootstrap()
            // group = boss + worker 多线程
            .group(new NioEventLoopGroup())
            .channel(NioServerSocketChannel.class)
            // channel建立连接时 通过ChannelInitializer初始化时添加 worker 线程的处理逻辑
            .childHandler(new ChannelInitializer<SocketChannel> () {
                @Override
                protected void initChannel(SocketChannel ch) throws Exception {
                    ch.pipeline().addLast(new StringDecoder());
                    ch.pipeline().addLast(new ChannelInboundHandlerAdapter() {
                        public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
                            log.info("{}", msg);
                        }
                    });
                }
            })
            .bind(8080);
    }

}
