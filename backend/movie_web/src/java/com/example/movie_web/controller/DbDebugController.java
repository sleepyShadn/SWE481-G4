package com.example.movie_web.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/debug")
public class DbDebugController {

    private final JdbcTemplate jdbc;

    public DbDebugController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

   @GetMapping("/db-info")
public Map<String, Object> dbInfo() {
    return jdbc.queryForMap("""
        select current_database() as db,
               current_user as db_user,
               current_schema() as schema,
               inet_server_addr() as server_ip,
               inet_server_port() as server_port,
               version() as version
    """);
}

@GetMapping("/movies-count")
public Map<String, Object> moviesCount() {
    Integer count = jdbc.queryForObject("select count(*) from public.movies", Integer.class);
    return Map.of("count", count);
}

@GetMapping("/tables")
public Map<String, Object> tables() {
    var tables = jdbc.queryForList("""
        select table_schema, table_name
        from information_schema.tables
        where table_type = 'BASE TABLE'
          and table_schema not in ('pg_catalog', 'information_schema')
        order by table_schema, table_name
    """);
    return Map.of("tables", tables);
}
@GetMapping("/count")
public Map<String, Object> countAny() {
    Integer count = jdbc.queryForObject("select count(*) from public.movies", Integer.class);
    return Map.of("table", "public.movies", "count", count);
}

@GetMapping("/tables-visible")
public Map<String, Object> tablesVisible() {
    var rows = jdbc.queryForList("""
        select n.nspname as schema,
               c.relname as name,
               pg_get_userbyid(c.relowner) as owner
        from pg_class c
        join pg_namespace n on n.oid = c.relnamespace
        where c.relkind in ('r','p') -- r=table, p=partitioned table
          and n.nspname not in ('pg_catalog','information_schema')
        order by n.nspname, c.relname
    """);
    return Map.of("tables", rows);
}

}