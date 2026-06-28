package cloud.popples.advanced.protocol;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.logging.LoggingHandler;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-23 16:07
 */
@Slf4j
public class RedisClient {

    private static final byte [] LINE = {13, 10};

    /**
       向redis发送这样的一条命令：set name zhangsan
       redis将上面的一条命令看做数组，依次发送下面的内容
            1. 规定*号后面的就是数组元素的个数
                *3：元素的个数为3
            2. 发送每个命令每个键值的长度，多个命令之间使用回车+换行进行分隔
                $3： set命令是三个字节
                set
                $4： key的长度是四个字节
                name
                $8： value的长度是八个字节
                zhangsan
      下面演示的客户端怎么发送：
     */
    public static void main(String[] args) {
        try {
            new Bootstrap()
                .group(new NioEventLoopGroup())
                .channel(NioSocketChannel.class)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) throws Exception {
                        ch.pipeline().addLast(new LoggingHandler());
                        ch.pipeline().addLast(new ChannelInboundHandlerAdapter() {
                            @Override
                            public void channelActive(ChannelHandlerContext ctx) throws Exception {
                                ByteBuf buffer = ctx.alloc().buffer();
                                buffer.writeBytes("*3".getBytes(StandardCharsets.UTF_8));
                                buffer.writeBytes(LINE);
                                buffer.writeBytes("$3".getBytes(StandardCharsets.UTF_8));
                                buffer.writeBytes(LINE);
                                buffer.writeBytes("set".getBytes(StandardCharsets.UTF_8));
                                buffer.writeBytes(LINE);
                                buffer.writeBytes("$4".getBytes(StandardCharsets.UTF_8));
                                buffer.writeBytes(LINE);
                                buffer.writeBytes("name".getBytes(StandardCharsets.UTF_8));
                                buffer.writeBytes(LINE);
                                buffer.writeBytes("$8".getBytes(StandardCharsets.UTF_8));
                                buffer.writeBytes(LINE);
                                buffer.writeBytes("zhangsan".getBytes(StandardCharsets.UTF_8));
                                buffer.writeBytes(LINE);
                                ctx.writeAndFlush(buffer);
                            }
                        });
                    }
                })
                .connect(new InetSocketAddress("127.0.0.1", 6379))
                .sync().channel().closeFuture().sync();
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {

        }
    }
}
