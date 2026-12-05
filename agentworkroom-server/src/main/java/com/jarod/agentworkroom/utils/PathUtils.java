package com.jarod.agentworkroom.utils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class PathUtils {
	public static List<Path> findPaths(String startDir, String fileName, int maxDepth, boolean file) throws Exception {
			Path startPath = Paths.get(startDir);
        
        if (!Files.isDirectory(startPath)) {
            throw new IllegalArgumentException("提供的路径不是一个有效的目录: " + startDir);
        }
        // 核心修改：使用 Files.walk(Path, int, FileVisitOption...) 重载方法限制深度
        try (Stream<Path> stream = Files.walk(startPath, maxDepth)) {
            return stream
                    .filter(file?Files::isRegularFile:Files::isDirectory) // 过滤掉目录，只要普通文件
                    .filter(path -> path.getFileName().toString().equalsIgnoreCase(fileName)) // 匹配文件名
                    .collect(Collectors.toList());
        }
	}
}
