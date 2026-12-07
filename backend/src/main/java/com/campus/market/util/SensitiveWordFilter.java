package com.campus.market.util;

import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** 基于 DFA 算法的敏感词过滤器（词库 resources/sensitive_words.txt） */
@Component
public class SensitiveWordFilter {

    private final TreeNode root = new TreeNode();

    private static class TreeNode {
        Map<Character, TreeNode> next = new HashMap<>();
        boolean isEnd = false;
    }

    @PostConstruct
    public void init() {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(getClass().getResourceAsStream("/sensitive_words.txt")),
                StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                addWord(line.trim());
            }
        } catch (Exception e) {
            throw new IllegalStateException("敏感词库加载失败", e);
        }
    }

    public void addWord(String word) {
        if (word == null || word.isEmpty()) return;
        TreeNode cur = root;
        for (char c : word.toCharArray()) {
            cur = cur.next.computeIfAbsent(c, k -> new TreeNode());
        }
        cur.isEnd = true;
    }

    public boolean hasSensitiveWord(String text) {
        return matchFirst(text) != null;
    }

    public String filter(String text) {
        if (text == null || text.isEmpty()) return text;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); ) {
            Integer end = matchFirst(text.substring(i));
            if (end == null) { sb.append(text.charAt(i)); i++; }
            else { sb.append("***"); i += end; }
        }
        return sb.toString();
    }

    private Integer matchFirst(String text) {
        if (text == null) return null;
        for (int i = 0; i < text.length(); i++) {
            TreeNode cur = root;
            int j = i;
            while (j < text.length() && cur.next.containsKey(text.charAt(j))) {
                cur = cur.next.get(text.charAt(j));
                j++;
                if (cur.isEnd) return j - i;
            }
        }
        return null;
    }
}
