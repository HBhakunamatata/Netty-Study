package cloud.popples.chatroom.message;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-04-13 19:29
 */

public class PingMessage extends Message {

    @Override
    public int getMessageType() {
        return Message.PingRequestMessage;
    }
}
