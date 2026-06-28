package cloud.popples.aio;

import cloud.popples.nio.bytebuffer.ByteBufferUtil;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.AsynchronousFileChannel;
import java.nio.channels.CompletionHandler;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-14 22:19
 */

public class AioFileDemo {

    private static final Logger log = LoggerFactory.getLogger(AioFileDemo.class);

    public static void main(String[] args) throws IOException {
        try (AsynchronousFileChannel fileChannel = AsynchronousFileChannel.open(
            Paths.get("data.txt"), StandardOpenOption.READ)) {
            ByteBuffer buffer = ByteBuffer.allocate(30);
            fileChannel.read(buffer, 0, buffer, new CompletionHandler<Integer, ByteBuffer>() {
                // 该接口使用守护线程执行，需要阻塞主线程才能看到该接口的执行结果
                @Override
                public void completed(Integer result, ByteBuffer attachment) {
                    log.info("read content {} bytes", result);
                    attachment.flip();
                    ByteBufferUtil.debugAll(attachment);
                }

                @Override
                public void failed(Throwable exc, ByteBuffer attachment) {
                    log.error("read content {} bytes failed", exc);
                }
            });
        }catch (Exception e) {
            e.printStackTrace();
        }

        System.in.read();
    }

}
