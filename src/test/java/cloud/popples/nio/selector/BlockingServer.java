package cloud.popples.nio.selector;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-10 15:31
 */
@Slf4j
public class BlockingServer {

    private List<SocketChannel> socketChannels;

    private ByteBuffer buffer;

    private ServerSocketChannel serverSocketChannel;

    public BlockingServer() {
        socketChannels = new ArrayList<SocketChannel>();
        buffer = ByteBuffer.allocate(10);
        try {
            serverSocketChannel = ServerSocketChannel.open();
            serverSocketChannel.bind(new InetSocketAddress(8080));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void accept() throws IOException {
        SocketChannel socketChannel = serverSocketChannel.accept(); // 发生阻塞，线程等待
        log.info("got a new connection from {}", socketChannel);
        socketChannels.add(socketChannel);
    }

    private void read(SocketChannel channel) throws IOException {
        log.info("before read content from channel {}", channel);
        channel.read(buffer);  // 发生阻塞
        buffer.flip();
//        ByteBufferUtil.debugAll(buffer);
        log.info("content : {}", StandardCharsets.UTF_8.decode(buffer).toString());
        buffer.clear();
        log.info("after read content from channel {}", channel);
    }

    public void readAll() throws IOException {
        for (SocketChannel socketChannel : socketChannels) {
            read(socketChannel);
        }
    }

    public static void main(String[] args) throws IOException {
        BlockingServer blockingServer = new BlockingServer();
        while (true) {
            blockingServer.accept();
            blockingServer.readAll();
        }
    }
}
