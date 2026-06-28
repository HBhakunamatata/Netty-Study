package cloud.popples.nio.bytebuffer;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;

/**
 * @description: ByteBuffer 基本操作和结构
 * @author: Mr.Han
 * @create: 2026-01-09 11:03
 */
@Slf4j
public class ByteBufferTest {

    @Test
    public void testByteBuffer() {
        try (FileChannel fileChannel = new FileInputStream("data.txt").getChannel()) {
            ByteBuffer byteBuffer = ByteBuffer.allocate(10);
            while (-1 != (fileChannel.read(byteBuffer))) {
                byteBuffer.flip(); // 切换到读模式
                while (byteBuffer.hasRemaining()) {
                    log.info("read content : {}", (char)(byteBuffer.get()));
                }
                byteBuffer.clear(); // 切换到写模式
            }
        } catch (IOException e) {
        }
    }

    @Test
    public void testReadWrite() {
        ByteBuffer byteBuffer = ByteBuffer.allocate(10);
        byteBuffer.put((byte)0x61);
        ByteBufferUtil.debugAll(byteBuffer);
        byteBuffer.put((byte)0x62);
        byteBuffer.put((byte)0x63);
        byteBuffer.put((byte)0x64);
        ByteBufferUtil.debugAll(byteBuffer);
        byteBuffer.flip();
        ByteBufferUtil.debugAll(byteBuffer);
        byteBuffer.get();
        ByteBufferUtil.debugAll(byteBuffer);
        byteBuffer.compact();
        ByteBufferUtil.debugAll(byteBuffer);
        byteBuffer.clear();
        ByteBufferUtil.debugAll(byteBuffer);
    }

    @Test
    public void testBufferRead() {
        ByteBuffer byteBuffer = ByteBuffer.allocate(10);
        byteBuffer.put(new byte [] {'a', 'b', 'c', 'd'});
        byteBuffer.flip();

        byteBuffer.get(new byte[4]);
        ByteBufferUtil.debugAll(byteBuffer);
    }

}
