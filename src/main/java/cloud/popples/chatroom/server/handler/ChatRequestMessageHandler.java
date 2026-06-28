package cloud.popples.chatroom.server.handler;

import cloud.popples.chatroom.message.ChatRequestMessage;
import cloud.popples.chatroom.message.ChatResponseMessage;
import cloud.popples.chatroom.server.session.Session;
import cloud.popples.chatroom.server.session.SessionFactory;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-04-13 13:01
 */
@Sharable
public class ChatRequestMessageHandler extends SimpleChannelInboundHandler<ChatRequestMessage> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ChatRequestMessage msg)
        throws Exception {
        Session session = SessionFactory.getSession();
        Channel sendChannel = session.getChannel(msg.getTo());
        if (sendChannel != null) {
            sendChannel.writeAndFlush(new ChatResponseMessage(msg.getFrom(), msg.getContent()));
            ctx.channel().writeAndFlush(new ChatResponseMessage(true, "send successfully"));
        } else {
            // to client not alive
            ctx.channel().writeAndFlush(new ChatResponseMessage(false, msg.getTo() + " is not alive"));
        }


    }
}
