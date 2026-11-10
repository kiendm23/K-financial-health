package com.fianceapp.api.common.application.transaction;

import java.util.function.Supplier;

public interface TransactionRunner {
    <T> T required(Supplier<T> action);
}
