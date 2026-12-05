package com.internlink.core.application.ai_matching.impl;

import static org.mockito.Mockito.mock;

import org.springframework.transaction.PlatformTransactionManager;

import java.util.function.Supplier;

/** AiTransactions cho unit test: chạy thẳng công việc và ghi nhận lúc nào đang "trong transaction". */
public class DirectAiTransactions extends AiTransactions {
    private int depth;

    public DirectAiTransactions() {
        super(mock(PlatformTransactionManager.class));
    }

    @Override
    public <T> T read(Supplier<T> work) {
        return run(work);
    }

    @Override
    public <T> T write(Supplier<T> work) {
        return run(work);
    }

    public boolean active() {
        return depth > 0;
    }

    private <T> T run(Supplier<T> work) {
        depth++;
        try {
            return work.get();
        } finally {
            depth--;
        }
    }
}
