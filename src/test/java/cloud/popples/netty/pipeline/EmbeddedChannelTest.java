package cloud.popples.netty.pipeline;

import cloud.popples.netty.pipeline.BoundHandlerServer.Student;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandler;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelOutboundHandler;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.channel.embedded.EmbeddedChannel;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-19 13:03
 */
@Slf4j
public class EmbeddedChannelTest {

    public static void main(String[] args) {
        ChannelInboundHandler h1 = new ChannelInboundHandlerAdapter() {
            @Override
            public void channelRead(ChannelHandlerContext ctx, Object msg)
                throws Exception {
                log.debug("1");
                ByteBuf buf = (ByteBuf) msg;
                log.debug("{}", buf.toString(StandardCharsets.UTF_8));
                buf.writeBytes("-headler1".getBytes(StandardCharsets.UTF_8));
                super.channelRead(ctx, buf);
            }
        };

        ChannelInboundHandler h2 = new ChannelInboundHandlerAdapter() {
            @Override
            public void channelRead(ChannelHandlerContext ctx, Object msg)
                throws Exception {
                log.debug("2");
                ByteBuf buf = (ByteBuf) msg;
                log.debug("{}", buf.toString(StandardCharsets.UTF_8));
                super.channelRead(ctx, new Student(buf.toString(StandardCharsets.UTF_8)));
            }
        };

        ChannelOutboundHandler h3 = new ChannelOutboundHandlerAdapter() {
            @Override
            public void write(ChannelHandlerContext ctx, Object msg,
                ChannelPromise promise) throws Exception {
                log.debug("3");
                super.write(ctx, msg, promise);
            }
        };

        ChannelOutboundHandler h4 = new ChannelOutboundHandlerAdapter() {
            @Override
            public void write(ChannelHandlerContext ctx, Object msg,
                ChannelPromise promise) throws Exception {
                log.debug("4");
                super.write(ctx, msg, promise);
            }
        };

        EmbeddedChannel embeddedChannel = new EmbeddedChannel(h1, h2, h3, h4);

        embeddedChannel.writeInbound(ByteBufAllocator.DEFAULT
            .buffer().writeBytes("Hello".getBytes(StandardCharsets.UTF_8)));

        log.debug("==============================");

        embeddedChannel.writeOutbound(ByteBufAllocator.DEFAULT
            .buffer().writeBytes("Bye".getBytes(StandardCharsets.UTF_8)));
    }

}
