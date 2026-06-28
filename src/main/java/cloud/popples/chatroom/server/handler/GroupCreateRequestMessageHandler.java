package cloud.popples.chatroom.server.handler;

import cloud.popples.chatroom.message.GroupCreateRequestMessage;
import cloud.popples.chatroom.message.GroupCreateResponseMessage;
import cloud.popples.chatroom.server.session.Group;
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
 * @create: 2026-04-13 14:21
 */
@Sharable
public class GroupCreateRequestMessageHandler extends
    SimpleChannelInboundHandler<GroupCreateRequestMessage> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, GroupCreateRequestMessage msg)
        throws Exception {
        GroupSession groupSession = GroupSessionFactory.getGroupSession();
        Group group = groupSession.createGroup(msg.getGroupName(), msg.getMembers());
        if (group == null ) {
            ctx.writeAndFlush(new GroupCreateResponseMessage(true, msg.getGroupName() + " created successfully"));
            List<Channel> membersChannel = groupSession.getMembersChannel(msg.getGroupName());
            for (Channel channel : membersChannel) {
                channel.writeAndFlush(new GroupCreateResponseMessage(true, msg.getGroupName() + " has been created"));
            }
        } else {
            ctx.writeAndFlush(new GroupCreateResponseMessage(false, msg.getGroupName() + " creation failed"));
        }
    }
}
