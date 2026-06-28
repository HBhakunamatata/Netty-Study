package cloud.popples.chatroom.server.handler;

import cloud.popples.chatroom.message.GroupChatRequestMessage;
import cloud.popples.chatroom.message.GroupChatResponseMessage;
import cloud.popples.chatroom.server.session.GroupSession;
import cloud.popples.chatroom.server.session.GroupSessionFactory;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import java.util.List;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-04-13 16:18
 */
@Sharable
public class GroupChatRequestMessageHandler extends
    SimpleChannelInboundHandler<GroupChatRequestMessage> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, GroupChatRequestMessage msg)
        throws Exception {
        GroupSession groupSession = GroupSessionFactory.getGroupSession();
        List<Channel> membersChannel = groupSession.getMembersChannel(msg.getGroupName());
        for (Channel channel : membersChannel) {
            if (channel.isActive()) {
                channel.writeAndFlush(new GroupChatResponseMessage(msg.getFrom(), msg.getContent()));
            }
        }
    }
}
