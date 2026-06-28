package cloud.popples.chatroom.message;

import lombok.Data;
import lombok.ToString;

@Data
@ToString(callSuper = true)
public class LoginResponseMessage extends AbstractResponseMessage {

    public LoginResponseMessage(boolean success, String reason) {
        super(success, reason);
    }

    @Override
    public int getMessageType() {
        return LoginResponseMessage;
    }

    public static LoginResponseMessage loginFail(String reason) {
        return new LoginResponseMessage(false, reason);
    }

    public static LoginResponseMessage loginSuccess() {
        return new LoginResponseMessage(true, "Login Success");
    }
}
