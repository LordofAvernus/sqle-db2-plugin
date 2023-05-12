package com.actiontech.db2plugin.util;

import com.actiontech.db2plugin.antlr4.DB2Lexer;
import com.actiontech.db2plugin.antlr4.DB2Parser;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/***
 * db2 antlr4解析器池
 * @author zhsy2
 * @Date 2023-05-11
 */
public class Db2ParserPool {
    private final BlockingQueue<DB2Parser> parsers;

    private Db2ParserPool(int size) {
        parsers = new LinkedBlockingQueue<>(size);
        for (int i = 0; i < size; i++) {
            parsers.offer(createParser());
        }
    }

    private DB2Parser createParser() {
        CharStream input = CharStreams.fromString("");
        DB2Lexer lexer = new DB2Lexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        return new DB2Parser(tokens);
    }

    public static Db2ParserPool getInstance(int size) {
        return new Db2ParserPool(size);
    }

    public DB2Parser borrowParser(String sql) throws InterruptedException {
        try {
            DB2Parser parser = parsers.take();
            CharStream input = CharStreams.fromString(sql);
            DB2Lexer lexer = new DB2Lexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            parser.setInputStream(tokens);
            return parser;
        } catch (Throwable e) {
            Thread.currentThread().interrupt();
            throw e;
        }
    }

    public DB2Parser borrowParser(String sql, long timeout, TimeUnit unit) throws Throwable {
        try {
            // 从池中获取解析器，并设定超时时间
            DB2Parser parser = parsers.poll(timeout, unit);
            // 如果获取不到解析器，则抛出超时异常
            if (parser == null) {
                throw new RuntimeException("Timeout waiting for a parser");
            }
            CharStream input = CharStreams.fromString(sql);
            DB2Lexer lexer = new DB2Lexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            parser.setInputStream(tokens);
            return parser;
        } catch (Throwable e) {
            Thread.currentThread().interrupt();
            throw e;
        }
    }

    public void releaseParser(DB2Parser parser) {
        if (parser != null) {
            parser.reset();
            parsers.offer(parser);
        }
    }

//    public static void main(String[] args) {
//        Db2ParserPool pool = Db2ParserPool.getInstance(2);
//        String sql = "SELECT * FROM table;";
//        DB2Parser parser = null;
//        try {
//            //parser = pool.borrowParser(sql);
//            // 1秒钟
//            parser = pool.borrowParser(sql,1, TimeUnit.SECONDS);
//            System.out.println(parser);
//            parser = pool.borrowParser(sql,1, TimeUnit.SECONDS);
//            System.out.println(parser);
//            parser = pool.borrowParser(sql,1, TimeUnit.SECONDS);
//            System.out.println(parser);
//        } catch (Throwable e) {
//            Thread.currentThread().interrupt();
//            e.printStackTrace();
//        } finally {
//            pool.releaseParser(parser);
//        }
//    }
}
