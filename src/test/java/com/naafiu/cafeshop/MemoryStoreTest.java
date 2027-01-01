package com.naafiu.cafeshop;

import com.naafiu.cafeshop.store.MemoryStore;
import com.naafiu.cafeshop.store.Store;

class MemoryStoreTest extends StoreContract {
    @Override
    Store emptyStore() {
        return new MemoryStore();
    }
}
