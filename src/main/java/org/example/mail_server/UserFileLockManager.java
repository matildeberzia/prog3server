package org.example.mail_server;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class UserFileLockManager {
    private static final ConcurrentHashMap<String, ReentrantReadWriteLock> locks = new ConcurrentHashMap<>();

    public static ReentrantReadWriteLock getLockForUser(String userAddress) {
        return locks.computeIfAbsent(userAddress, key -> new ReentrantReadWriteLock());
    }
}