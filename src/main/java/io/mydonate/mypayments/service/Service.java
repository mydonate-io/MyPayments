package io.mydonate.mypayments.service;

public interface Service {

    default void enable() {}
    default void reload() {}
    default void disable() {}
}
