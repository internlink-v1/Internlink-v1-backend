package com.internlink.core.application.ai_matching.impl;

import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

/**
 * Transaction ngắn quanh phần đọc/ghi DB của các luồng AI. Lời gọi sang AI service (có thể tới 20s)
 * phải nằm NGOÀI transaction: nếu không, mỗi request giữ một kết nối Hikari suốt thời gian chờ và
 * vài request song song là cạn pool, kéo sập cả các chức năng không liên quan tới AI.
 *
 * <p>Mẫu dùng: {@code read(...)} lấy dữ liệu thành bản chụp thuần (không entity lazy) → gọi AI →
 * {@code write(...)} lưu kết quả.
 */
@Component
public class AiTransactions {
    private final TransactionTemplate read;
    private final TransactionTemplate write;

    public AiTransactions(PlatformTransactionManager transactions) {
        this.read = new TransactionTemplate(transactions);
        this.read.setReadOnly(true);
        this.write = new TransactionTemplate(transactions);
    }

    public <T> T read(Supplier<T> work) {
        return read.execute(status -> work.get());
    }

    public <T> T write(Supplier<T> work) {
        return write.execute(status -> work.get());
    }
}
