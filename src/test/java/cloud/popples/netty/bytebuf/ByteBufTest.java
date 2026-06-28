package cloud.popples.netty.bytebuf;

import static io.netty.buffer.ByteBufUtil.appendPrettyHexDump;
import static io.netty.util.internal.StringUtil.NEWLINE;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.CompositeByteBuf;
import java.nio.charset.StandardCharsets;
import org.junit.Assert;
import org.junit.Test;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-19 13:17
 */

public class ByteBufTest {

    @Test
    public void testAutoResize() {
        ByteBuf byteBuf = ByteBufAllocator.DEFAULT.buffer();
        Assert.assertEquals(256, byteBuf.capacity());
        logByteBuf(byteBuf);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 257; i++) {
            sb.append('a');
        }
        byteBuf.writeBytes(sb.toString().getBytes(StandardCharsets.UTF_8));
        Assert.assertEquals(512, byteBuf.capacity());
        logByteBuf(byteBuf);
    }


    private static void logByteBuf(ByteBuf byteBuf) {
        int length = byteBuf.readableBytes();
        int rows = length / 16 + (length % 15 == 0 ? 0 : 1) + 4;
        StringBuilder buf = new StringBuilder(rows * 80 + 2)
            .append("read index:").append(byteBuf.readerIndex())
            .append(" write index:").append(byteBuf.writerIndex())
            .append(" capacity:").append(byteBuf.capacity())
            .append(NEWLINE);
        appendPrettyHexDump(buf, byteBuf);
        System.out.println(buf.toString());
    }


    @Test
    public void testByteBufImplement() {
        // -Dio-netty.allocator.type={pooled|unpooled}
        ByteBuf byteBuf = ByteBufAllocator.DEFAULT.directBuffer();
        System.out.println(byteBuf.getClass());
        ByteBuf byteBuf2 = ByteBufAllocator.DEFAULT.heapBuffer();
        System.out.println(byteBuf2.getClass());
    }

    @Test
    public void testSlice() {
        ByteBuf byteBuf = ByteBufAllocator.DEFAULT.directBuffer();
        byteBuf.writeBytes(new byte[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j' });
        ByteBuf slice1 = byteBuf.retainedSlice(0, 5);
        ByteBuf slice2 = byteBuf.retainedSlice(5, byteBuf.readableBytes() - 5);
        byteBuf.release();
        byteBuf.release();
        System.out.println(slice1.toString(StandardCharsets.UTF_8));
        System.out.println(slice2.toString(StandardCharsets.UTF_8));
    }


    @Test
    public void testCompositeBuffer() {
        ByteBuf byteBuf = ByteBufAllocator.DEFAULT.directBuffer();
        byteBuf.writeBytes(new byte[] { 'a', 'b', 'c' });
        ByteBuf byteBuf1 = ByteBufAllocator.DEFAULT.directBuffer();
        byteBuf1.writeBytes(new byte[] { 'e', 'f', 'g' });
        CompositeByteBuf compositeBuffer = ByteBufAllocator.DEFAULT.compositeBuffer();
        compositeBuffer.addComponents(true, byteBuf, byteBuf1);

        System.out.println(compositeBuffer.toString(StandardCharsets.UTF_8));
    }



}
