package cloud.popples.nio.bytebuffer;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import org.junit.Test;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-09 14:31
 */

public class DistributedTest {

    @Test
    public void testScatterRead() {
        try (FileChannel channel = new RandomAccessFile("scatter-read.dat", "r").getChannel()) {
            ByteBuffer b1 = ByteBuffer.allocate(3);
            ByteBuffer b2 = ByteBuffer.allocate(3);
            ByteBuffer b3 = ByteBuffer.allocate(5);
            channel.read(new ByteBuffer[]{b1, b2, b3});
            b1.flip();
            b2.flip();
            b3.flip();
            ByteBufferUtil.debugAll(b1);
            ByteBufferUtil.debugAll(b2);
            ByteBufferUtil.debugAll(b3);
        } catch (IOException e) {
        }
    }

    @Test
    public void testGatherWrite() {
        ByteBuffer b1 = StandardCharsets.UTF_8.encode("one");
        ByteBuffer b2 = StandardCharsets.UTF_8.encode("two");
        ByteBuffer b3 = StandardCharsets.UTF_8.encode("three");

        try (FileChannel channel = new RandomAccessFile("gather-write.dat", "rw").getChannel()) {
            channel.write(new ByteBuffer[]{b1, b2, b3});
        } catch (IOException e) {
        }
    }

}
