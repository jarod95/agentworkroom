package com.jarod.agentworkroom.controller;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.Data;

@RestController
@RequestMapping("/api/file")
public class FileController {

    /**
     * 文件查询接口
     * 如果路径参数为空，则返回根路径下的文件列表
     *
     * @param path 文件路径，为空时返回根路径
     * @return 文件列表
     */
    @GetMapping("/list")
    public Object list(@RequestParam(required = false) String path) {
        File dir;
        if (path == null || path.trim().isEmpty()) {
            dir = null;
        } else {
            dir = new File(path);
        }

        if (dir != null && (!dir.exists() || !dir.isDirectory())) {
            dir = null;
        }

        File[] files = dir == null ? File.listRoots() : dir.listFiles();
        if (files == null) {
            return new ArrayList<>();
        }

        List<FileItem> result = new ArrayList<>();
        for (File file : files) {
            FileItem item = new FileItem();
            item.setFileName(file.getAbsolutePath());
            item.setFileType(file.isDirectory() ? "directory" : "file");
            item.setFileSize(file.length());
            result.add(item);
        }
        // 排序：目录在前，文件在后，同类按文件名排序（忽略大小写）
        result.sort(Comparator
                .comparing((FileItem item) -> "directory".equals(item.getFileType()) ? 0 : 1)
                .thenComparing(FileItem::getFileName, String.CASE_INSENSITIVE_ORDER));
        if (dir!=null) {
        	FileItem item = new FileItem();
            item.setFileName("..");
            item.setFileType("directory");
            result.add(0, item);
        }
        return result;
    }

    @Data
    public static class FileItem {
        /**
         * 文件名
         */
        private String fileName;
        /**
         * 文件类型：file / directory
         */
        private String fileType;
        /**
         * 文件大小（字节）
         */
        private Long fileSize;
    }
}
