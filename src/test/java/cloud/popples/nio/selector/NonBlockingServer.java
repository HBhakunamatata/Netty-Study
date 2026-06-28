package cloud.popples.nio.selector;

import cloud.popples.nio.bytebuffer.ByteBufferUtil;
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
public class NonBlockingServer {

    private List<SocketChannel> socketChannels;

    private ByteBuffer buffer;

    private ServerSocketChannel serverSocketChannel;

    public NonBlockingServer() {
        socketChannels = new ArrayList<SocketChannel>();
        buffer = ByteBuffer.allocate(10);
        try {
            serverSocketChannel = ServerSocketChannel.open();
            serverSocketChannel.bind(new InetSocketAddress(8080));
            serverSocketChannel.configureBlocking(false); // 设置为非阻塞模式
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void accept() throws IOException {
        SocketChannel socketChannel = serverSocketChannel.accept(); // 非阻塞模式下，无连接情况默认返回null
        if (socketChannel != null) {
            socketChannel.configureBlocking(false);  // 设置为非阻塞模式
            log.info("got a new connection from {}", socketChannel);
            socketChannels.add(socketChannel);
        }
    }

    private void read(SocketChannel channel) throws IOException {
        int readLen = channel.read(buffer);// 非阻塞模式下，无数据情况默认返回null
        if (readLen > 0) {
            log.info("before read content from channel {}", channel);
            logContent();
            log.info("after read content from channel {}", channel);
        }
    }

    public void readAll() throws IOException {
        for (SocketChannel socketChannel : socketChannels) {
            read(socketChannel);
        }
    }

    private void logContent() {
        buffer.flip();
        ByteBufferUtil.debugAll(buffer);
        log.info("content : {}", StandardCharsets.UTF_8.decode(buffer).toString());
        buffer.clear();
    }

    public static void main(String[] args) throws IOException {
        NonBlockingServer blockingServer = new NonBlockingServer();
        while (true) {
            blockingServer.accept();
            blockingServer.readAll();
        }
    }
}
