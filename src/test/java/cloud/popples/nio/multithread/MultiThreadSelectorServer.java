package cloud.popples.nio.multithread;

import cloud.popples.nio.bytebuffer.ByteBufferUtil;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @description:
 * @author: Mr.Han
 * @create: 2026-01-13 19:13
 */

public class MultiThreadSelectorServer {

    private static final Logger log = LoggerFactory.getLogger(MultiThreadSelectorServer.class);
    private ServerSocketChannel serverSocketChannel;
    private Selector bossSelector;
    private Worker [] workers;
    private AtomicInteger index = new AtomicInteger(0);

    public MultiThreadSelectorServer(int port) throws IOException {
        serverSocketChannel = ServerSocketChannel.open();
        serverSocketChannel.socket().bind(new InetSocketAddress(port));
        bossSelector = Selector.open();
        serverSocketChannel.configureBlocking(false);
        serverSocketChannel.register(bossSelector, SelectionKey.OP_ACCEPT);

        workers = new Worker[2];
        for (int i = 0; i < workers.length; i++) {
            workers[i] = new Worker("worker-" + i);
        }
    }

    public void watch() throws IOException {
        bossSelector.select();
        Iterator<SelectionKey> iterator = bossSelector.selectedKeys().iterator();
        while (iterator.hasNext()) {
            SelectionKey key = iterator.next();
            iterator.remove();
            if (key.isAcceptable()) {
                accept();
            }
        }
    }

    private void accept() throws IOException {
        SocketChannel socketChannel = serverSocketChannel.accept();
        socketChannel.configureBlocking(false);
        // round robin
        workers[index.getAndIncrement() % workers.length].register(socketChannel);
    }

    public static void main(String[] args) throws IOException {
        MultiThreadSelectorServer server = new MultiThreadSelectorServer(8080);
        while (true) {
            server.watch();
        }
    }


    class Worker implements Runnable {
        private Selector selector;
        private Thread thread;
        private String name;
        private volatile boolean created;
        // 使用队列用来在boss和worker线程之间传递数据
        private ConcurrentLinkedQueue<Runnable> queue;

        private Worker(String name) throws IOException {
            created = false;
            selector = Selector.open();
            thread = new Thread(this, name);
            queue = new ConcurrentLinkedQueue<>();
        }

        public void register(SocketChannel socketChannel) throws IOException {
            if (!created) {
                thread.start();
                created = true;
            }
            queue.add(() -> {
                log.info("before register client, channel: {}", socketChannel);
                try {
                    socketChannel.register(selector, SelectionKey.OP_READ, ByteBuffer.allocate(30));
                } catch (ClosedChannelException e) {
                    throw new RuntimeException(e);
                }
                log.info("after register client");
            });
            // 添加注册操作后，手动打断select阻塞
            selector.wakeup();
        }

        @Override
        public void run() {
            try {
                while (true) {
                    selector.select(); // 会阻塞register的执行
                    // 加载队列中的操作，并完成注册
                    Runnable task = null;
                    while ((task = queue.poll()) != null) {
                        task.run();
                    }

                    Iterator<SelectionKey> iterator = selector.selectedKeys().iterator();
                    while (iterator.hasNext()) {
                        SelectionKey key = iterator.next();
                        if (key.isReadable()) {
                            read(key);
                        }
                        iterator.remove();
                    }
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        private void read(SelectionKey key) {
            try {
                SocketChannel socketChannel = (SocketChannel) (key.channel());
                ByteBuffer buffer = (ByteBuffer) key.attachment();
                int readLen = socketChannel.read(buffer);
                // 对于客户端正常断开，会发送一个读事件，长度为-1，所以需要单独删除监听key
                if (readLen == -1) {
                    log.info("client has disconnect from {}", socketChannel);
                    key.cancel();
                }
                if (readLen > 0) {
                    log.info("before read content from channel {}", socketChannel);
                    splitContent((ByteBuffer) key.attachment());
                    log.info("after read content from channel {}", socketChannel);
                }
                if (buffer.position() == buffer.limit()) {
                    resizeBuffer(buffer, key);
                }
            } catch (Exception e) {
                e.printStackTrace();
                // 由于key无法自动删除，客户端断开后需要手动删除selector中的监听key
                key.cancel();
            }
        }

        private void resizeBuffer(ByteBuffer buffer, SelectionKey key) {
            buffer.flip();
            ByteBuffer newBuffer = ByteBuffer.allocate(buffer.capacity() * 2);
            newBuffer.put(buffer);
            key.attach(newBuffer);
        }

        private void splitContent(ByteBuffer buffer) {
            buffer.flip();
            for (int i = 0; i < buffer.limit(); i++) {
                if (buffer.get(i) == '\n') {
                    int size = i - buffer.position() + 1;
                    ByteBuffer newBuffer = ByteBuffer.allocate(size);
                    for (int j = 0; j < size; j++) {
                        newBuffer.put(buffer.get());
                    }
                    ByteBufferUtil.debugAll(newBuffer);
                }
            }
            buffer.compact();
        }
    }

}
