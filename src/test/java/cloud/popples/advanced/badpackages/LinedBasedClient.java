package cloud.popples.advanced.badpackages;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import java.io.File;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-23 09:02
 */

public class LinedBasedClient {

    private static byte [] generateMsg(int maxLength, char content, int length) {
        byte[] result = new byte[maxLength];
        for (int i = 0; i < maxLength; i++) {
            if (i < length - 1) {
                result[i] = (byte) content;
            } else if (i == length - 1) {
                result[i] = (byte) '\n';
                break;
            }
        }
        return Arrays.copyOf(result, length);
    }

    private static int randomInt(int max) {
        return (int) (Math.random() * max + 1);
    }

    public static void main(String[] args) {
        NioEventLoopGroup group = new NioEventLoopGroup();
        try {
            new Bootstrap()
                .group(group)
                .channel(NioSocketChannel.class)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) throws Exception {
                        ch.pipeline().addLast(new ChannelInboundHandlerAdapter() {
                            @Override
                            public void channelActive(ChannelHandlerContext ctx) throws Exception {
                                ByteBuf buffer = ctx.alloc().buffer(2048);
                                for (char j = 'a'; j < 'i'; j++) {
                                    buffer.writeBytes(generateMsg(16, j, randomInt(10) + 1));
                                }
//                                buffer.writeBytes("fadsfad\ndfwfewg\nfwef\n".getBytes(StandardCharsets.UTF_8));
                                ctx.writeAndFlush(buffer);
                            }
                        });
                    }
                })
                .connect(new InetSocketAddress("127.0.0.1", 8080))
                .sync()
                .channel().closeFuture().sync();
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            group.shutdownGracefully();
        }
    }

}
