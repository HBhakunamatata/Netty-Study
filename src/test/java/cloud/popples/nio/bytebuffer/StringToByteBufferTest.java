package cloud.popples.nio.bytebuffer;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.Assert;
import org.junit.Test;

/**
 * @description: ByteBuffer与字符串之间转换常用接口 三类
 * @author: Mr.Han
 * @create: 2026-01-09 13:06
 */

public class StringToByteBufferTest {

    private final static String CONTENT = "Hello World";

    /**
     * 通过getBytes
     */
    @Test
    public void testGetBytes() {
        ByteBuffer byteBuffer = ByteBuffer.allocate(16);
        byte[] bytes = CONTENT.getBytes(StandardCharsets.UTF_8);
        byteBuffer.put(bytes);
        ByteBufferUtil.debugAll(byteBuffer);

        byteBuffer.flip(); // 不会自动转换读模式 需要转换
        byte[] copied = Arrays.copyOfRange(byteBuffer.array(), 0, byteBuffer.limit());
        Assert.assertEquals(CONTENT, new String(copied, StandardCharsets.UTF_8));
    }

    @Test
    public void testCharSet() {
        ByteBuffer buffer = StandardCharsets.UTF_8.encode(CONTENT);
        ByteBufferUtil.debugAll(buffer);

        String string = StandardCharsets.UTF_8.decode(buffer).toString();
        Assert.assertEquals(CONTENT, string);
    }

    @Test
    public void testWrap() {
        ByteBuffer byteBuffer = ByteBuffer.wrap(CONTENT.getBytes(StandardCharsets.UTF_8));
        ByteBufferUtil.debugAll(byteBuffer);
        String string = StandardCharsets.UTF_8.decode(byteBuffer).toString();
        Assert.assertEquals(CONTENT, string);
    }

}
