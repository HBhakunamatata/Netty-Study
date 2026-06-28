package cloud.popples.advanced.badpackages;

import io.netty.buffer.ByteBuf;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-23 12:59
 */
@Slf4j
public class LengthFieldDecoderTest {

    @Test
    public void test() {
        EmbeddedChannel channel = new EmbeddedChannel(
            new LengthFieldBasedFrameDecoder(Integer.MAX_VALUE, 0, 4, 1, 5),
            new LoggingHandler(LogLevel.DEBUG)
        );
        ByteBuf buffer = channel.alloc().buffer();

        byte[] content = "LengthFieldBasedFrame".getBytes(StandardCharsets.UTF_8);
        int length = content.length;

        buffer.writeInt(length);
        buffer.writeByte(1);
        buffer.writeBytes(content);

        channel.writeInbound(buffer);

    }



}
