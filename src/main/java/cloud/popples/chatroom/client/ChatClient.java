package cloud.popples.chatroom.client;

import cloud.popples.chatroom.message.ChatRequestMessage;
import cloud.popples.chatroom.message.GroupChatRequestMessage;
import cloud.popples.chatroom.message.GroupCreateRequestMessage;
import cloud.popples.chatroom.message.GroupJoinRequestMessage;
import cloud.popples.chatroom.message.GroupMembersRequestMessage;
import cloud.popples.chatroom.message.GroupQuitRequestMessage;
import cloud.popples.chatroom.message.LoginRequestMessage;
import cloud.popples.chatroom.message.LoginResponseMessage;
import cloud.popples.chatroom.message.PingMessage;
import cloud.popples.chatroom.protocol.MessageCodecSharable;
import cloud.popples.chatroom.protocol.ProcotolFrameDecoder;
import cloud.popples.chatroom.server.session.Session;
import cloud.popples.chatroom.server.session.SessionFactory;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ChatClient {
    public static void main(String[] args) {
        NioEventLoopGroup group = new NioEventLoopGroup();
        LoggingHandler LOGGING_HANDLER = new LoggingHandler(LogLevel.DEBUG);
        MessageCodecSharable MESSAGE_CODEC = new MessageCodecSharable();

        CountDownLatch WAIT_FOR_LOGIN = new CountDownLatch(1);
        AtomicBoolean LOGIN = new AtomicBoolean(false);
        try {
            Bootstrap bootstrap = new Bootstrap();
            bootstrap.channel(NioSocketChannel.class);
            bootstrap.group(group);
            bootstrap.handler(new ChannelInitializer<SocketChannel>() {
                @Override
                protected void initChannel(SocketChannel ch) throws Exception {
                    ch.pipeline().addLast(new ProcotolFrameDecoder());
//                    ch.pipeline().addLast(LOGGING_HANDLER);
                    ch.pipeline().addLast(MESSAGE_CODEC);

                    ch.pipeline().addLast(new IdleStateHandler(0, 3, 0));
                    ch.pipeline().addLast(new ChannelDuplexHandler() {
                        @Override
                        public void userEventTriggered(ChannelHandlerContext ctx, Object evt)
                            throws Exception {
                            if (evt instanceof IdleStateEvent) {
                                IdleStateEvent idleStateEvent = (IdleStateEvent) evt;
                                if (idleStateEvent.state() == IdleState.WRITER_IDLE) {
                                    log.debug("have not write data to server since 3 seconds ago, send a heartbeat");
                                    ctx.writeAndFlush(new PingMessage());
                                }
                            }
                        }
                    });

                    ch.pipeline().addLast("client-handler", new ChannelInboundHandlerAdapter() {
                        @Override
                        public void channelActive(ChannelHandlerContext ctx) throws Exception {
                            ExecutorService executor = Executors.newSingleThreadExecutor();
                            executor.execute(() -> {
                                Scanner scanner = new Scanner(System.in);
                                System.out.println("input username:");
                                String username = scanner.nextLine();
                                System.out.println("input password");
                                String password = scanner.nextLine();

                                LoginRequestMessage request =
                                    new LoginRequestMessage(username, password);
                                ctx.writeAndFlush(request);

                                try {
                                    WAIT_FOR_LOGIN.await();
                                } catch (InterruptedException e) {
                                    throw new RuntimeException(e);
                                }

                                if (!LOGIN.get()) {
                                    ctx.channel().close();
                                    return;
                                }

                                while (true) {
                                    System.out.println("==================================");
                                    System.out.println("send [username] [content]");
                                    System.out.println("gsend [group name] [content]");
                                    System.out.println("gcreate [group name] [m1,m2,m3...]");
                                    System.out.println("gmembers [group name]");
                                    System.out.println("gjoin [group name]");
                                    System.out.println("gquit [group name]");
                                    System.out.println("quit");
                                    System.out.println("==================================");
                                    String command = null;
                                    try {
                                        command = scanner.nextLine();
                                    } catch (Exception e) {
                                        break;
                                    }

                                    // 处理命令格式
                                    String[] commands = command.split(" ");

                                    switch (commands[0].toLowerCase()) {
                                        case "send":
                                            ChatRequestMessage chatRequestMessage = new ChatRequestMessage(
                                                username, commands[1], commands[2]);
                                            ctx.writeAndFlush(chatRequestMessage);
                                            break;
                                        case "gsend":
                                            ctx.writeAndFlush(new GroupChatRequestMessage(username, commands[1], commands[2]));
                                            break;
                                        case "gcreate":
                                            HashSet<String> initGroupSet = new HashSet<>(
                                                Arrays.asList(commands[2].split(",")));
                                            initGroupSet.add(username);  // 加入自己
                                            ctx.writeAndFlush(new GroupCreateRequestMessage(commands[1], initGroupSet));
                                            break;
                                        case "gmembers":
                                            ctx.writeAndFlush(new GroupMembersRequestMessage(commands[0]));
                                            break;
                                        case "gjoin":
                                            ctx.writeAndFlush(new GroupJoinRequestMessage(commands[0], commands[1]));
                                            break;
                                        case "gquit":
                                            ctx.writeAndFlush(new GroupQuitRequestMessage(username, commands[0]));
                                            break;
                                        case "quit":
                                            ctx.channel().close();
                                            return;
                                    }
                                }
                            });
                        }

                        @Override
                        public void channelRead(ChannelHandlerContext ctx, Object msg)
                            throws Exception {
                            log.debug("msg: {}", msg);
                            if (msg instanceof LoginResponseMessage ) {
                                LoginResponseMessage responseMessage = (LoginResponseMessage) msg;
                                LOGIN.set(responseMessage.isSuccess());
                            }
                            WAIT_FOR_LOGIN.countDown();
                        }
                    });
                }
            });
            Channel channel = bootstrap.connect("localhost", 8080).sync().channel();
            channel.closeFuture().sync();
        } catch (Exception e) {
            log.error("client error", e);
        } finally {
            group.shutdownGracefully();
        }
    }
}
