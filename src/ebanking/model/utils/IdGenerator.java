package ebanking.model.utils;

import java.util.HashSet;
import java.util.Random;

// class to generate unique IDs for various entities
public class IdGenerator {
    public static HashSet<String> pool;

    public IdGenerator() {
        pool = new HashSet<>();
        // generate a pool of 500 unique IDs
        while (pool.size() < 500) {
            String id = new Random().nextInt(1000, 9999) + "";
            pool.add(id);
        }
    }

    public static void main(String[] args) {
        // How to make use
        /*
            generate the ids
            save them to file
            on each run get from that file the ids
            and use them
            if used remove from the pool and save back the file
            if pool is empty regenerate
            if an object with id is deleted return the id to the pool and save back the file
         */

        IdGenerator idGenerator = new IdGenerator();
        for (String id : pool) {
            System.out.println(id);
        }
    }

}
