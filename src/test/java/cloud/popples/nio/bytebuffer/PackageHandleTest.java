package cloud.popples.nio.bytebuffer;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.Test;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-10 09:02
 */

public class PackageHandleTest {

    @Test
    public void testPackageHandle() {
        ByteBuffer buffer = ByteBuffer.allocate(30);
        buffer.put("one\ntwo\nth".getBytes(StandardCharsets.UTF_8));
        splitContent(buffer);
        buffer.put("ree\n".getBytes(StandardCharsets.UTF_8));
        splitContent(buffer);
    }

    private void handle(ByteBuffer buffer) {
        buffer.flip();
        for (int i = 0; i < buffer.limit(); i++) {
            if ((buffer.get(i)) == '\n') {
                int size = i - buffer.position();
                ByteBuffer storageBuffer = ByteBuffer.allocate(size);
                for (int j = 0; j < size; j++) {
                    storageBuffer.put(buffer.get());
                }
                buffer.get();
                ByteBufferUtil.debugAll(storageBuffer);
            }
        }
        buffer.compact();
    }

    private void splitContent(ByteBuffer buffer) {
        buffer.flip();
        for (int i = 0; i < buffer.limit(); i++) {
            if (buffer.get(i) == '\n') {
                int size = i - buffer.position() + 1;
                ByteBuffer newBuffer = ByteBuffer.allocate(size);
                for (int j = buffer.position(); j < i + 1; j++) {
                    newBuffer.put(buffer.get());
                }
                ByteBufferUtil.debugAll(newBuffer);
            }
        }
        buffer.compact();
    }

}
