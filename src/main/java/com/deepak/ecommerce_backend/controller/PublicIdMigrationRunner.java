//package com.deepak.ecommerce_backend.controller;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.stereotype.Component;
//
//import java.nio.ByteBuffer;
//import java.util.List;
//import java.util.Map;
//import java.util.UUID;
//
////@Component
//public class PublicIdMigrationRunner implements CommandLineRunner {
//
//    @Autowired
//    private JdbcTemplate jdbcTemplate;
//
//    // Apne actual table names yahan confirm karke daalo
//    private static final List<String> TABLES = List.of(
//            "users", "carts", "categories", "products", "orders", "order_item", "cart_items"
//    );
//
//    @Override
//    public void run(String... args) {
//        for (String table : TABLES) {
//            migrateTable(table);
//        }
//        System.out.println("=== Migration complete for all tables ===");
//    }
//
//    private void migrateTable(String table) {
//        String selectSql = "SELECT id, public_id FROM " + table ;
//        List<Map<String, Object>> rows = jdbcTemplate.queryForList(selectSql);
//
//        for (Map<String, Object> row : rows) {
//            Long id = ((Number) row.get("id")).longValue();
//            byte[] rawUuidBytes = (byte[]) row.get("public_id");
//
//            if (rawUuidBytes == null) continue; // safety check
//
//            UUID uuid = bytesToUuid(rawUuidBytes);
//
//            String updateSql = "UPDATE " + table + " SET public_id_new = ? WHERE id = ?";
//            jdbcTemplate.update(updateSql, uuid.toString(), id);
//        }
//
//        System.out.println("Migrated " + rows.size() + " rows in table: " + table);
//    }
//
//    private UUID bytesToUuid(byte[] bytes) {
//        ByteBuffer bb = ByteBuffer.wrap(bytes);
//        long high = bb.getLong();
//        long low = bb.getLong();
//        return new UUID(high, low);
//    }
//}