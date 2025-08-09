package com.coincabin.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.coincabin.model.Coin;

@Service
public class CoinService {

    private final Map<Long, Coin> store = Collections.synchronizedMap(new LinkedHashMap<>());
    private final AtomicLong idGen = new AtomicLong(1);

    public CoinService() {
        // optional sample data
        save(new Coin(null, "Bitcoin", "BTC", 47250.00));
        save(new Coin(null, "Ethereum", "ETH", 3300.50));
        save(new Coin(null, "Dogecoin", "DOGE", 0.1234));
    }

    public List<Coin> findAll() {
        synchronized (store) {
            return new ArrayList<>(store.values());
        }
    }

    public Optional<Coin> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Coin save(Coin coin) {
        if (coin.getId() == null) {
            long id = idGen.getAndIncrement();
            coin.setId(id);
        }
        store.put(coin.getId(), coin);
        return coin;
    }

    public boolean delete(Long id) {
        return store.remove(id) != null;
    }

    public List<Coin> search(String q) {
        if (q == null || q.trim().isEmpty()) return findAll();
        String s = q.toLowerCase().trim();
        return findAll().stream()
                .filter(c -> (c.getName()!=null && c.getName().toLowerCase().contains(s))
                          || (c.getSymbol()!=null && c.getSymbol().toLowerCase().contains(s)))
                .collect(Collectors.toList());
    }

    public void clearAll() {
        store.clear();
    }
}
