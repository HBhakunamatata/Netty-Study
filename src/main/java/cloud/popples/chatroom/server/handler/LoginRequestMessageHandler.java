package cloud.popples.chatroom.server.handler;

import cloud.popples.chatroom.message.LoginRequestMessage;
import cloud.popples.chatroom.message.LoginResponseMessage;
import cloud.popples.chatroom.server.service.UserService;
import cloud.popples.chatroom.server.service.UserServiceFactory;
import cloud.popples.chatroom.server.session.SessionFactory;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-04-13 12:59
 */
@Sharable
public class LoginRequestMessageHandler extends
    SimpleChannelInboundHandler<LoginRequestMessage> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx,
        LoginRequestMessage msg) throws Exception {
        UserService userService = UserServiceFactory.getUserService();
        boolean login = userService.login(msg.getUsername(), msg.getPassword());
        LoginResponseMessage responseMessage;
        if (login) {
            responseMessage = LoginResponseMessage.loginSuccess();
            SessionFactory.getSession().bind(ctx.channel(), msg.getUsername());
        } else {
            responseMessage = LoginResponseMessage.loginFail("username or password incorrect");
        }
        ctx.writeAndFlush(responseMessage);
    }
}
