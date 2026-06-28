package cloud.popples.netty.pipeline;

import com.google.gson.Gson;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.string.StringDecoder;
import java.nio.charset.StandardCharsets;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-18 15:41
 */
@Slf4j
public class BoundHandlerServer {

    public static void main(String[] args) {
        Gson gson = new Gson();
        new ServerBootstrap()
            .group(new NioEventLoopGroup())
            .channel(NioServerSocketChannel.class)
            .childHandler(new ChannelInitializer<SocketChannel>() {
                @Override
                protected void initChannel(SocketChannel ch) throws Exception {
                    /**
                     * pipeline底层实现是一个双向链表，由额外的头和尾两个节点
                     * 调用channelRead会从头节点开始向后执行InBound
                     * 调用ch.write会从尾节点开始向前执行OutBound
                     * 调用ctx.write会从当前节点向前执行OutBound
                     */
                    ch.pipeline().addLast(new StringDecoder(StandardCharsets.UTF_8));
                    ch.pipeline().addLast("handler1", new ChannelInboundHandlerAdapter() {
                        @Override
                        public void channelRead(ChannelHandlerContext ctx, Object msg)
                            throws Exception {
                            log.debug("1");
                            log.debug("{}", msg);
                            super.channelRead(ctx, msg + "-headler1");
                        }
                    });
                    ch.pipeline().addLast("handler2", new ChannelInboundHandlerAdapter() {
                        @Override
                        public void channelRead(ChannelHandlerContext ctx, Object msg)
                            throws Exception {
                            log.debug("2");
                            log.debug("{}", msg);
                            super.channelRead(ctx, new Student((String) msg));
                        }
                    });


                    ch.pipeline().addLast("handler4", new ChannelOutboundHandlerAdapter() {
                        @Override
                        public void write(ChannelHandlerContext ctx, Object msg,
                                            ChannelPromise promise) throws Exception {
                            log.debug("4");
                            super.write(ctx, msg, promise);
                        }
                    });

                    ch.pipeline().addLast("handler3", new ChannelInboundHandlerAdapter() {
                        @Override
                        public void channelRead(ChannelHandlerContext ctx, Object msg)
                            throws Exception {
                            log.debug("3");
                            log.debug("{}", gson.toJson(msg));
                            ch.writeAndFlush(ctx.alloc().buffer().writeBytes(gson.toJson(msg).getBytes(StandardCharsets.UTF_8)));
//                            ctx.writeAndFlush(ctx.alloc().buffer().writeBytes(gson.toJson(msg).getBytes(StandardCharsets.UTF_8)));
                            super.channelRead(ctx, msg);
                        }
                    });

                    ch.pipeline().addLast("handler5", new ChannelOutboundHandlerAdapter() {
                        @Override
                        public void write(ChannelHandlerContext ctx, Object msg,
                            ChannelPromise promise) throws Exception {
                            log.debug("5");
                            super.write(ctx, msg, promise);
                        }
                    });
                    ch.pipeline().addLast("handler6", new ChannelOutboundHandlerAdapter() {
                        @Override
                        public void write(ChannelHandlerContext ctx, Object msg,
                            ChannelPromise promise) throws Exception {
                            log.debug("6");
                            super.write(ctx, msg, promise);
                        }
                    });
                }
            })
            .bind(8080);
    }

    @Data
    @AllArgsConstructor
    static class Student {
        private String name;
    }

}
